package com.example.audio

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.TadabborApp
import com.example.data.model.KidsRecitersData
import com.example.data.model.Reciter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Foreground MediaSessionService keeping Quran recitation running seamlessly outside the app
 * and on the lock screen with zero stuttering, persistent 500MB disk caching, parallel
 * cancelable prefetching (8 ayahs ahead, never locking active track), gapless surah-to-surah
 * queue appending, and automatic audio focus handling.
 */
@OptIn(UnstableApi::class)
class QuranPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var player: ExoPlayer? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var positionTickerJob: Job? = null
    private var appendingNextSurahKey: String? = null

    override fun onCreate() {
        super.onCreate()

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.notification_channel_playback)
            .setNotificationId(NOTIFICATION_ID)
            .build()
        notificationProvider.setSmallIcon(R.mipmap.ic_launcher)
        setMediaNotificationProvider(notificationProvider)

        val cacheDataSourceFactory = QuranAudioCache.buildDataSourceFactory(this)
        val mediaSourceFactory = DefaultMediaSourceFactory(this)
            .setDataSourceFactory(cacheDataSourceFactory)

        // Balanced buffers keep short ayahs flowing continuously with zero rebuffer stutters
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 30_000,
                /* maxBufferMs = */ 120_000,
                /* bufferForPlaybackMs = */ 1_500,
                /* bufferForPlaybackAfterRebufferMs = */ 2_500
            )
            .setBackBuffer(/* backBufferDurationMs = */ 20_000, /* retainBackBufferFromKeyframe = */ false)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .setUsage(C.USAGE_MEDIA)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        exoPlayer.addListener(playerListener)
        player = exoPlayer

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_PLAYING_AYAH, true)
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(sessionActivityPendingIntent)
            .setCallback(sessionCallback)
            .build()

        PlaybackSharedState.onPauseForAdhanCallback = {
            serviceScope.launch(Dispatchers.Main.immediate) {
                player?.pause()
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0 || p.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        PlaybackSharedState.onPauseForAdhanCallback = null
        positionTickerJob?.cancel()
        serviceScope.cancel()
        QuranAudioPrefetcher.cancelAll()
        mediaSession?.run {
            player.removeListener(playerListener)
            player.release()
            release()
            mediaSession = null
        }
        player = null
        super.onDestroy()
    }

    private val sessionCallback = object : MediaSession.Callback {}

    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            if (mediaItem == null) return
            val p = player ?: return

            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                val target = PlaybackSharedState.repeatTarget
                if (target > 1 && PlaybackSharedState.repeatCompleted + 1 < target) {
                    PlaybackSharedState.repeatCompleted += 1
                    val prevIndex = (p.currentMediaItemIndex - 1).coerceAtLeast(0)
                    p.seekTo(prevIndex, 0L)
                    p.play()
                    PlaybackSharedState.update { it.copy(repeatCompleted = PlaybackSharedState.repeatCompleted) }
                    return
                } else {
                    PlaybackSharedState.repeatCompleted = 0
                }
            } else {
                PlaybackSharedState.repeatCompleted = 0
            }

            syncStateFromMediaItem(mediaItem, p)
            prefetchUpcomingWindow(p)
            maybeAppendNextSurahForGaplessChain(p)
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val p = player ?: return
            PlaybackSharedState.update {
                it.copy(
                    isPlaying = isPlaying,
                    isLoading = p.playbackState == Player.STATE_BUFFERING && p.playWhenReady,
                    positionMs = p.currentPosition.coerceAtLeast(0L),
                    durationMs = p.duration.takeIf { d -> d > 0L } ?: 0L
                )
            }
            if (isPlaying) {
                startPositionTicker()
            } else {
                positionTickerJob?.cancel()
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val p = player ?: return
            when (playbackState) {
                Player.STATE_BUFFERING -> {
                    PlaybackSharedState.update {
                        it.copy(isLoading = p.playWhenReady)
                    }
                }
                Player.STATE_READY -> {
                    val item = p.currentMediaItem
                    if (item != null) syncStateFromMediaItem(item, p)
                    PlaybackSharedState.update {
                        it.copy(
                            isLoading = false,
                            isPlaying = p.isPlaying,
                            durationMs = p.duration.takeIf { d -> d > 0L } ?: 0L
                        )
                    }
                    prefetchUpcomingWindow(p)
                    maybeAppendNextSurahForGaplessChain(p)
                }
                Player.STATE_ENDED -> {
                    positionTickerJob?.cancel()
                    val current = PlaybackSharedState.current()
                    val target = PlaybackSharedState.repeatTarget
                    if (target > 1 && PlaybackSharedState.repeatCompleted + 1 < target) {
                        PlaybackSharedState.repeatCompleted += 1
                        val lastIdx = (p.mediaItemCount - 1).coerceAtLeast(0)
                        p.seekTo(lastIdx, 0L)
                        p.play()
                        PlaybackSharedState.update {
                            it.copy(repeatCompleted = PlaybackSharedState.repeatCompleted, isPlaying = true)
                        }
                        return
                    }
                    PlaybackSharedState.repeatCompleted = 0
                    val surahId = current.currentSurahId
                    if (surahId != null) {
                        val callback = PlaybackSharedState.onSurahEndedCallback
                        if (callback != null) {
                            callback.invoke(surahId, current.isKidsMode, current.activeKidsReciterId)
                            return
                        }
                        autoLoadNextSurahInBackground(surahId, current.isKidsMode, current.activeKidsReciterId)
                    } else {
                        PlaybackSharedState.update { it.copy(isPlaying = false, isLoading = false) }
                    }
                }
                Player.STATE_IDLE -> {
                    positionTickerJob?.cancel()
                    PlaybackSharedState.update { it.copy(isPlaying = false, isLoading = false) }
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            val p = player ?: return
            val hasNext = p.hasNextMediaItem()
            val nextUri = if (hasNext) p.getMediaItemAt(p.nextMediaItemIndex).localConfiguration?.uri?.toString() else null

            serviceScope.launch(Dispatchers.IO) {
                val isNextCached = nextUri != null && QuranAudioCache.isUrlPartiallyCached(this@QuranPlaybackService, nextUri)
                launch(Dispatchers.Main.immediate) {
                    if (isNextCached && p.hasNextMediaItem()) {
                        PlaybackSharedState.update {
                            it.copy(
                                isPlayingFromCache = true,
                                errorMessage = "الاتصال ضعيف — جاري الإكمال من الذاكرة المؤقتة."
                            )
                        }
                        p.seekToNextMediaItem()
                        if (p.playbackState == Player.STATE_IDLE) p.prepare()
                        p.play()
                    } else {
                        PlaybackSharedState.update {
                            it.copy(
                                isPlaying = false,
                                isLoading = false,
                                errorMessage = "تعذّر تشغيل هذا المقطع بسبب ضعف أو انقطاع الاتصال. حاول مرة أخرى."
                            )
                        }
                    }
                }
            }
        }
    }

    private fun syncStateFromMediaItem(item: MediaItem, p: ExoPlayer) {
        val extras = item.mediaMetadata.extras ?: Bundle.EMPTY
        val surahId = extras.getInt(KEY_SURAH_ID, 0).takeIf { it > 0 }
        val surahName = extras.getString(KEY_SURAH_NAME).orEmpty()
        val ayahNumber = extras.getInt(KEY_AYAH_NUMBER, 0).takeIf { it > 0 }
        val globalNumber = extras.getInt(KEY_GLOBAL_NUMBER, 0).takeIf { it > 0 }
        val page = extras.getInt(KEY_PAGE, 0).takeIf { it > 0 }
        val reciterId = extras.getString(KEY_RECITER_ID).orEmpty()
        val reciterName = extras.getString(KEY_RECITER_NAME).orEmpty()
        val styleLabel = extras.getString(KEY_STYLE_LABEL).orEmpty()
        val isKidsMode = extras.getBoolean(KEY_IS_KIDS_MODE, false)
        val kidsReciterId = extras.getString(KEY_KIDS_RECITER_ID)
        val isFullSurah = extras.getBoolean(KEY_IS_FULL_SURAH, false)
        val uriStr = item.localConfiguration?.uri?.toString().orEmpty()

        PlaybackSharedState.update { prev ->
            prev.copy(
                currentSurahId = surahId ?: prev.currentSurahId,
                currentSurahName = surahName.ifEmpty { prev.currentSurahName },
                currentAyahNumber = if (isFullSurah) null else (ayahNumber ?: prev.currentAyahNumber),
                currentGlobalNumber = if (isFullSurah) null else (globalNumber ?: prev.currentGlobalNumber),
                currentPage = if (isFullSurah) null else (page ?: prev.currentPage),
                reciter = if (!isKidsMode && reciterId.isNotEmpty()) Reciter.fromId(reciterId) else prev.reciter,
                currentReciterName = reciterName.ifEmpty { prev.currentReciterName },
                currentStyleLabel = styleLabel.ifEmpty { prev.currentStyleLabel },
                isKidsMode = isKidsMode,
                activeKidsReciterId = if (isKidsMode) kidsReciterId else null,
                isFullSurahMode = isFullSurah,
                repeatTarget = PlaybackSharedState.repeatTarget,
                repeatCompleted = PlaybackSharedState.repeatCompleted,
                positionMs = p.currentPosition.coerceAtLeast(0L),
                durationMs = p.duration.takeIf { d -> d > 0L } ?: 0L
            )
        }

        if (uriStr.isNotEmpty()) {
            serviceScope.launch(Dispatchers.IO) {
                val cached = QuranAudioCache.isUrlPartiallyCached(this@QuranPlaybackService, uriStr)
                PlaybackSharedState.update { prev ->
                    if (prev.currentSurahId == surahId && prev.currentAyahNumber == ayahNumber) {
                        prev.copy(
                            isPlayingFromCache = cached,
                            errorMessage = if (cached && prev.errorMessage?.contains("ضعف") == true) null else prev.errorMessage
                        )
                    } else prev
                }
            }
        }
    }

    /**
     * Prefetches the next 8 upcoming ayahs (or next 2 full surahs) in parallel,
     * explicitly excluding the currently playing URI so CacheWriter never locks it.
     */
    private fun prefetchUpcomingWindow(p: ExoPlayer) {
        val currentIdx = p.currentMediaItemIndex
        val total = p.mediaItemCount
        if (currentIdx + 1 >= total) return
        val currentUri = p.currentMediaItem?.localConfiguration?.uri?.toString()
        val isFullSurah = PlaybackSharedState.current().isFullSurahMode
        val lookahead = if (isFullSurah) 2 else 8
        val endIdx = minOf(total - 1, currentIdx + lookahead)
        val urls = ArrayList<String>(lookahead)
        for (i in (currentIdx + 1)..endIdx) {
            val u = p.getMediaItemAt(i).localConfiguration?.uri?.toString()
            if (!u.isNullOrBlank()) urls.add(u)
        }
        if (urls.isNotEmpty()) {
            QuranAudioPrefetcher.prefetchWindow(this, urls, excludeUrl = currentUri)
        }
    }

    /**
     * When an adult Sheikh playlist approaches its last 4 ayahs, seamlessly appends the next
     * surah right into the active ExoPlayer timeline so surah-to-surah transitions have ZERO silence!
     */
    private fun maybeAppendNextSurahForGaplessChain(p: ExoPlayer) {
        val st = PlaybackSharedState.current()
        if (st.isKidsMode || st.isFullSurahMode) return
        val remaining = (p.mediaItemCount - 1) - p.currentMediaItemIndex
        if (remaining > 4) return

        val lastItem = if (p.mediaItemCount > 0) p.getMediaItemAt(p.mediaItemCount - 1) else return
        val lastExtras = lastItem.mediaMetadata.extras ?: return
        val lastSurahId = lastExtras.getInt(KEY_SURAH_ID, 0)
        val lastReciterId = lastExtras.getString(KEY_RECITER_ID).orEmpty()
        if (lastSurahId <= 0 || lastSurahId >= 114 || lastReciterId.isEmpty()) return

        val nextSurahId = lastSurahId + 1
        val appendKey = "${lastReciterId}_$nextSurahId"
        if (appendingNextSurahKey == appendKey) return
        appendingNextSurahKey = appendKey

        val app = application as? TadabborApp ?: return
        val reciter = Reciter.fromId(lastReciterId)

        serviceScope.launch {
            val items = withContext(Dispatchers.IO) {
                val repo = app.container.quranRepository
                val nextSurah = repo.getAllSurahs().firstOrNull { it.id == nextSurahId } ?: return@withContext emptyList()
                val ayahs = repo.getSurahAyahs(nextSurahId)
                ayahs.map { ayah ->
                    QuranAudioPlayer.buildAyahMediaItem(
                        url = reciter.audioUrl(nextSurahId, ayah.numberInSurah),
                        surahId = nextSurahId,
                        surahName = nextSurah.name,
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
            if (items.isEmpty()) return@launch
            // Confirm active playlist still belongs to the same Sheikh before appending
            val currentExtras = p.currentMediaItem?.mediaMetadata?.extras
            val stillSameReciter = currentExtras?.getBoolean(KEY_IS_KIDS_MODE, false) == false &&
                currentExtras.getString(KEY_RECITER_ID) == lastReciterId
            val tailSurahId = if (p.mediaItemCount > 0) {
                p.getMediaItemAt(p.mediaItemCount - 1).mediaMetadata.extras?.getInt(KEY_SURAH_ID, 0) ?: 0
            } else 0
            if (stillSameReciter && tailSurahId == lastSurahId) {
                p.addMediaItems(items)
                prefetchUpcomingWindow(p)
            }
        }
    }

    private fun autoLoadNextSurahInBackground(currentSurahId: Int, isKidsMode: Boolean, kidsReciterId: String?) {
        val app = application as? TadabborApp ?: return
        val p = player ?: return
        serviceScope.launch {
            val repo = app.container.quranRepository
            val surahs = runCatching { repo.getAllSurahs() }.getOrNull() ?: return@launch

            if (isKidsMode && kidsReciterId != null) {
                val kidsReciter = KidsRecitersData.fromId(kidsReciterId)
                val nextSurahId = kidsReciter.nextSupportedSurahAfter(currentSurahId) ?: return@launch
                val nextSurah = surahs.firstOrNull { it.id == nextSurahId } ?: return@launch
                val url = kidsReciter.fullSurahAudioUrl(nextSurahId) ?: return@launch
                val item = QuranAudioPlayer.buildFullSurahMediaItem(
                    url = url,
                    surahId = nextSurahId,
                    surahName = nextSurah.name,
                    kidsReciter = kidsReciter
                )
                p.setMediaItem(item)
                p.prepare()
                p.play()
            } else {
                val nextSurahId = if (currentSurahId < 114) currentSurahId + 1 else return@launch
                val nextSurah = surahs.firstOrNull { it.id == nextSurahId } ?: return@launch
                val reciter = PlaybackSharedState.current().reciter
                val ayahs = runCatching { repo.getSurahAyahs(nextSurahId) }.getOrNull() ?: return@launch
                val items = ayahs.map { ayah ->
                    QuranAudioPlayer.buildAyahMediaItem(
                        url = reciter.audioUrl(nextSurahId, ayah.numberInSurah),
                        surahId = nextSurahId,
                        surahName = nextSurah.name,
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
                if (items.isNotEmpty()) {
                    p.setMediaItems(items, 0, 0L)
                    p.prepare()
                    p.play()
                }
            }
        }
    }

    private fun startPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = serviceScope.launch {
            while (isActive) {
                val p = player ?: break
                if (p.isPlaying) {
                    PlaybackSharedState.update {
                        it.copy(
                            positionMs = p.currentPosition.coerceAtLeast(0L),
                            durationMs = p.duration.takeIf { d -> d > 0L } ?: it.durationMs
                        )
                    }
                }
                delay(450L)
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "tadabbor_playback"
        const val NOTIFICATION_ID = 4102
        const val EXTRA_OPEN_PLAYING_AYAH = "extra_open_playing_ayah"

        const val KEY_SURAH_ID = "surah_id"
        const val KEY_SURAH_NAME = "surah_name"
        const val KEY_AYAH_NUMBER = "ayah_number"
        const val KEY_GLOBAL_NUMBER = "global_number"
        const val KEY_PAGE = "page"
        const val KEY_RECITER_ID = "reciter_id"
        const val KEY_RECITER_NAME = "reciter_name"
        const val KEY_STYLE_LABEL = "style_label"
        const val KEY_IS_KIDS_MODE = "is_kids_mode"
        const val KEY_KIDS_RECITER_ID = "kids_reciter_id"
        const val KEY_IS_FULL_SURAH = "is_full_surah"
    }
}
