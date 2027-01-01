package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.model.AyahItem
import com.example.data.model.KidsReciter
import com.example.data.model.KidsRecitersData
import com.example.data.model.Reciter
import com.example.data.repository.QuranRepository
import com.example.domain.ArabicNormalizer
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

/**
 * UI-facing controller connected to [QuranPlaybackService] via Media3 [MediaController].
 * Builds playlists off the main thread for instant tap response, guarantees ONE audio stream
 * at any moment (zero Sheikh/Child overlap), prefetches upcoming ayahs ahead of playback,
 * and chains surahs gaplessly in the background and on the lock screen.
 */
class QuranAudioPlayer(
    private val context: Context,
    private val repository: QuranRepository
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    @Volatile
    private var controller: MediaController? = null
    private val pendingActions = ArrayDeque<(MediaController) -> Unit>()
    private val playbackRequestSeq = AtomicInteger(0)

    val state: StateFlow<AudioPlaybackState> = PlaybackSharedState.state

    init {
        PlaybackSharedState.onSurahEndedCallback = { surahId, isKidsMode, kidsReciterId ->
            scope.launch {
                advanceToNextSurah(surahId, isKidsMode, kidsReciterId)
            }
        }
    }

    private fun ensureController(action: (MediaController) -> Unit) {
        val existing = controller
        if (existing != null && existing.isConnected) {
            action(existing)
            return
        }
        pendingActions.addLast(action)
        if (controllerFuture != null) return

        val token = SessionToken(appContext, ComponentName(appContext, QuranPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                try {
                    val mc = future.get()
                    controller = mc
                    mc.repeatMode = if (PlaybackSharedState.repeatTarget == 0) {
                        Player.REPEAT_MODE_ONE
                    } else {
                        Player.REPEAT_MODE_OFF
                    }
                    while (pendingActions.isNotEmpty()) {
                        pendingActions.removeFirst().invoke(mc)
                    }
                } catch (_: Exception) {
                    pendingActions.clear()
                    controllerFuture = null
                    PlaybackSharedState.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = false,
                            errorMessage = "تعذّر بدء مشغّل التلاوة. حاول مرة أخرى."
                        )
                    }
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    fun setRepeatTarget(target: Int) {
        PlaybackSharedState.repeatTarget = target
        PlaybackSharedState.repeatCompleted = 0
        PlaybackSharedState.update { it.copy(repeatTarget = target, repeatCompleted = 0) }
        controller?.repeatMode = if (target == 0) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    /**
     * Plays an adult SHEIKH surah starting at [startAyahNumber] immediately,
     * stopping any previously running child/sheikh audio with zero overlap.
     */
    fun playSurahFromAyah(
        surahId: Int,
        surahName: String,
        ayahs: List<AyahItem>,
        startAyahNumber: Int,
        reciter: Reciter,
        repeatTarget: Int = PlaybackSharedState.repeatTarget,
        allowToggleIfSame: Boolean = false
    ) {
        if (ayahs.isEmpty()) return
        setRepeatTarget(repeatTarget)

        val current = PlaybackSharedState.current()
        if (allowToggleIfSame &&
            !current.isKidsMode &&
            current.currentSurahId == surahId &&
            current.currentAyahNumber == startAyahNumber &&
            current.reciter == reciter &&
            controller != null &&
            (controller?.mediaItemCount ?: 0) > 0
        ) {
            togglePlayPause()
            return
        }

        val reqId = playbackRequestSeq.incrementAndGet()
        val startIndex = ayahs.indexOfFirst { it.numberInSurah == startAyahNumber }.coerceAtLeast(0)
        val startAyah = ayahs[startIndex]

        // Immediately cancel old downloads and reflect active Sheikh in UI in 0ms
        QuranAudioPrefetcher.cancelAll()
        PlaybackSharedState.set(
            AudioPlaybackState(
                isPlaying = false,
                isLoading = true,
                currentSurahId = surahId,
                currentSurahName = surahName,
                currentAyahNumber = startAyah.numberInSurah,
                currentGlobalNumber = startAyah.globalNumber,
                currentPage = startAyah.page,
                reciter = reciter,
                currentReciterName = reciter.displayName,
                currentStyleLabel = reciter.style.shortLabelAr,
                isKidsMode = false,
                activeKidsReciterId = null,
                isFullSurahMode = false,
                isPlayingFromCache = false,
                repeatTarget = repeatTarget,
                repeatCompleted = 0,
                errorMessage = null
            )
        )

        val currentUrl = reciter.audioUrl(surahId, startAyah.numberInSurah)
        val upcomingUrls = ayahs.drop(startIndex + 1).take(8).map { reciter.audioUrl(surahId, it.numberInSurah) }
        if (upcomingUrls.isNotEmpty()) {
            QuranAudioPrefetcher.prefetchWindow(appContext, upcomingUrls, excludeUrl = currentUrl)
        }

        // Build MediaItem playlist off the Main Thread so even Al-Baqarah (286 ayahs) never drops a frame
        scope.launch {
            val mediaItems = withContext(Dispatchers.Default) {
                ayahs.map { ayah ->
                    buildAyahMediaItem(
                        url = reciter.audioUrl(surahId, ayah.numberInSurah),
                        surahId = surahId,
                        surahName = surahName,
                        ayahNumber = ayah.numberInSurah,
                        globalNumber = ayah.globalNumber,
                        page = ayah.page,
                        reciterId = reciter.id,
                        reciterName = reciter.displayName,
                        styleLabel = reciter.style.shortLabelAr,
                        isKidsMode = false,
                        kidsReciterId = null
                    )
                }
            }
            if (reqId != playbackRequestSeq.get()) return@launch
            ensureController { mc ->
                if (reqId != playbackRequestSeq.get()) return@ensureController
                mc.stop()
                mc.repeatMode = if (repeatTarget == 0) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                mc.setMediaItems(mediaItems, startIndex, 0L)
                mc.prepare()
                mc.play()
            }
        }
    }

    fun playAyah(
        surahId: Int,
        ayahNumber: Int,
        globalNumber: Int,
        reciter: Reciter,
        surahName: String = "",
        repeatTarget: Int = PlaybackSharedState.repeatTarget
    ) {
        val current = PlaybackSharedState.current()
        if (!current.isKidsMode &&
            current.currentGlobalNumber == globalNumber &&
            current.reciter == reciter &&
            controller != null &&
            (controller?.mediaItemCount ?: 0) > 0
        ) {
            togglePlayPause()
            return
        }

        val reqId = playbackRequestSeq.incrementAndGet()
        QuranAudioPrefetcher.cancelAll()
        PlaybackSharedState.set(
            AudioPlaybackState(
                isPlaying = false,
                isLoading = true,
                currentSurahId = surahId,
                currentSurahName = surahName,
                currentAyahNumber = ayahNumber,
                currentGlobalNumber = globalNumber,
                reciter = reciter,
                currentReciterName = reciter.displayName,
                currentStyleLabel = reciter.style.shortLabelAr,
                isKidsMode = false,
                repeatTarget = repeatTarget
            )
        )

        scope.launch {
            val (resolvedName, ayahs) = withContext(Dispatchers.IO) {
                val meta = repository.getAllSurahs().firstOrNull { it.id == surahId }
                val list = repository.getSurahAyahs(surahId)
                (surahName.ifEmpty { meta?.name.orEmpty() }) to list
            }
            if (reqId != playbackRequestSeq.get()) return@launch
            if (ayahs.isNotEmpty()) {
                playSurahFromAyah(surahId, resolvedName, ayahs, ayahNumber, reciter, repeatTarget)
            } else {
                PlaybackSharedState.update {
                    it.copy(isLoading = false, errorMessage = "تعذّر تحميل آيات السورة للتشغيل.")
                }
            }
        }
    }

    /**
     * Plays a REAL CHILD reciter full-surah MP3 immediately, stopping any previously running
     * sheikh/child audio with zero overlap and queueing all supported surahs for automatic advancement.
     */
    fun playKidsFullSurah(
        startSurahId: Int,
        kidsReciter: KidsReciter,
        allSurahs: List<Pair<Int, String>>,
        allowToggleIfSame: Boolean = false
    ) {
        if (!kidsReciter.supportsSurah(startSurahId)) return
        val current = PlaybackSharedState.current()
        if (allowToggleIfSame &&
            current.isKidsMode &&
            current.isFullSurahMode &&
            current.activeKidsReciterId == kidsReciter.id &&
            current.currentSurahId == startSurahId &&
            controller != null &&
            (controller?.mediaItemCount ?: 0) > 0
        ) {
            togglePlayPause()
            return
        }

        val supportedList = allSurahs.filter { kidsReciter.supportsSurah(it.first) }
        val startIndex = supportedList.indexOfFirst { it.first == startSurahId }.coerceAtLeast(0)
        val startEntry = supportedList.getOrNull(startIndex) ?: return
        val reqId = playbackRequestSeq.incrementAndGet()

        QuranAudioPrefetcher.cancelAll()
        PlaybackSharedState.set(
            AudioPlaybackState(
                isPlaying = false,
                isLoading = true,
                currentSurahId = startEntry.first,
                currentSurahName = startEntry.second,
                currentAyahNumber = null,
                currentGlobalNumber = null,
                currentPage = null,
                reciter = current.reciter,
                currentReciterName = kidsReciter.displayName,
                currentStyleLabel = kidsReciter.style.shortLabelAr,
                isKidsMode = true,
                activeKidsReciterId = kidsReciter.id,
                isFullSurahMode = true,
                repeatTarget = 1,
                errorMessage = null
            )
        )

        val currentUrl = kidsReciter.fullSurahAudioUrl(startEntry.first)
        val currentIsOffline = OfflineMediaManager.isDownloaded(appContext, "kids_${kidsReciter.id}_${startEntry.first}", "mp3")
        val upcomingUrls = supportedList.drop(startIndex + 1).take(2).mapNotNull { (sId, _) ->
            if (OfflineMediaManager.isDownloaded(appContext, "kids_${kidsReciter.id}_$sId", "mp3")) null
            else kidsReciter.fullSurahAudioUrl(sId)
        }
        if (upcomingUrls.isNotEmpty()) {
            QuranAudioPrefetcher.prefetchWindow(
                appContext,
                upcomingUrls,
                excludeUrl = if (currentIsOffline) null else currentUrl
            )
        }

        scope.launch {
            val mediaItems = withContext(Dispatchers.Default) {
                supportedList.mapNotNull { (sId, sName) ->
                    val offlineFile = OfflineMediaManager.localFileIfReady(appContext, "kids_${kidsReciter.id}_$sId", "mp3")
                    val resolvedUri = offlineFile?.toURI()?.toString()
                        ?: kidsReciter.fullSurahAudioUrl(sId)
                        ?: return@mapNotNull null
                    buildFullSurahMediaItem(resolvedUri, sId, sName, kidsReciter)
                }
            }
            if (reqId != playbackRequestSeq.get()) return@launch
            ensureController { mc ->
                if (reqId != playbackRequestSeq.get()) return@ensureController
                mc.stop()
                mc.repeatMode = Player.REPEAT_MODE_OFF
                mc.setMediaItems(mediaItems, startIndex, 0L)
                mc.prepare()
                mc.play()
            }
        }
    }

    private suspend fun advanceToNextSurah(currentSurahId: Int, isKidsMode: Boolean, kidsReciterId: String?) {
        if (isKidsMode && kidsReciterId != null) {
            val kidsReciter = KidsRecitersData.fromId(kidsReciterId)
            val nextSurahId = kidsReciter.nextSupportedSurahAfter(currentSurahId)
            if (nextSurahId == null) {
                PlaybackSharedState.update { it.copy(isPlaying = false, isLoading = false) }
                return
            }
            val allSurahs = withContext(Dispatchers.IO) {
                repository.getAllSurahs().map { it.id to it.name }
            }
            playKidsFullSurah(nextSurahId, kidsReciter, allSurahs)
            return
        }

        if (currentSurahId >= 114) {
            PlaybackSharedState.update { it.copy(isPlaying = false, isLoading = false) }
            return
        }
        val nextSurahId = currentSurahId + 1
        val (surahMeta, ayahs) = withContext(Dispatchers.IO) {
            val meta = repository.getAllSurahs().firstOrNull { it.id == nextSurahId }
            val list = repository.getSurahAyahs(nextSurahId)
            meta to list
        }
        if (surahMeta == null) return
        playSurahFromAyah(nextSurahId, surahMeta.name, ayahs, 1, PlaybackSharedState.current().reciter)
    }

    fun togglePlayPause() {
        val mc = controller
        if (mc == null) {
            val st = PlaybackSharedState.current()
            if (!st.isKidsMode && st.currentSurahId != null && st.currentAyahNumber != null && st.currentGlobalNumber != null) {
                playAyah(st.currentSurahId, st.currentAyahNumber, st.currentGlobalNumber, st.reciter, st.currentSurahName)
            }
            return
        }
        if (mc.isPlaying) {
            mc.pause()
        } else {
            if (mc.playbackState == Player.STATE_ENDED) {
                mc.seekTo(0, 0L)
            } else if (mc.playbackState == Player.STATE_IDLE) {
                mc.prepare()
            }
            mc.play()
        }
    }

    fun pause() {
        PlaybackSharedState.update { it.copy(isPlaying = false) }
        controller?.pause()
    }

    fun resume() {
        PlaybackSharedState.update { it.copy(isPlaying = true, errorMessage = null) }
        controller?.let { mc ->
            if (mc.playbackState == Player.STATE_IDLE) mc.prepare()
            mc.play()
        }
    }

    fun nextTrack() {
        controller?.let { mc ->
            if (mc.hasNextMediaItem()) {
                mc.seekToNextMediaItem()
                mc.play()
            } else {
                val st = PlaybackSharedState.current()
                val sId = st.currentSurahId ?: return@let
                if (sId < 114) {
                    scope.launch { advanceToNextSurah(sId, st.isKidsMode, st.activeKidsReciterId) }
                }
            }
        }
    }

    fun previousTrack() {
        controller?.let { mc ->
            if (mc.hasPreviousMediaItem()) {
                mc.seekToPreviousMediaItem()
                mc.play()
            } else {
                mc.seekTo(0L)
                mc.play()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
    }

    fun clearError() {
        PlaybackSharedState.update { it.copy(errorMessage = null) }
    }

    fun stop() {
        playbackRequestSeq.incrementAndGet()
        QuranAudioPrefetcher.cancelAll()
        PlaybackSharedState.repeatCompleted = 0
        controller?.let { mc ->
            mc.stop()
            mc.clearMediaItems()
        }
        PlaybackSharedState.set(
            AudioPlaybackState(
                reciter = PlaybackSharedState.current().reciter,
                repeatTarget = PlaybackSharedState.repeatTarget
            )
        )
    }

    companion object {
        fun buildAyahMediaItem(
            url: String,
            surahId: Int,
            surahName: String,
            ayahNumber: Int,
            globalNumber: Int,
            page: Int,
            reciterId: String,
            reciterName: String,
            styleLabel: String,
            isKidsMode: Boolean,
            kidsReciterId: String?
        ): MediaItem {
            val extras = Bundle().apply {
                putInt(QuranPlaybackService.KEY_SURAH_ID, surahId)
                putString(QuranPlaybackService.KEY_SURAH_NAME, surahName)
                putInt(QuranPlaybackService.KEY_AYAH_NUMBER, ayahNumber)
                putInt(QuranPlaybackService.KEY_GLOBAL_NUMBER, globalNumber)
                putInt(QuranPlaybackService.KEY_PAGE, page)
                putString(QuranPlaybackService.KEY_RECITER_ID, reciterId)
                putString(QuranPlaybackService.KEY_RECITER_NAME, reciterName)
                putString(QuranPlaybackService.KEY_STYLE_LABEL, styleLabel)
                putBoolean(QuranPlaybackService.KEY_IS_KIDS_MODE, isKidsMode)
                putString(QuranPlaybackService.KEY_KIDS_RECITER_ID, kidsReciterId)
                putBoolean(QuranPlaybackService.KEY_IS_FULL_SURAH, false)
            }
            val displayTitle = "$surahName • آية ${ArabicNormalizer.toArabicDigits(ayahNumber)}"
            val metadata = MediaMetadata.Builder()
                .setTitle(displayTitle)
                .setArtist("$reciterName ($styleLabel)")
                .setAlbumTitle("تدبر • تلاوات الشيوخ")
                .setExtras(extras)
                .build()

            return MediaItem.Builder()
                .setMediaId("${reciterId}_${surahId}_$ayahNumber")
                .setUri(Uri.parse(url))
                .setMimeType(MimeTypes.AUDIO_MPEG)
                .setRequestMetadata(
                    MediaItem.RequestMetadata.Builder()
                        .setMediaUri(Uri.parse(url))
                        .build()
                )
                .setCustomCacheKey(url)
                .setMediaMetadata(metadata)
                .build()
        }

        fun buildFullSurahMediaItem(
            url: String,
            surahId: Int,
            surahName: String,
            kidsReciter: KidsReciter
        ): MediaItem {
            val extras = Bundle().apply {
                putInt(QuranPlaybackService.KEY_SURAH_ID, surahId)
                putString(QuranPlaybackService.KEY_SURAH_NAME, surahName)
                putString(QuranPlaybackService.KEY_RECITER_ID, kidsReciter.id)
                putString(QuranPlaybackService.KEY_RECITER_NAME, kidsReciter.displayName)
                putString(QuranPlaybackService.KEY_STYLE_LABEL, kidsReciter.style.shortLabelAr)
                putBoolean(QuranPlaybackService.KEY_IS_KIDS_MODE, true)
                putString(QuranPlaybackService.KEY_KIDS_RECITER_ID, kidsReciter.id)
                putBoolean(QuranPlaybackService.KEY_IS_FULL_SURAH, true)
            }
            val metadata = MediaMetadata.Builder()
                .setTitle(surahName)
                .setArtist("${kidsReciter.displayName} • ${kidsReciter.styleBadgeAr}")
                .setAlbumTitle("تدبر • أصوات الأطفال")
                .setExtras(extras)
                .build()

            return MediaItem.Builder()
                .setMediaId("${kidsReciter.id}_surah_$surahId")
                .setUri(Uri.parse(url))
                .setMimeType(MimeTypes.AUDIO_MPEG)
                .setCustomCacheKey(url)
                .setMediaMetadata(metadata)
                .build()
        }
    }
}
