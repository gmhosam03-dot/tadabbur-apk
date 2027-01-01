package com.example.domain

import android.icu.util.IslamicCalendar
import android.os.Build
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerEntry
import com.example.data.model.PrayerSchedule
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    private val hijriMonths = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun calculateSchedule(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone = TimeZone.getDefault(),
        nowMillis: Long = System.currentTimeMillis(),
        manualAdjustments: Map<String, Int> = emptyMap()
    ): PrayerSchedule {
        val today = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val todayEntries = calculateForDate(
            year = today.get(Calendar.YEAR),
            month1Based = today.get(Calendar.MONTH) + 1,
            day = today.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZone = timeZone,
            manualAdjustments = manualAdjustments
        )

        val upcomingToday = todayEntries.firstOrNull { it.timeMillis > nowMillis && it.id != "sunrise" }
        val nextPrayer: PrayerEntry
        val markedPrayers: List<PrayerEntry>

        if (upcomingToday != null) {
            nextPrayer = upcomingToday.copy(isNext = true)
            markedPrayers = todayEntries.map { it.copy(isNext = it.id == upcomingToday.id) }
        } else {
            val tomorrow = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowFajr = calculateForDate(
                year = tomorrow.get(Calendar.YEAR),
                month1Based = tomorrow.get(Calendar.MONTH) + 1,
                day = tomorrow.get(Calendar.DAY_OF_MONTH),
                latitude = latitude,
                longitude = longitude,
                method = method,
                timeZone = timeZone,
                manualAdjustments = manualAdjustments
            ).first().copy(isNext = true)
            nextPrayer = tomorrowFajr
            markedPrayers = todayEntries.map { it.copy(isNext = false) }
        }

        return PrayerSchedule(
            prayers = markedPrayers,
            nextPrayer = nextPrayer,
            qiblaBearingDegrees = calculateQiblaBearing(latitude, longitude),
            distanceToKaabaKm = calculateDistanceKm(latitude, longitude, KAABA_LAT, KAABA_LNG),
            hijriDateAr = formatHijriDate(nowMillis, timeZone)
        )
    }

    fun calculateForDate(
        year: Int,
        month1Based: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone = TimeZone.getDefault(),
        manualAdjustments: Map<String, Int> = emptyMap()
    ): List<PrayerEntry> {
        val noonCal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = timeZone.getOffset(noonCal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month1Based, day) - longitude / (15.0 * 24.0)

        // Standard iterative solar angle refinement (PrayTimes / USNO).
        // Stored in fractions of a day during iteration so jd + t is always in days.
        var fajr = 5.0 / 24.0
        var sunrise = 6.0 / 24.0
        var dhuhr = 12.0 / 24.0
        var asr = 13.0 / 24.0
        var sunset = 18.0 / 24.0
        var isha = 18.0 / 24.0

        val sunriseAngle = 0.833 // standard atmospheric refraction + solar radius

        repeat(2) {
            fajr = sunAngleTime(jd + fajr, latitude, method.fajrAngle, directionCCW = true) / 24.0
            sunrise = sunAngleTime(jd + sunrise, latitude, sunriseAngle, directionCCW = true) / 24.0
            dhuhr = midDay(jd + dhuhr) / 24.0
            asr = asrTime(jd + asr, latitude, shadowFactor = 1.0) / 24.0
            sunset = sunAngleTime(jd + sunset, latitude, sunriseAngle, directionCCW = false) / 24.0
            isha = if (method.ishaAngle != null) {
                sunAngleTime(jd + isha, latitude, method.ishaAngle, directionCCW = false) / 24.0
            } else {
                sunset
            }
        }

        val ishaMinutesAfterMaghrib = when {
            method == CalculationMethod.UMM_AL_QURA && isRamadanDate(noonCal.timeInMillis, timeZone) -> 120
            else -> method.ishaMinutesAfterMaghrib
        }

        val fajrLocal = fixHour(fajr * 24.0 + tzOffsetHours - longitude / 15.0)
        val sunriseLocal = fixHour(sunrise * 24.0 + tzOffsetHours - longitude / 15.0)
        val dhuhrLocal = fixHour(dhuhr * 24.0 + tzOffsetHours - longitude / 15.0)
        val asrLocal = fixHour(asr * 24.0 + tzOffsetHours - longitude / 15.0)
        val maghribLocal = fixHour(sunset * 24.0 + tzOffsetHours - longitude / 15.0)
        val ishaLocal = if (ishaMinutesAfterMaghrib != null) {
            fixHour(maghribLocal + ishaMinutesAfterMaghrib / 60.0)
        } else {
            fixHour(isha * 24.0 + tzOffsetHours - longitude / 15.0)
        }

        fun hoursToMillis(hours: Double, offsetMinutes: Int = 0): Long {
            val totalMinutes = Math.round((hours * 60.0) + offsetMinutes).toInt()
            val dayDelta = floor(totalMinutes / 1440.0).toInt()
            val minuteOfDay = ((totalMinutes % 1440) + 1440) % 1440
            val hour = minuteOfDay / 60
            val minute = minuteOfDay % 60
            return Calendar.getInstance(timeZone).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month1Based - 1)
                set(Calendar.DAY_OF_MONTH, day)
                add(Calendar.DAY_OF_MONTH, dayDelta)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        fun manualOffset(id: String): Int = (manualAdjustments[id] ?: 0).coerceIn(-60, 60)

        return listOf(
            PrayerEntry("fajr", "الفجر", hoursToMillis(fajrLocal, method.fajrOffsetMinutes + manualOffset("fajr"))),
            PrayerEntry("sunrise", "الشروق", hoursToMillis(sunriseLocal, method.sunriseOffsetMinutes)),
            PrayerEntry("dhuhr", "الظهر", hoursToMillis(dhuhrLocal, method.dhuhrOffsetMinutes + manualOffset("dhuhr"))),
            PrayerEntry("asr", "العصر", hoursToMillis(asrLocal, method.asrOffsetMinutes + manualOffset("asr"))),
            PrayerEntry("maghrib", "المغرب", hoursToMillis(maghribLocal, method.maghribOffsetMinutes + manualOffset("maghrib"))),
            PrayerEntry("isha", "العشاء", hoursToMillis(ishaLocal, method.ishaOffsetMinutes + manualOffset("isha")))
        )
    }

    private fun isRamadanDate(millis: Long, timeZone: TimeZone): Boolean {
        return try {
            val cal = IslamicCalendar()
            cal.timeZone = android.icu.util.TimeZone.getTimeZone(timeZone.id)
            cal.timeInMillis = millis
            cal.get(IslamicCalendar.MONTH) == 8 // 0-based Ramadan
        } catch (_: Exception) {
            false
        }
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLng = Math.toRadians(KAABA_LNG - longitude)

        val y = sin(dLng)
        val x = cos(lat1) * tan(lat2) - sin(lat1) * cos(dLng)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun calculateDistanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val rLat1 = Math.toRadians(lat1)
        val rLat2 = Math.toRadians(lat2)
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(rLat1) * cos(rLat2) * sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    fun getHijriDateInfo(
        millis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): com.example.data.model.HijriDateInfo {
        val cal = IslamicCalendar()
        cal.timeZone = android.icu.util.TimeZone.getTimeZone(timeZone.id)
        cal.timeInMillis = millis
        val day = cal.get(IslamicCalendar.DAY_OF_MONTH)
        val month0 = cal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val year = cal.get(IslamicCalendar.YEAR)
        val month1 = month0 + 1
        val isRamadan = month1 == 9

        val daysUntilRamadan = if (isRamadan) {
            0
        } else {
            val target = IslamicCalendar()
            target.timeZone = cal.timeZone
            target.clear()
            val targetYear = if (month1 < 9) year else year + 1
            target.set(IslamicCalendar.YEAR, targetYear)
            target.set(IslamicCalendar.MONTH, 8) // 0-based Ramadan
            target.set(IslamicCalendar.DAY_OF_MONTH, 1)
            val diffDays = ((target.timeInMillis - millis) / 86_400_000L).toInt()
            diffDays.coerceAtLeast(1)
        }

        val monthName = hijriMonths[month0]
        return com.example.data.model.HijriDateInfo(
            year = year,
            month = month1,
            day = day,
            monthNameAr = monthName,
            formattedAr = "${ArabicNormalizer.toArabicDigits(day)} $monthName ${ArabicNormalizer.toArabicDigits(year)} هـ",
            daysUntilRamadan = daysUntilRamadan,
            isRamadan = isRamadan
        )
    }

    fun hijriMonthName(month1Based: Int): String =
        hijriMonths[(month1Based - 1).coerceIn(0, 11)]

    fun formatHijriDate(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        return try {
            getHijriDateInfo(millis, timeZone).formattedAr
        } catch (_: Exception) {
            ""
        }
    }

    fun formatTimeAr(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = minute.toString().padStart(2, '0')
        return "${ArabicNormalizer.toArabicDigits("$hour12:$minStr")} $period"
    }

    fun formatTime12En(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = millis }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val period = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minStr = minute.toString().padStart(2, '0')
        return "$hour12:$minStr $period"
    }

    fun formatCountdownAr(remainingMillis: Long): String {
        val safe = remainingMillis.coerceAtLeast(0L) / 1000L
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        val raw = "%02d:%02d:%02d".format(hours, minutes, seconds)
        return ArabicNormalizer.toArabicDigits(raw)
    }

    fun formatCountdownEn(remainingMillis: Long): String {
        val safe = remainingMillis.coerceAtLeast(0L) / 1000L
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        var eqT = q / 15.0 - fixHour(ra)
        if (eqT > 12.0) eqT -= 24.0
        if (eqT < -12.0) eqT += 24.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqT
    }

    private fun midDay(jd: Double): Double {
        val (_, eqT) = sunPosition(jd)
        return fixHour(12.0 - eqT)
    }

    private fun sunAngleTime(jd: Double, latitude: Double, angle: Double, directionCCW: Boolean): Double {
        val (decl, _) = sunPosition(jd)
        val noon = midDay(jd)
        val numerator = -sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)
        val denominator = cosDeg(decl) * cosDeg(latitude)
        val cosH = (numerator / denominator).coerceIn(-1.0, 1.0)
        val t = acosDeg(cosH) / 15.0
        return noon + if (directionCCW) -t else t
    }

    private fun asrTime(jd: Double, latitude: Double, shadowFactor: Double): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -acotDeg(shadowFactor + tanDeg(abs(latitude - decl)))
        return sunAngleTime(jd, latitude, angle, directionCCW = false)
    }

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)
    private fun sinDeg(d: Double): Double = sin(d * PI / 180.0)
    private fun cosDeg(d: Double): Double = cos(d * PI / 180.0)
    private fun tanDeg(d: Double): Double = tan(d * PI / 180.0)
    private fun asinDeg(x: Double): Double = asin(x) * 180.0 / PI
    private fun acosDeg(x: Double): Double = acos(x) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double): Double = atan2(y, x) * 180.0 / PI
    private fun acotDeg(x: Double): Double = atan(1.0 / x) * 180.0 / PI
}
