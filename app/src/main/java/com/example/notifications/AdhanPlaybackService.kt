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
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.PlaybackSharedState
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Dedicated Foreground Service that plays the exact 3-stage Adhan sequence offline and
 * reliably even when the app is closed or the screen is locked:
 *   1. Exact prayer announcement ("حان الآن وقت أذان <الصلاة>") via Arabic TTS
 *   2. Full authentic Adhan MP3 (Fajr or standard) pre-prepared for 0 ms handoff
 *   3. Authentic post-Adhan Dua MP3 pre-prepared for 0 ms handoff
 *
 * Guarantees single audio output (pauses Quran playback immediately & acquires exclusive
 * audio focus), zero delay between stages, and zero overlap.
 */
class AdhanPlaybackService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val runGeneration = AtomicInteger(0)

    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null

    private var tts: TextToSpeech? = null
    private var adhanPlayer: MediaPlayer? = null
    private var duaPlayer: MediaPlayer? = null

    private var currentPrayerId: String = "fajr"
    private var stageTransitioned = AtomicBoolean(false)
    private var ttsFallbackRunnable: Runnable? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        NotificationScheduler.ensureChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ADHAN) {
            stopSequenceAndSelf()
            return START_NOT_STICKY
        }

        val prayerId = intent?.getStringExtra(EXTRA_PRAYER_ID)?.lowercase()
            ?.takeIf { AdhanSequence.isObligatoryPrayer(it) } ?: "fajr"

        // Start foreground immediately to satisfy Android 8+ requirements with zero ANR risk
        startForeground(
            NOTIFICATION_ID,
            buildNotification(
                prayerId = prayerId,
                stage = AdhanStage.ANNOUNCEMENT,
                contentText = AdhanSequence.announcementText(prayerId)
            )
        )

        startSequence(prayerId)
        return START_NOT_STICKY
    }

    private fun startSequence(prayerId: String) {
        val gen = runGeneration.incrementAndGet()
        releaseMediaAndTts()
        currentPrayerId = prayerId
        stageTransitioned.set(false)

        // Pause any running Quran recitation (Sheikh or Child) immediately — zero overlap
        PlaybackSharedState.requestPauseForAdhan()
        acquireWakeLock()
        requestExclusiveAudioFocus()

        // Pre-prepare Stage 2 (full Adhan) immediately so Stage 1 -> Stage 2 has 0 ms latency
        adhanPlayer = createRawPlayer(
            resId = AdhanSequence.rawAdhanResId(prayerId),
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

        // Begin Stage 1: Exact announcement phrase
        updateStageUiAndNotification(
            prayerId = prayerId,
            stage = AdhanStage.ANNOUNCEMENT,
            contentText = AdhanSequence.announcementText(prayerId)
        )

        startAnnouncementStage(prayerId, gen)
    }

    private fun startAnnouncementStage(prayerId: String, gen: Int) {
        val announcement = AdhanSequence.announcementText(prayerId)
        val utteranceId = "adhan_announce_$gen"

        // Safety fallback so a device without an Arabic TTS voice pack never silences the Adhan
        val timeoutRunnable = Runnable {
            if (runGeneration.get() == gen && stageTransitioned.compareAndSet(false, true)) {
                shutdownTtsOnly()
                startFullAdhanStage(gen)
            }
        }
        ttsFallbackRunnable = timeoutRunnable
        mainHandler.postDelayed(timeoutRunnable, TTS_INIT_TIMEOUT_MS)

        try {
            tts = TextToSpeech(applicationContext) { status ->
                mainHandler.post {
                    if (runGeneration.get() != gen || stageTransitioned.get()) {
                        return@post
                    }
                    val engine = tts
                    if (status != TextToSpeech.SUCCESS || engine == null) {
                        cancelTtsFallback()
                        if (stageTransitioned.compareAndSet(false, true)) {
                            shutdownTtsOnly()
                            startFullAdhanStage(gen)
                        }
                        return@post
                    }

                    val langResult = selectArabicLocale(engine)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        cancelTtsFallback()
                        if (stageTransitioned.compareAndSet(false, true)) {
                            shutdownTtsOnly()
                            startFullAdhanStage(gen)
                        }
                        return@post
                    }

                    engine.setAudioAttributes(buildAdhanAudioAttributes())
                    engine.setSpeechRate(0.95f)
                    engine.setPitch(1.0f)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) {
                            // Extend safety timeout while announcement is actively speaking
                            if (id == utteranceId && runGeneration.get() == gen) {
                                mainHandler.post {
                                    cancelTtsFallback()
                                    val speakingTimeout = Runnable {
                                        if (runGeneration.get() == gen && stageTransitioned.compareAndSet(false, true)) {
                                            shutdownTtsOnly()
                                            startFullAdhanStage(gen)
                                        }
                                    }
                                    ttsFallbackRunnable = speakingTimeout
                                    mainHandler.postDelayed(speakingTimeout, TTS_MAX_SPEAK_MS)
                                }
                            }
                        }

                        override fun onDone(id: String?) {
                            if (id == utteranceId && runGeneration.get() == gen) {
                                mainHandler.post {
                                    cancelTtsFallback()
                                    if (stageTransitioned.compareAndSet(false, true)) {
                                        shutdownTtsOnly()
                                        startFullAdhanStage(gen)
                                    }
                                }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) {
                            if (id == utteranceId && runGeneration.get() == gen) {
                                mainHandler.post {
                                    cancelTtsFallback()
                                    if (stageTransitioned.compareAndSet(false, true)) {
                                        shutdownTtsOnly()
                                        startFullAdhanStage(gen)
                                    }
                                }
                            }
                        }

                        override fun onError(id: String?, errorCode: Int) {
                            if (id == utteranceId && runGeneration.get() == gen) {
                                mainHandler.post {
                                    cancelTtsFallback()
                                    if (stageTransitioned.compareAndSet(false, true)) {
                                        shutdownTtsOnly()
                                        startFullAdhanStage(gen)
                                    }
                                }
                            }
                        }
                    })

                    val speakCode = engine.speak(announcement, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                    if (speakCode != TextToSpeech.SUCCESS) {
                        cancelTtsFallback()
                        if (stageTransitioned.compareAndSet(false, true)) {
                            shutdownTtsOnly()
                            startFullAdhanStage(gen)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            cancelTtsFallback()
            if (stageTransitioned.compareAndSet(false, true)) {
                shutdownTtsOnly()
                startFullAdhanStage(gen)
            }
        }
    }

    private fun startFullAdhanStage(gen: Int) {
        if (runGeneration.get() != gen) return

        // Pre-prepare Stage 3 (Post-Adhan Dua) right now so Stage 2 -> Stage 3 has 0 ms latency
        duaPlayer?.release()
        duaPlayer = createRawPlayer(
            resId = AdhanSequence.rawDuaResId(),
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
        try {
            player.start()
        } catch (_: Exception) {
            startPostAdhanDuaStage(gen)
        }
    }

    private fun startPostAdhanDuaStage(gen: Int) {
        if (runGeneration.get() != gen) return

        adhanPlayer?.let { p ->
            runCatching { p.release() }
        }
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
        try {
            player.start()
        } catch (_: Exception) {
            completeAndStop(gen)
        }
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
        cancelTtsFallback()
        releaseMediaAndTts()
        abandonAudioFocus()
        releaseWakeLock()
        if (!preserveCompletedState) {
            AdhanSequence.resetState()
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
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

    private fun selectArabicLocale(engine: TextToSpeech): Int {
        val egypt = Locale.forLanguageTag("ar-EG")
        val resEgypt = engine.isLanguageAvailable(egypt)
        if (resEgypt >= TextToSpeech.LANG_AVAILABLE) {
            return engine.setLanguage(egypt)
        }
        val genericAr = Locale.forLanguageTag("ar")
        return engine.setLanguage(genericAr)
    }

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
        nm.notify(NOTIFICATION_ID, buildNotification(prayerId, stage, contentText))
    }

    private fun buildNotification(
        prayerId: String,
        stage: AdhanStage,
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
            .setSilent(true) // Audio is played directly by this service so zero overlap with notification tone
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

    private fun cancelTtsFallback() {
        ttsFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        ttsFallbackRunnable = null
    }

    private fun shutdownTtsOnly() {
        tts?.let { engine ->
            runCatching { engine.stop() }
            runCatching { engine.shutdown() }
        }
        tts = null
    }

    private fun releaseMediaAndTts() {
        cancelTtsFallback()
        shutdownTtsOnly()
        adhanPlayer?.let { runCatching { it.release() } }
        adhanPlayer = null
        duaPlayer?.let { runCatching { it.release() } }
        duaPlayer = null
    }

    override fun onDestroy() {
        runGeneration.incrementAndGet()
        releaseMediaAndTts()
        abandonAudioFocus()
        releaseWakeLock()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START_ADHAN = "com.example.action.START_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"
        const val EXTRA_PRAYER_ID = "extra_prayer_id"

        const val NOTIFICATION_ID = 4205
        private const val REQ_OPEN = 4210
        private const val REQ_STOP = 4211

        private const val WAKELOCK_TIMEOUT_MS = 5 * 60_000L
        private const val TTS_INIT_TIMEOUT_MS = 2_500L
        private const val TTS_MAX_SPEAK_MS = 10_000L

        fun startIntent(context: Context, prayerId: String): Intent =
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_START_ADHAN
                putExtra(EXTRA_PRAYER_ID, prayerId)
            }

        fun stopIntent(context: Context): Intent =
            Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
    }
}
