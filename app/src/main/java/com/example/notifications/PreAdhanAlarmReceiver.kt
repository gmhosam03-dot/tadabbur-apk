package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.TadabborApp
import com.example.domain.HapticsHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Fires exactly [EXTRA_MINUTES_BEFORE] minutes before each of the 5 obligatory prayers
 * (Fajr, Dhuhr, Asr, Maghrib, Isha) to show a clear Arabic pre-Adhan reminder:
 *   "حان الآن موعد الاستعداد لصلاة <الصلاة>"
 * Strictly zero AI / zero TextToSpeech. Never overlaps with an active Adhan.
 */
class PreAdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(EXTRA_PRAYER_ID)?.lowercase()
            ?.takeIf { AdhanSequence.isObligatoryPrayer(it) } ?: return
        val minutesBefore = intent.getIntExtra(EXTRA_MINUTES_BEFORE, 5).coerceIn(1, 60)

        // Never disturb an active Adhan
        if (AdhanSequence.state.value.isActive) return

        NotificationScheduler.ensureChannels(context)
        NotificationScheduler.showPreAdhanNotification(context, prayerId, minutesBefore)
        HapticsHelper.vibrateTick(context, durationMs = 60L)

        // Keep upcoming pre-Adhan alarms fresh across today & tomorrow
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? TadabborApp ?: return@launch
                val prefs = app.container.preferencesRepository.preferencesFlow.first()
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
        const val EXTRA_PRAYER_ID = "pre_adhan_prayer_id"
        const val EXTRA_MINUTES_BEFORE = "pre_adhan_minutes_before"
    }
}
