package com.example.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.TadabborApp
import com.example.audio.AudioVoicesCatalog
import com.example.audio.AudioVolumeHelper
import com.example.audio.PlaybackSharedState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.atomic.AtomicInteger

/**
 * Dedicated Foreground Service that plays ONLY real human Arabic recordings (ZERO AI/TTS):
 *   1. Displays exact prayer announcement ("حان الآن وقت أذان <الصلاة>") in notification & UI
 *      (and plays a real human announcement MP3 if provided via [AdhanSequence.rawAnnouncementResId]).
 *   2. Plays full authentic Adhan MP3 (Fajr or standard) LOUD & crystal-clear with hardware
 *      [LoudnessEnhancer] driven by the user's Master Volume Slider.
 *   3. Immediately plays the real human post-Adhan Dua MP3 with 0 ms gap.
 *
 * Works seamlessly when the app is closed or the screen is locked via WakeLock + ALARM audio focus.
 */
class AdhanPlaybackService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val runGeneration = AtomicInteger(0)

    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null

    private var announcementPlayer: MediaPlayer? = null
    private var adhanPlayer: MediaPlayer? = null
    private var duaPlayer: MediaPlayer? = null
    private var activeEnhancer: LoudnessEnhancer? = null

    private var currentPrayerId: String = "fajr"
    private var currentMuezzinId: String = AudioVoicesCatalog.DEFAULT_ADHAN_MUEZZIN_ID
    private var currentDuaId: String = AudioVoicesCatalog.DEFAULT_ADHAN_DUA_ID
    private var isPreviewMode: Boolean = false
    private var previousAlarmVolume: Int? = null
    @Volatile
    private var volumeLevel: Float = AudioVolumeHelper.DEFAULT_VOLUME

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        NotificationScheduler.ensureChannels(this)
        // Observe live volume slider changes while Adhan is playing
        serviceScope.launch(Dispatchers.Main.immediate) {
            AudioVolumeHelper.volume.collect { level ->
                if (adhanPlayer == null && announcementPlayer == null && duaPlayer == null) {
                    return@collect
                }
                volumeLevel = level
                val gain = AudioVolumeHelper.computePlayerGain(level)
                listOf(announcementPlayer, adhanPlayer, duaPlayer).forEach { mp ->
                    if (mp != null) runCatching { mp.setVolume(gain, gain) }
                }
                AudioVolumeHelper.updateEnhancer(activeEnhancer, level)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ADHAN) {
            stopSequenceAndSelf()
            return START_NOT_STICKY
        }

        val action = intent?.action ?: ACTION_START_ADHAN
        val previewDuaOnly = action == ACTION_PREVIEW_DUA
        val prayerId = intent?.getStringExtra(EXTRA_PRAYER_ID)?.lowercase()
            ?.takeIf { AdhanSequence.isObligatoryPrayer(it) } ?: "fajr"
        val explicitMuezzinId = intent?.getStringExtra(EXTRA_MUEZZIN_ID)
        val explicitDuaId = intent?.getStringExtra(EXTRA_DUA_ID)
        val previewMode = intent?.getBooleanExtra(EXTRA_IS_PREVIEW, false) ?: (explicitMuezzinId != null || previewDuaOnly)

        // Cancel any lingering pre-Adhan banner immediately so zero alerts overlap
        NotificationScheduler.cancelPreAdhanNotification(this)

        // Immediate foreground notification so Android never kills the service
        startForeground(
            NOTIFICATION_ID,
            buildNotification(
                prayerId = prayerId,
                contentText = if (previewDuaOnly) {
                    AdhanSequence.POST_ADHAN_DUA_AR
                } else {
                    AdhanSequence.stageLabelAr(AdhanStage.FULL_ADHAN, prayerId)
                }
            )
        )

        val gen = runGeneration.incrementAndGet()
        serviceScope.launch {
            val app = application as? TadabborApp
            val prefs = if (app != null) {
                runCatching { app.container.preferencesRepository.preferencesFlow.first() }.getOrNull()
            } else {
                null
            }
            val loadedVolume = prefs?.masterVolume?.coerceIn(0f, 1f) ?: AudioVolumeHelper.currentVolume()
            val resolvedMuezzinId = explicitMuezzinId
                ?: prefs?.selectedAdhanMuezzinId
                ?: AudioVoicesCatalog.DEFAULT_ADHAN_MUEZZIN_ID
            val resolvedDuaId = explicitDuaId
                ?: prefs?.selectedAdhanDuaId
                ?: AudioVoicesCatalog.DEFAULT_ADHAN_DUA_ID

            mainHandler.post {
                if (runGeneration.get() == gen) {
                    volumeLevel = resolveAdhanStartVolume(loadedVolume)
                    currentMuezzinId = resolvedMuezzinId
                    currentDuaId = resolvedDuaId
                    isPreviewMode = previewMode
                    if (previewDuaOnly) {
                        startStandaloneDuaPreview(prayerId, gen)
                    } else {
                        startSequence(prayerId, gen)
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startStandaloneDuaPreview(prayerId: String, gen: Int) {
        releaseAllPlayers()
        currentPrayerId = prayerId
        PlaybackSharedState.requestPauseForAdhan()
        runCatching { stopService(Intent(this, SalawatPlaybackService::class.java)) }
        acquireWakeLock()
        requestExclusiveAudioFocus()
        boostAlarmStreamToMax()

        val duaFile = AudioVoicesCatalog.resolveDuaLocalFile(this, currentDuaId)
        duaPlayer = createFileOrRawPlayer(
            localFile = duaFile,
            fallbackResId = AdhanSequence.rawDuaResId(),
            onCompletion = {
                if (runGeneration.get() == gen) {
                    completeAndStop(gen)
                }
            },
            onError = {
                if (runGeneration.get() == gen) {
                    completeAndStop(gen)
                }
            }
        )
        startPostAdhanDuaStage(gen)
    }

    private fun startSequence(prayerId: String, gen: Int) {
        releaseAllPlayers()
        currentPrayerId = prayerId

        // Stop any active Quran recitation or Salawat immediately — zero overlapping audio
        PlaybackSharedState.requestPauseForAdhan()
        runCatching { stopService(Intent(this, SalawatPlaybackService::class.java)) }

        acquireWakeLock()
        requestExclusiveAudioFocus()
        boostAlarmStreamToMax()

        // Resolve user-selected real-human Adhan muezzin (local downloaded file or bundled fallback)
        val adhanFile = AudioVoicesCatalog.resolveAdhanLocalFile(
            context = this,
            muezzinId = currentMuezzinId,
            prayerId = prayerId,
            isPreview = isPreviewMode
        )

        // Pre-prepare full Adhan AND post-Adhan Dua immediately so transitions have 0 ms gap
        adhanPlayer = createFileOrRawPlayer(
            localFile = adhanFile,
            fallbackResId = AdhanSequence.rawAdhanResId(prayerId),
            onCompletion = {
                if (runGeneration.get() == gen) {
                    startPostAdhanDuaStage(gen)
                }
            },
            onError = {
                if (runGeneration.get() == gen) {
                    startPostAdhanDuaStage(gen)
                }
            }
        )

        val realAnnouncementRes = AdhanSequence.rawAnnouncementResId(prayerId)
        if (realAnnouncementRes != null) {
            announcementPlayer = createRawPlayer(
                resId = realAnnouncementRes,
                onCompletion = {
                    if (runGeneration.get() == gen) {
                        startFullAdhanStage(gen)
                    }
                },
                onError = {
                    if (runGeneration.get() == gen) {
                        startFullAdhanStage(gen)
                    }
                }
            )
            if (announcementPlayer != null) {
                updateStageUiAndNotification(
                    prayerId = prayerId,
                    stage = AdhanStage.ANNOUNCEMENT,
                    contentText = AdhanSequence.announcementText(prayerId)
                )
                val preGain = AudioVolumeHelper.computePlayerGain(volumeLevel)
                runCatching { announcementPlayer?.setVolume(preGain, preGain) }
                runCatching {
                    announcementPlayer?.start()
                    applyActiveLoudness(announcementPlayer)
                }.onFailure { startFullAdhanStage(gen) }
                return
            }
        }

        // Start real human full Adhan immediately (zero AI/TTS)
        startFullAdhanStage(gen)
    }

    private fun startFullAdhanStage(gen: Int) {
        if (runGeneration.get() != gen) return
        announcementPlayer?.let { runCatching { it.release() } }
        announcementPlayer = null

        duaPlayer?.let { runCatching { it.release() } }
        val duaFile = AudioVoicesCatalog.resolveDuaLocalFile(this, currentDuaId)
        duaPlayer = createFileOrRawPlayer(
            localFile = duaFile,
            fallbackResId = AdhanSequence.rawDuaResId(),
            onCompletion = {
                if (runGeneration.get() == gen) {
                    completeAndStop(gen)
                }
            },
            onError = {
                if (runGeneration.get() == gen) {
                    completeAndStop(gen)
                }
            }
        )

        updateStageUiAndNotification(
            prayerId = currentPrayerId,
            stage = AdhanStage.FULL_ADHAN,
            contentText = AdhanSequence.stageLabelAr(AdhanStage.FULL_ADHAN, currentPrayerId)
        )

        val player = adhanPlayer
        if (player == null) {
            startPostAdhanDuaStage(gen)
            return
        }
        val preGain = AudioVolumeHelper.computePlayerGain(volumeLevel)
        runCatching { player.setVolume(preGain, preGain) }
        runCatching {
            player.start()
            applyActiveLoudness(player)
        }.onFailure { startPostAdhanDuaStage(gen) }
    }

    private fun startPostAdhanDuaStage(gen: Int) {
        if (runGeneration.get() != gen) return
        adhanPlayer?.let { runCatching { it.release() } }
        adhanPlayer = null

        updateStageUiAndNotification(
            prayerId = currentPrayerId,
            stage = AdhanStage.POST_ADHAN_DUA,
            contentText = AdhanSequence.POST_ADHAN_DUA_AR
        )

        val player = duaPlayer
        if (player == null) {
            completeAndStop(gen)
            return
        }
        val preGain = AudioVolumeHelper.computePlayerGain(volumeLevel)
        runCatching { player.setVolume(preGain, preGain) }
        runCatching {
            player.start()
            applyActiveLoudness(player)
        }.onFailure { completeAndStop(gen) }
    }

    private fun applyActiveLoudness(player: MediaPlayer?) {
        AudioVolumeHelper.releaseEnhancer(activeEnhancer)
        activeEnhancer = null
        if (player == null) return
        activeEnhancer = AudioVolumeHelper.applyToMediaPlayer(player, volumeLevel)
    }

    private fun completeAndStop(gen: Int) {
        if (runGeneration.get() != gen) return
        AdhanSequence.updateState(
            AdhanPlaybackState(
                isActive = false,
                prayerId = currentPrayerId,
                prayerNameAr = AdhanSequence.prayerNameAr(currentPrayerId),
                stage = AdhanStage.COMPLETED,
                stageLabelAr = AdhanSequence.stageLabelAr(AdhanStage.COMPLETED, currentPrayerId)
            )
        )
        stopSequenceAndSelf(preserveCompletedState = true)
    }

    private fun stopSequenceAndSelf(preserveCompletedState: Boolean = false) {
        runGeneration.incrementAndGet()
        releaseAllPlayers()
        restoreAlarmStreamVolume()
        abandonAudioFocus()
        releaseWakeLock()
        if (!preserveCompletedState) {
            AdhanSequence.resetState()
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createFileOrRawPlayer(
        localFile: File?,
        fallbackResId: Int,
        onCompletion: () -> Unit,
        onError: () -> Unit
    ): MediaPlayer? {
        if (localFile != null && localFile.exists() && localFile.length() > 1024L) {
            val fromFile = try {
                val mp = MediaPlayer()
                mp.setAudioAttributes(buildAdhanAudioAttributes())
                mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
                FileInputStream(localFile).use { fis ->
                    mp.setDataSource(fis.fd)
                }
                mp.isLooping = false
                val gain = AudioVolumeHelper.computePlayerGain(volumeLevel)
                mp.setVolume(gain, gain)
                mp.setOnCompletionListener { mainHandler.post { onCompletion() } }
                mp.setOnErrorListener { _, _, _ ->
                    mainHandler.post { onError() }
                    true
                }
                mp.prepare()
                mp
            } catch (_: Exception) {
                null
            }
            if (fromFile != null) return fromFile
        }
        return createRawPlayer(fallbackResId, onCompletion, onError)
    }

    private fun createRawPlayer(
        resId: Int,
        onCompletion: () -> Unit,
        onError: () -> Unit
    ): MediaPlayer? {
        return try {
            val afd = resources.openRawResourceFd(resId) ?: return null
            val mp = MediaPlayer()
            mp.setAudioAttributes(buildAdhanAudioAttributes())
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            afd.use {
                mp.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            mp.isLooping = false
            val gain = AudioVolumeHelper.computePlayerGain(volumeLevel)
            mp.setVolume(gain, gain)
            mp.setOnCompletionListener {
                mainHandler.post { onCompletion() }
            }
            mp.setOnErrorListener { _, _, _ ->
                mainHandler.post { onError() }
                true
            }
            mp.prepare()
            mp
        } catch (_: Exception) {
            null
        }
    }

    private fun buildAdhanAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

    private fun updateStageUiAndNotification(
        prayerId: String,
        stage: AdhanStage,
        contentText: String
    ) {
        AdhanSequence.updateState(
            AdhanPlaybackState(
                isActive = true,
                prayerId = prayerId,
                prayerNameAr = AdhanSequence.prayerNameAr(prayerId),
                stage = stage,
                stageLabelAr = AdhanSequence.stageLabelAr(stage, prayerId)
            )
        )
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(prayerId, contentText))
    }

    private fun buildNotification(
        prayerId: String,
        contentText: String
    ): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openPi = PendingIntent.getActivity(
            this,
            REQ_OPEN,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP_ADHAN
        }
        val stopPi = PendingIntent.getService(
            this,
            REQ_STOP,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = AdhanSequence.announcementText(prayerId)
        val style = NotificationCompat.BigTextStyle()
            .setBigContentTitle(title)
            .bigText(contentText)

        return NotificationCompat.Builder(this, NotificationScheduler.CHANNEL_ADHAN_SERVICE)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(style)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openPi)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "إيقاف الأذان",
                stopPi
            )
            .build()
    }

    private fun acquireWakeLock() {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tadabbor:adhan_wakelock").apply {
            setReferenceCounted(false)
            acquire(WAKELOCK_TIMEOUT_MS)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { wl ->
            if (wl.isHeld) runCatching { wl.release() }
        }
        wakeLock = null
    }

    private fun requestExclusiveAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setAudioAttributes(buildAdhanAudioAttributes())
                .setWillPauseWhenDucked(true)
                .setOnAudioFocusChangeListener { change ->
                    if (change == AudioManager.AUDIOFOCUS_LOSS) {
                        mainHandler.post { stopSequenceAndSelf() }
                    }
                }
                .build()
            focusRequest = req
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(
                null,
                AudioManager.STREAM_ALARM,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
            )
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { am.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(null)
        }
    }

    private fun boostAlarmStreamToMax() {
        val am = audioManager ?: return
        if (volumeLevel <= 0.01f) return
        runCatching {
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            val currentVol = am.getStreamVolume(AudioManager.STREAM_ALARM)
            if (previousAlarmVolume == null && currentVol < maxVol) {
                previousAlarmVolume = currentVol
            }
            if (currentVol < maxVol) {
                am.setStreamVolume(AudioManager.STREAM_ALARM, maxVol, 0)
            }
        }
    }

    private fun restoreAlarmStreamVolume() {
        val saved = previousAlarmVolume ?: return
        previousAlarmVolume = null
        val am = audioManager ?: return
        runCatching {
            val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
            am.setStreamVolume(AudioManager.STREAM_ALARM, saved.coerceIn(0, maxVol), 0)
        }
    }

    private fun releaseAllPlayers() {
        AudioVolumeHelper.releaseEnhancer(activeEnhancer)
        activeEnhancer = null
        announcementPlayer?.let { runCatching { it.release() } }
        announcementPlayer = null
        adhanPlayer?.let { runCatching { it.release() } }
        adhanPlayer = null
        duaPlayer?.let { runCatching { it.release() } }
        duaPlayer = null
    }

    override fun onDestroy() {
        runGeneration.incrementAndGet()
        releaseAllPlayers()
        restoreAlarmStreamVolume()
        abandonAudioFocus()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ADHAN = "com.example.action.START_ADHAN"
        const val ACTION_PREVIEW_DUA = "com.example.action.PREVIEW_DUA"
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"
        const val EXTRA_MUEZZIN_ID = "extra_muezzin_id"
        const val EXTRA_DUA_ID = "extra_dua_id"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"

        const val NOTIFICATION_ID = 4205
        private const val REQ_OPEN = 4210
        private const val REQ_STOP = 4211

        private const val WAKELOCK_TIMEOUT_MS = 10 * 60_000L

        /** Plays Adhan at full max level (1.0f + 20 dB) whenever it isn't explicitly muted. */
        fun resolveAdhanStartVolume(sliderLevel: Float): Float =
            if (sliderLevel.coerceIn(0f, 1f) <= 0.01f) 0f else 1.0f

        fun startIntent(
            context: Context,
            prayerId: String,
            muezzinId: String? = null,
            duaId: String? = null,
            isPreview: Boolean = false
        ): Intent =
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_START_ADHAN
                putExtra(EXTRA_PRAYER_ID, prayerId)
                if (!muezzinId.isNullOrBlank()) putExtra(EXTRA_MUEZZIN_ID, muezzinId)
                if (!duaId.isNullOrBlank()) putExtra(EXTRA_DUA_ID, duaId)
                putExtra(EXTRA_IS_PREVIEW, isPreview)
            }

        fun previewDuaIntent(context: Context, duaId: String? = null): Intent =
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PREVIEW_DUA
                putExtra(EXTRA_PRAYER_ID, "dhuhr")
                if (!duaId.isNullOrBlank()) putExtra(EXTRA_DUA_ID, duaId)
                putExtra(EXTRA_IS_PREVIEW, true)
            }

        fun stopIntent(context: Context): Intent =
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
    }
}
