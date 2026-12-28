package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.TadabborApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as TadabborApp
                val prefs = app.container.preferencesRepository.preferencesFlow.first()
                NotificationScheduler.ensureChannels(context)
                NotificationScheduler.scheduleSalawat(context, prefs.salawatIntervalMinutes)
                NotificationScheduler.scheduleNextPrayerAlarms(
                    context = context,
                    enabled = prefs.prayerNotificationsEnabled,
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    method = prefs.calculationMethod,
                    timeZoneId = prefs.timeZoneId
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
