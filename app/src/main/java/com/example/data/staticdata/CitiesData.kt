package com.example.data.staticdata

import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.domain.PrayerTimeCalculator

object CitiesData {
    // مصر — جميع المحافظات (27 محافظة) بطريقة الهيئة المصرية العامة للمساحة
    val egyptGovernorates: List<CityPreset> = listOf(
        CityPreset("القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الجيزة", "مصر", 30.0131, 31.2089, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الدقهلية (المنصورة)", "مصر", 31.0409, 31.3785, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الغربية (طنطا)", "مصر", 30.7865, 31.0004, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الشرقية (الزقازيق)", "مصر", 30.5877, 31.5020, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("القليوبية (بنها)", "مصر", 30.4660, 31.1848, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("المنوفية (شبين الكوم)", "مصر", 30.5503, 31.0106, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("البحيرة (دمنهور)", "مصر", 31.0341, 30.4682, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("كفر الشيخ", "مصر", 31.1107, 30.9388, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("دمياط", "مصر", 31.4175, 31.8144, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("بورسعيد", "مصر", 31.2653, 32.3019, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الإسماعيلية", "مصر", 30.5965, 32.2715, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("السويس", "مصر", 29.9668, 32.5498, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("شمال سيناء (العريش)", "مصر", 31.1321, 33.8033, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("جنوب سيناء (الطور)", "مصر", 28.2364, 33.6254, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الفيوم", "مصر", 29.3084, 30.8428, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("بني سويف", "مصر", 29.0661, 31.0994, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("المنيا", "مصر", 28.1099, 30.7503, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("أسيوط", "مصر", 27.1809, 31.1837, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("سوهاج", "مصر", 26.5569, 31.6948, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("قنا", "مصر", 26.1551, 32.7160, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الأقصر", "مصر", 25.6872, 32.6396, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("أسوان", "مصر", 24.0889, 32.8998, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("البحر الأحمر (الغردقة)", "مصر", 27.2579, 33.8116, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الوادي الجديد (الخارجة)", "مصر", 25.4390, 30.5586, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("مطروح (مرسى مطروح)", "مصر", 31.3543, 27.2373, "Africa/Cairo", CalculationMethod.EGYPT)
    )

    // المملكة العربية السعودية — المدن الرئيسية بطريقة أم القرى
    val saudiCities: List<CityPreset> = listOf(
        CityPreset("مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("المدينة المنورة", "السعودية", 24.4672, 39.6111, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("جدة", "السعودية", 21.5433, 39.1728, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("الدمام", "السعودية", 26.4207, 50.0888, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("الخبر", "السعودية", 26.2172, 50.1971, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("الطائف", "السعودية", 21.2703, 40.4158, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("أبها", "السعودية", 18.2164, 42.5053, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("تبوك", "السعودية", 28.3835, 36.5662, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("بريدة", "السعودية", 26.3260, 43.9750, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("حائل", "السعودية", 27.5114, 41.7208, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("جازان", "السعودية", 16.8894, 42.5706, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("نجران", "السعودية", 17.4924, 44.1277, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("الجبيل", "السعودية", 27.0046, 49.6460, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("ينبع", "السعودية", 24.0895, 38.0618, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA)
    )

    // الإمارات العربية المتحدة — جميع الإمارات السبع بطريقة الإمارات
    val uaeEmirates: List<CityPreset> = listOf(
        CityPreset("أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", CalculationMethod.UAE),
        CityPreset("دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.UAE),
        CityPreset("الشارقة", "الإمارات", 25.3463, 55.4209, "Asia/Dubai", CalculationMethod.UAE),
        CityPreset("عجمان", "الإمارات", 25.4052, 55.5136, "Asia/Dubai", CalculationMethod.UAE),
        CityPreset("أم القيوين", "الإمارات", 25.5647, 55.5552, "Asia/Dubai", CalculationMethod.UAE),
        CityPreset("رأس الخيمة", "الإمارات", 25.7895, 55.9432, "Asia/Dubai", CalculationMethod.UAE),
        CityPreset("الفجيرة", "الإمارات", 25.1288, 56.3265, "Asia/Dubai", CalculationMethod.UAE)
    )

    // مدن عربية وعالمية أخرى
    val otherCities: List<CityPreset> = listOf(
        CityPreset("الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar", CalculationMethod.UMM_AL_QURA),
        CityPreset("الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", CalculationMethod.UMM_AL_QURA),
        CityPreset("عمان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL),
        CityPreset("القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL),
        CityPreset("دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus", CalculationMethod.MWL),
        CityPreset("بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut", CalculationMethod.MWL),
        CityPreset("بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad", CalculationMethod.MWL),
        CityPreset("الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca", CalculationMethod.MWL),
        CityPreset("الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", CalculationMethod.MWL),
        CityPreset("تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis", CalculationMethod.MWL),
        CityPreset("إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL),
        CityPreset("لندن", "بريطانيا", 51.5072, -0.1276, "Europe/London", CalculationMethod.MWL)
    )

    val presets: List<CityPreset> = egyptGovernorates + saudiCities + uaeEmirates + otherCities

    /**
     * Finds the nearest city/governorate preset to the given GPS coordinates.
     * Returns null only if the nearest known city is farther than [maxDistanceKm].
     */
    fun findNearest(latitude: Double, longitude: Double, maxDistanceKm: Double = 300.0): CityPreset? {
        var best: CityPreset? = null
        var bestDist = Double.MAX_VALUE
        for (city in presets) {
            val d = PrayerTimeCalculator.calculateDistanceKm(latitude, longitude, city.latitude, city.longitude)
            if (d < bestDist) {
                bestDist = d
                best = city
            }
        }
        return if (best != null && bestDist <= maxDistanceKm) best else null
    }
}
