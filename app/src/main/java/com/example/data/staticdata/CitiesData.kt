package com.example.data.staticdata

import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset

object CitiesData {
    val presets: List<CityPreset> = listOf(
        CityPreset("مكة المكرمة", "السعودية", 21.4225, 39.8262, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("المدينة المنورة", "السعودية", 24.4672, 39.6111, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("جدة", "السعودية", 21.5433, 39.1728, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityPreset("القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPT),
        CityPreset("دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityPreset("أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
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
}
