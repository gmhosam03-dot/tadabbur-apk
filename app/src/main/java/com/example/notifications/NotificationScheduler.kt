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
import com.example.MainActivity
import com.example.R
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerEntry
import com.example.domain.PrayerTimeCalculator
import java.util.Calendar
import java.util.TimeZone

object NotificationScheduler {
    const val CHANNEL_PRAYER = "tadabbor_prayer_channel"
    const val CHANNEL_ADHAN_SERVICE = "tadabbor_adhan_service_channel"
    const val CHANNEL_SALAWAT = "tadabbor_salawat_channel"

    private const val REQ_SALAWAT = 9001
    private const val REQ_PRAYER_BASE = 8000
    private const val REQ_ALARM_CLOCK_SHOW = 8050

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

        // Silent high-importance channel for the foreground AdhanPlaybackService so the
        // notification chime NEVER overlaps the spoken announcement or Adhan audio.
        val adhanServiceChannel = NotificationChannel(
            CHANNEL_ADHAN_SERVICE,
            "الأذان الكامل",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تشغيل إعلان الصلاة والأذان الكامل ودعاء ما بعد الأذان"
            enableVibration(true)
            setSound(null, null)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        val salawatChannel = NotificationChannel(
            CHANNEL_SALAWAT,
            context.getString(R.string.notif_channel_salawat),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notif_channel_salawat_desc)
            enableVibration(false)
            setSound(null, null)
        }

        manager.createNotificationChannel(prayerChannel)
        manager.createNotificationChannel(adhanServiceChannel)
        manager.createNotificationChannel(salawatChannel)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    /**
     * Computes the next 5 upcoming obligatory prayers (Fajr, Dhuhr, Asr, Maghrib, Isha —
     * excluding Sunrise) spanning today and tomorrow so tomorrow's Fajr is ALWAYS scheduled
     * even right after Isha.
     */
    fun upcomingObligatoryPrayers(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PrayerEntry> {
        val today = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val tomorrow = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val todayEntries = PrayerTimeCalculator.calculateForDate(
            year = today.get(Calendar.YEAR),
            month1Based = today.get(Calendar.MONTH) + 1,
            day = today.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZone = timeZone
        )
        val tomorrowEntries = PrayerTimeCalculator.calculateForDate(
            year = tomorrow.get(Calendar.YEAR),
            month1Based = tomorrow.get(Calendar.MONTH) + 1,
            day = tomorrow.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZone = timeZone
        )

        return (todayEntries + tomorrowEntries)
            .filter { AdhanSequence.isObligatoryPrayer(it.id) && it.timeMillis > nowMillis + 1_000L }
            .take(5)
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
        scheduleExactOrFallback(alarmManager, triggerAt, pi, useAlarmClock = false, context = context)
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
        val upcoming = upcomingObligatoryPrayers(
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZone = tz
        )

        upcoming.forEachIndexed { index, prayer ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, prayer.nameAr)
                putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_ID, prayer.id)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQ_PRAYER_BASE + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            // Use AlarmClock for the very next prayer so it wakes locked screens out of Doze
            // accurately to the exact minute even when the app is completely closed.
            scheduleExactOrFallback(
                alarmManager = alarmManager,
                triggerAtMillis = prayer.timeMillis,
                pi = pi,
                useAlarmClock = (index == 0),
                context = context
            )
        }
    }

    private fun scheduleExactOrFallback(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pi: PendingIntent,
        useAlarmClock: Boolean,
        context: Context
    ) {
        val hasExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        try {
            if (hasExact && useAlarmClock) {
                val showIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                val showPi = PendingIntent.getActivity(
                    context,
                    REQ_ALARM_CLOCK_SHOW,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, showPi), pi)
            } else if (hasExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
