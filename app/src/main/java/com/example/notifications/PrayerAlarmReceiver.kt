package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.TadabborApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Fires at the exact prayer time (even when app is closed or screen is locked), launches the
 * foreground [AdhanPlaybackService] for the strict 3-stage sequence, and immediately reschedules
 * the next 5 upcoming prayers.
 */
class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(EXTRA_PRAYER_ID)?.lowercase()
            ?.takeIf { AdhanSequence.isObligatoryPrayer(it) } ?: return

        NotificationScheduler.ensureChannels(context)
        NotificationScheduler.cancelPreAdhanNotification(context)

        // Start dedicated foreground Adhan service directly (zero duplicate notification sound)
        runCatching {
            ContextCompat.startForegroundService(
                context,
                AdhanPlaybackService.startIntent(context, prayerId)
            )
        }

        // Immediately reschedule upcoming prayers & pre-Adhan reminders across today & tomorrow
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as TadabborApp
                val prefs = app.container.preferencesRepository.preferencesFlow.first()
                NotificationScheduler.scheduleNextPrayerAlarms(
                    context = context,
                    enabled = prefs.prayerNotificationsEnabled,
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    method = prefs.calculationMethod,
                    timeZoneId = prefs.timeZoneId,
                    manualAdjustments = prefs.prayerManualAdjustments()
                )
                NotificationScheduler.schedulePreAdhanAlarms(
                    context = context,
                    enabled = prefs.prayerNotificationsEnabled,
                    minutesBefore = prefs.preAdhanMinutesBefore,
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    method = prefs.calculationMethod,
                    timeZoneId = prefs.timeZoneId,
                    manualAdjustments = prefs.prayerManualAdjustments()
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_PRAYER_ID = "prayer_id"
        const val EXTRA_PRAYER_NAME = "prayer_name"
    }
}
