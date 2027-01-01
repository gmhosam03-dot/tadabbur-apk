package com.example.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.TadabborApp
import com.example.domain.ArabicNormalizer
import com.example.domain.HapticsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SalawatAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationScheduler.ensureChannels(context)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as TadabborApp
                val prefs = app.container.preferencesRepository.preferencesFlow.first()
                if (prefs.salawatIntervalMinutes <= 0) return@launch

                val newCount = app.container.quranRepository.incrementSalawat()
                val text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ • عداد اليوم: ${ArabicNormalizer.toArabicDigits(newCount)}"

                if (prefs.salawatVibrateEnabled) {
                    HapticsHelper.vibrateTick(context, durationMs = 55L)
                }

                // Play real human Salawat voice loudly via Foreground Service (works when locked/closed!)
                // Automatically skip voice audio if Quran/video playback is active and user opted in.
                val mediaIsPlaying = com.example.audio.PlaybackSharedState.current().isPlaying ||
                    com.example.audio.VideoPlaybackTracker.isPlaying
                val shouldMuteForMedia = prefs.salawatPauseDuringMedia && mediaIsPlaying
                if (prefs.salawatSoundEnabled && !AdhanSequence.state.value.isActive && !shouldMuteForMedia) {
                    runCatching {
                        ContextCompat.startForegroundService(
                            context,
                            SalawatPlaybackService.startIntent(context, text)
                        )
                    }
                }

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val contentPi = PendingIntent.getActivity(
                    context,
                    9002,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_SALAWAT)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("صلِّ على النبي ﷺ")
                    .setContentText(text)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setSilent(true)
                    .setContentIntent(contentPi)
                    .build()

                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(9002, notification)

                NotificationScheduler.scheduleSalawat(context, prefs.salawatIntervalMinutes)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
