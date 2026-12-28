package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.example.R
import com.example.data.model.CalculationMethod
import com.example.domain.PrayerTimeCalculator
import java.util.TimeZone

object NotificationScheduler {
    const val CHANNEL_PRAYER = "tadabbor_prayer_channel"
    const val CHANNEL_SALAWAT = "tadabbor_salawat_channel"

    private const val REQ_SALAWAT = 9001
    private const val REQ_PRAYER_BASE = 8000

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val prayerSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            context.getString(R.string.notif_channel_prayer),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_prayer_desc)
            enableVibration(true)
            setSound(prayerSound, audioAttrs)
        }

        val salawatChannel = NotificationChannel(
            CHANNEL_SALAWAT,
            context.getString(R.string.notif_channel_salawat),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_salawat_desc)
            enableVibration(false)
            setSound(null, null) // Controlled explicitly based on user preference
        }

        manager.createNotificationChannel(prayerChannel)
        manager.createNotificationChannel(salawatChannel)
    }

    fun scheduleSalawat(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SalawatAlarmReceiver::class.java).apply {
            putExtra("interval_minutes", intervalMinutes)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_SALAWAT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pi)
        if (intervalMinutes <= 0) return

        val triggerAt = System.currentTimeMillis() + intervalMinutes * 60_000L
        scheduleSafely(alarmManager, triggerAt, pi)
    }

    fun scheduleNextPrayerAlarms(
        context: Context,
        enabled: Boolean,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZoneId: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Cancel existing prayer alarms
        for (i in 0 until 6) {
            val cancelIntent = Intent(context, PrayerAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                REQ_PRAYER_BASE + i,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        }

        if (!enabled) return

        val tz = TimeZone.getTimeZone(timeZoneId)
        val schedule = PrayerTimeCalculator.calculateSchedule(
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZone = tz
        )
        val now = System.currentTimeMillis()
        schedule.prayers.filter { it.id != "sunrise" }.forEachIndexed { index, prayer ->
            if (prayer.timeMillis > now) {
                val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra("prayer_name", prayer.nameAr)
                    putExtra("prayer_id", prayer.id)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    REQ_PRAYER_BASE + index,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleSafely(alarmManager, prayer.timeMillis, pi)
            }
        }
    }

    private fun scheduleSafely(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
