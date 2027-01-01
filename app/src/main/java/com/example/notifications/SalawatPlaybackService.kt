package com.example.notifications

import android.app.Notification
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileInputStream

/**
 * Foreground Service playing the real human Salawat recording (`res/raw/salawat_voice.mp3`,
 * Sheikh Raad al-Kurdi — zero AI, zero music) LOUD & crystal-clear even when the app is
 * closed or the screen is locked, respecting the user's Master Volume Slider.
 */
class SalawatPlaybackService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var player: MediaPlayer? = null
    private var enhancer: LoudnessEnhancer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        NotificationScheduler.ensureChannels(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            cleanupAndStop()
            return START_NOT_STICKY
        }

        // Never interrupt an active Adhan!
        if (AdhanSequence.state.value.isActive) {
            stopSelf()
            return START_NOT_STICKY
        }

        val countLabel = intent?.getStringExtra(EXTRA_CONTENT_TEXT)
            ?: "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
        val explicitVoiceId = intent?.getStringExtra(EXTRA_VOICE_ID)

        startForeground(NOTIFICATION_ID, buildNotification(countLabel))

        serviceScope.launch {
            val app = application as? TadabborApp
            val prefs = if (app != null) {
                runCatching { app.container.preferencesRepository.preferencesFlow.first() }.getOrNull()
            } else {
                null
            }
            val volume = if (app != null) {
                AudioVolumeHelper.loadSavedVolume(app)
            } else {
                AudioVolumeHelper.currentVolume()
            }
            val voiceId = explicitVoiceId
                ?: prefs?.selectedSalawatVoiceId
                ?: AudioVoicesCatalog.DEFAULT_SALAWAT_VOICE_ID
            val localFile = AudioVoicesCatalog.resolveSalawatLocalFile(this@SalawatPlaybackService, voiceId)
            mainHandler.post { playSalawat(volume, localFile) }
        }
        return START_NOT_STICKY
    }

    private fun playSalawat(volume: Float, localFile: File?) {
        releasePlayer()
        if (volume <= 0.01f) {
            cleanupAndStop()
            return
        }
        acquireWakeLock()
        requestFocus()

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val prepared = tryCreatePlayerFromFile(localFile, attrs, volume)
            ?: tryCreatePlayerFromRaw(R.raw.salawat_voice, attrs, volume)

        if (prepared == null) {
            cleanupAndStop()
            return
        }
        player = prepared
        runCatching {
            prepared.start()
            enhancer = AudioVolumeHelper.applyToMediaPlayer(prepared, volume)
        }.onFailure { cleanupAndStop() }
    }

    private fun tryCreatePlayerFromFile(
        localFile: File?,
        attrs: AudioAttributes,
        volume: Float
    ): MediaPlayer? {
        if (localFile == null || !localFile.exists() || localFile.length() <= 1024L) return null
        return try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(attrs)
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            FileInputStream(localFile).use { fis ->
                mp.setDataSource(fis.fd)
            }
            mp.setOnCompletionListener { mainHandler.post { cleanupAndStop() } }
            mp.setOnErrorListener { _, _, _ ->
                mainHandler.post { cleanupAndStop() }
                true
            }
            mp.isLooping = false
            val gain = AudioVolumeHelper.computePlayerGain(volume)
            mp.setVolume(gain, gain)
            mp.prepare()
            mp
        } catch (_: Exception) {
            null
        }
    }

    private fun tryCreatePlayerFromRaw(
        resId: Int,
        attrs: AudioAttributes,
        volume: Float
    ): MediaPlayer? {
        return try {
            val afd = resources.openRawResourceFd(resId) ?: return null
            val mp = MediaPlayer()
            mp.setAudioAttributes(attrs)
            mp.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            afd.use {
                mp.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            mp.setOnCompletionListener { mainHandler.post { cleanupAndStop() } }
            mp.setOnErrorListener { _, _, _ ->
                mainHandler.post { cleanupAndStop() }
                true
            }
            mp.isLooping = false
            val gain = AudioVolumeHelper.computePlayerGain(volume)
            mp.setVolume(gain, gain)
            mp.prepare()
            mp
        } catch (_: Exception) {
            null
        }
    }

    private fun buildNotification(text: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            REQ_OPEN,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, NotificationScheduler.CHANNEL_SALAWAT)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("صلِّ على النبي ﷺ")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
    }

    private fun acquireWakeLock() {
        releaseWakeLock()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tadabbor:salawat_wakelock").apply {
            setReferenceCounted(false)
            acquire(WAKELOCK_TIMEOUT_MS)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) runCatching { it.release() } }
        wakeLock = null
    }

    private fun requestFocus() {
        val am = audioManager ?: return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(attrs)
                .build()
            focusRequest = req
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(null, AudioManager.STREAM_ALARM, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { am.abandonAudioFocusRequest(it) }
            focusRequest = null
        } else {
            @Suppress("DEPRECATION")
            am.abandonAudioFocus(null)
        }
    }

    private fun releasePlayer() {
        AudioVolumeHelper.releaseEnhancer(enhancer)
        enhancer = null
        player?.let { runCatching { it.release() } }
        player = null
    }

    private fun cleanupAndStop() {
        releasePlayer()
        abandonFocus()
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        abandonFocus()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.example.action.PLAY_SALAWAT"
        const val ACTION_STOP = "com.example.action.STOP_SALAWAT"
        const val EXTRA_CONTENT_TEXT = "extra_salawat_text"
        const val EXTRA_VOICE_ID = "extra_salawat_voice_id"
        private const val NOTIFICATION_ID = 9003
        private const val REQ_OPEN = 9004
        private const val WAKELOCK_TIMEOUT_MS = 90_000L

        fun startIntent(context: Context, text: String? = null, voiceId: String? = null): Intent =
            Intent(context, SalawatPlaybackService::class.java).apply {
                action = ACTION_PLAY
                if (!text.isNullOrBlank()) putExtra(EXTRA_CONTENT_TEXT, text)
                if (!voiceId.isNullOrBlank()) putExtra(EXTRA_VOICE_ID, voiceId)
            }

        fun stopIntent(context: Context): Intent =
            Intent(context, SalawatPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
    }
}
