package com.example.data.model

data class SurahMeta(
    val id: Int,
    val name: String,
    val namePlain: String,
    val englishName: String,
    val revelationType: String,
    val ayahCount: Int
)

data class AyahItem(
    val numberInSurah: Int,
    val globalNumber: Int,
    val page: Int,
    val juz: Int,
    val text: String,
    val tafsir: String
)

data class JuzInfo(
    val juz: Int,
    val startSurah: Int,
    val startAyah: Int,
    val endSurah: Int,
    val endAyah: Int,
    val count: Int
)

data class MushafPageInfo(
    val page: Int,
    val startSurah: Int,
    val startAyah: Int,
    val count: Int
)

data class MushafPageSegment(
    val surah: SurahMeta,
    val showHeader: Boolean,
    val showBasmala: Boolean,
    val ayahs: List<AyahItem>
)

data class MushafPageData(
    val pageNumber: Int,
    val juzNumber: Int,
    val segments: List<MushafPageSegment>
)

data class QuranSearchResult(
    val surahId: Int,
    val surahName: String,
    val ayahNumber: Int,
    val globalNumber: Int,
    val text: String
)

data class DailyReflectionRef(
    val surahId: Int,
    val ayahNumber: Int,
    val reflection: String
)

data class DailyAyahUi(
    val surahId: Int,
    val surahName: String,
    val ayahNumber: Int,
    val globalNumber: Int,
    val text: String,
    val tafsir: String,
    val reflection: String
)

enum class ZekrCategory(val titleAr: String, val subtitleAr: String, val prefix: String) {
    MORNING("أذكار الصباح", "حصن المسلم مع إشراقة الفجر", "m_"),
    EVENING("أذكار المساء", "سكينة وطمأنينة عند المغيب", "e_"),
    WAKE_UP("الاستيقاظ", "حمد الله عند بدء يوم جديد", "w_"),
    SLEEP("أذكار النوم", "حفظ وبركة قبل المنام", "s_"),
    AFTER_PRAYER("بعد الصلاة", "أذكار مأثورة عقب التسليم", "p_")
}

data class ZekrItem(
    val id: String,
    val category: ZekrCategory,
    val text: String,
    val targetCount: Int,
    val virtue: String = ""
)

enum class DuaCategory(val titleAr: String) {
    QURAN("أدعية قرآنية"),
    PROPHETIC("أدعية نبوية"),
    RIZQ("الرزق والبركة"),
    FORGIVENESS("المغفرة والتوبة"),
    HEALING("الشفاء والعافية"),
    GUIDANCE("الهداية والثبات")
}

data class DuaItem(
    val id: String,
    val category: DuaCategory,
    val text: String,
    val source: String
)

data class NameOfAllah(
    val number: Int,
    val name: String,
    val meaning: String
)

data class HadithItem(
    val id: Int,
    val text: String,
    val chapter: String = "",
    val chapterId: Int = 0
)

data class SeeraChapter(
    val number: Int,
    val title: String,
    val period: String,
    val summary: String,
    val lesson: String
)

data class IslamicEvent(
    val title: String,
    val hijriMonth: Int, // 1..12
    val hijriDay: Int,
    val description: String
)

enum class Reciter(
    val id: String,
    val bitrate: Int,
    val displayName: String,
    val shortName: String
) {
    ALAFASY("ar.alafasy", 128, "مشاري راشد العفاسي", "العفاسي"),
    ALMUAIQLY("ar.mahermuaiqly", 128, "ماهر المعيقلي", "المعيقلي"),
    ABDULBASIT("ar.abdulbasitmurattal", 192, "عبد الباسط عبد الصمد", "عبد الباسط"),
    HUSARY("ar.husary", 128, "محمود خليل الحصري", "الحصري"),
    MINSHAWI("ar.minshawi", 128, "محمد صديق المنشاوي", "المنشاوي"),
    HUDHAIFY("ar.hudhaify", 128, "علي الحذيفي", "الحذيفي");

    fun audioUrl(globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/$bitrate/$id/$globalAyahNumber.mp3"

    companion object {
        fun fromId(id: String): Reciter = entries.firstOrNull { it.id == id } ?: ALAFASY
    }
}

enum class CalculationMethod(
    val id: String,
    val labelAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double? = null,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    EGYPT("EGYPT", "الهيئة المصرية العامة للمساحة", 19.5, ishaAngle = 17.5),
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (السعودية)", 18.5, ishaMinutesAfterMaghrib = 90),
    UAE("UAE", "الهيئة العامة للشؤون الإسلامية والأوقاف (الإمارات)", 18.2, ishaAngle = 18.2),
    MWL("MWL", "رابطة العالم الإسلامي", 18.0, ishaAngle = 17.0),
    ISNA("ISNA", "أمريكا الشمالية (ISNA)", 15.0, ishaAngle = 15.0),
    KARACHI("KARACHI", "جامعة العلوم الإسلامية (كراتشي)", 18.0, ishaAngle = 18.0);

    companion object {
        fun fromId(id: String): CalculationMethod = entries.firstOrNull { it.id == id } ?: EGYPT
    }
}

data class CityPreset(
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: CalculationMethod
)

data class PrayerEntry(
    val id: String,
    val nameAr: String,
    val timeMillis: Long,
    val isNext: Boolean = false
)

data class PrayerSchedule(
    val prayers: List<PrayerEntry>,
    val nextPrayer: PrayerEntry,
    val qiblaBearingDegrees: Double,
    val distanceToKaabaKm: Double,
    val hijriDateAr: String
)

data class HijriDateInfo(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val monthNameAr: String,
    val formattedAr: String,
    val daysUntilRamadan: Int,
    val isRamadan: Boolean
)
