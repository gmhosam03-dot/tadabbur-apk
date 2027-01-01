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

enum class RecitationStyle(
    val id: String,
    val labelAr: String,
    val shortLabelAr: String,
    val descAr: String
) {
    MURATTAL(
        id = "murattal",
        labelAr = "مرتّل",
        shortLabelAr = "مرتّل",
        descAr = "تلاوة متزنة وسريعة الفهم للقراءة اليومية والحفظ"
    ),
    MUJAWWAD(
        id = "mujawwad",
        labelAr = "مجوّد / تجويد",
        shortLabelAr = "مجوّد",
        descAr = "تلاوة مجوّدة متقنة الأحكام ومخارج الحروف"
    ),
    IJAZIYYAH(
        id = "ijaziyyah",
        labelAr = "إعجازية / خاشعة",
        shortLabelAr = "إعجازية",
        descAr = "تلاوات مؤثرة خاشعة ذات أداء صوتي مميز"
    );

    companion object {
        fun fromId(id: String): RecitationStyle = entries.firstOrNull { it.id == id } ?: MURATTAL
    }
}

enum class Reciter(
    val id: String,
    val style: RecitationStyle,
    val everyAyahFolder: String,
    val displayName: String,
    val shortName: String
) {
    // مرتّل (Murattal)
    ALAFASY("ar.alafasy", RecitationStyle.MURATTAL, "Alafasy_128kbps", "مشاري راشد العفاسي", "العفاسي"),
    ALMUAIQLY("ar.mahermuaiqly", RecitationStyle.MURATTAL, "MaherAlMuaiqly128kbps", "ماهر المعيقلي", "المعيقلي"),
    ABDULBASIT("ar.abdulbasitmurattal", RecitationStyle.MURATTAL, "Abdul_Basit_Murattal_192kbps", "عبد الباسط عبد الصمد", "عبد الباسط"),
    HUSARY("ar.husary", RecitationStyle.MURATTAL, "Husary_128kbps", "محمود خليل الحصري", "الحصري"),
    MINSHAWI("ar.minshawi", RecitationStyle.MURATTAL, "Minshawy_Murattal_128kbps", "محمد صديق المنشاوي", "المنشاوي"),
    HUDHAIFY("ar.hudhaify", RecitationStyle.MURATTAL, "Hudhaify_128kbps", "علي الحذيفي", "الحذيفي"),
    SHATRI("ar.shaatree", RecitationStyle.MURATTAL, "Abu_Bakr_Ash-Shaatree_128kbps", "أبو بكر الشاطري", "الشاطري"),

    // مجوّد / تجويد (Mujawwad / Tajweed)
    ABDULBASIT_MUJAWWAD("ar.abdulbasitmujawwad", RecitationStyle.MUJAWWAD, "Abdul_Basit_Mujawwad_128kbps", "عبد الباسط عبد الصمد (مجوّد)", "عبد الباسط"),
    HUSARY_MUJAWWAD("ar.husarymujawwad", RecitationStyle.MUJAWWAD, "Husary_128kbps_Mujawwad", "محمود خليل الحصري (مجوّد)", "الحصري"),
    MINSHAWI_MUJAWWAD("ar.minshawimujawwad", RecitationStyle.MUJAWWAD, "Minshawy_Mujawwad_192kbps", "محمد صديق المنشاوي (مجوّد)", "المنشاوي"),
    TABLAWI("ar.tablawi", RecitationStyle.MUJAWWAD, "Mohammad_al_Tablaway_128kbps", "محمد محمود الطبلاوي", "الطبلاوي"),
    AYMAN_SUWAID("ar.aymansowaid", RecitationStyle.MUJAWWAD, "Ayman_Sowaid_64kbps", "أيمن رشدي سويد (تجويد)", "أيمن سويد"),
    AL_BANNA("ar.banna", RecitationStyle.MUJAWWAD, "mahmoud_ali_al_banna_32kbps", "محمود علي البنا", "البنا"),

    // إعجازية / خاشعة (Expressive / I'jaziyyah)
    YASSER_DOSARI("ar.yasserdosari", RecitationStyle.IJAZIYYAH, "Yasser_Ad-Dussary_128kbps", "ياسر الدوسري", "الدوسري"),
    NASSER_ALQATAMI("ar.nasseralqatami", RecitationStyle.IJAZIYYAH, "Nasser_Alqatami_128kbps", "ناصر القطامي", "القطامي"),
    MUHAMMAD_JIBREEL("ar.jibreel", RecitationStyle.IJAZIYYAH, "Muhammad_Jibreel_128kbps", "محمد جبريل", "جبريل"),
    HANI_RIFAI("ar.hanirifai", RecitationStyle.IJAZIYYAH, "Hani_Rifai_192kbps", "هاني الرفاعي", "الرفاعي"),
    MUHAMMAD_AYYOUB("ar.ayyoub", RecitationStyle.IJAZIYYAH, "Muhammad_Ayyoub_128kbps", "محمد أيوب", "محمد أيوب");

    fun audioUrl(surahId: Int, ayahNumberInSurah: Int): String {
        val s = surahId.coerceIn(1, 114).toString().padStart(3, '0')
        val a = ayahNumberInSurah.coerceAtLeast(1).toString().padStart(3, '0')
        return "https://everyayah.com/data/$everyAyahFolder/$s$a.mp3"
    }

    /** Verified full-surah MP3 endpoint for resumable offline downloads (HTTP 200 + Range). */
    fun fullSurahAudioUrl(surahId: Int): String? {
        val base = when (this) {
            ALAFASY -> "https://server8.mp3quran.net/afs/"
            ALMUAIQLY -> "https://server12.mp3quran.net/maher/"
            ABDULBASIT -> "https://server7.mp3quran.net/basit/"
            HUSARY -> "https://server13.mp3quran.net/husr/"
            MINSHAWI -> "https://server10.mp3quran.net/minsh/"
            HUDHAIFY -> "https://server9.mp3quran.net/hthfi/"
            SHATRI -> "https://server11.mp3quran.net/shatri/"
            ABDULBASIT_MUJAWWAD -> "https://server7.mp3quran.net/basit/Almusshaf-Al-Mojawwad/"
            HUSARY_MUJAWWAD -> "https://server13.mp3quran.net/husr/Almusshaf-Al-Mojawwad/"
            MINSHAWI_MUJAWWAD -> "https://server10.mp3quran.net/minsh/Almusshaf-Al-Mojawwad/"
            TABLAWI -> "https://server12.mp3quran.net/tblawi/"
            AL_BANNA -> "https://server8.mp3quran.net/bna/"
            YASSER_DOSARI -> "https://server11.mp3quran.net/yasser/"
            NASSER_ALQATAMI -> "https://server6.mp3quran.net/qtm/"
            MUHAMMAD_JIBREEL -> "https://server8.mp3quran.net/jbrl/"
            HANI_RIFAI -> "https://server8.mp3quran.net/hani/"
            MUHAMMAD_AYYOUB -> "https://server8.mp3quran.net/ayyub/"
            AYMAN_SUWAID -> null
        } ?: return null
        val s = surahId.coerceIn(1, 114).toString().padStart(3, '0')
        return "$base$s.mp3"
    }

    companion object {
        fun fromId(id: String): Reciter = entries.firstOrNull { it.id == id } ?: ALAFASY

        fun byStyle(style: RecitationStyle): List<Reciter> = entries.filter { it.style == style }
    }
}

data class KidsReciter(
    val id: String,
    val displayName: String,
    val shortName: String,
    val subtitleAr: String,
    val style: RecitationStyle,
    val styleBadgeAr: String,
    val isAyahByAyah: Boolean,
    val availableSurahIds: Set<Int>,
    val everyAyahFolder: String? = null,
    val fullSurahBaseUrl: String? = null
) {
    fun ayahAudioUrl(surahId: Int, ayahNumberInSurah: Int): String? {
        val folder = everyAyahFolder ?: return null
        val s = surahId.coerceIn(1, 114).toString().padStart(3, '0')
        val a = ayahNumberInSurah.coerceAtLeast(1).toString().padStart(3, '0')
        return "https://everyayah.com/data/$folder/$s$a.mp3"
    }

    fun fullSurahAudioUrl(surahId: Int): String? {
        val base = fullSurahBaseUrl ?: return null
        val s = surahId.coerceIn(1, 114).toString().padStart(3, '0')
        return "$base$s.mp3"
    }

    fun supportsSurah(surahId: Int): Boolean = surahId in availableSurahIds

    fun firstSupportedSurahId(): Int = availableSurahIds.minOrNull() ?: 1

    fun nextSupportedSurahAfter(currentSurahId: Int): Int? =
        availableSurahIds.filter { it > currentSurahId }.minOrNull()
}

object KidsRecitersData {
    private val FULL_QURAN = (1..114).toSet()
    private val TAHA_PURE_ARABIC_SURAHS = setOf(1, 2, 18, 39, 40) + (46..57).toSet() + (67..114).toSet()
    private val BARRAK_CHILD_SURAHS = setOf(1, 12, 14, 36, 37, 44, 45) + (50..57).toSet() + (67..114).toSet()
    private val YOUSEF_KALO_SURAHS = setOf(1, 17, 18, 19, 20, 22, 36, 37, 50, 55, 69, 72) + (78..114).toSet()
    private val MELBES_SURAHS = setOf(1) + (78..114).toSet()
    private val JUZ_AMMA = (78..114).toSet()
    private val AHMAD_SAUD_JOZZ_SURAHS = setOf(78, 79) + (85..114).toSet()

    /**
     * STRICTLY REAL CHILD QURAN RECITERS ONLY (ZERO adult sheikhs, ZERO English/Urdu, ZERO synthetic TTS).
     * Every single MP3 collection was verified against live HTTP/metadata for non-empty pure Arabic audio.
     */
    val all: List<KidsReciter> = listOf(
        KidsReciter(
            id = "kids.ahmad_misbahi",
            displayName = "أحمد المصباحي",
            shortName = "أحمد المصباحي",
            subtitleAr = "قارئ طفل • المصحف المرتل كاملًا (١١٤ سورة)",
            style = RecitationStyle.MURATTAL,
            styleBadgeAr = "مرتّل • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = FULL_QURAN,
            fullSurahBaseUrl = "https://archive.org/download/002_2020bbbb0425bnnnnn/"
        ),
        KidsReciter(
            id = "kids.taha_junaid_pure",
            displayName = "محمد طه الجنيد",
            shortName = "محمد طه الجنيد",
            subtitleAr = "قارئ طفل • تلاوة عربية خاشعة بدون أي ترجمة (٦٥ سورة)",
            style = RecitationStyle.IJAZIYYAH,
            styleBadgeAr = "إعجازية • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = TAHA_PURE_ARABIC_SURAHS,
            fullSurahBaseUrl = "https://archive.org/download/muhammad_taha_aljunaid/"
        ),
        KidsReciter(
            id = "kids.muhammad_barrak",
            displayName = "محمد البراك",
            shortName = "محمد البراك",
            subtitleAr = "قارئ طفل • تلاوات خاشعة من تسجيلات الصغر (٦٣ سورة)",
            style = RecitationStyle.IJAZIYYAH,
            styleBadgeAr = "إعجازية • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = BARRAK_CHILD_SURAHS,
            fullSurahBaseUrl = "https://cdn.mp3quran.net/audio/muhammad-barrak/r1/"
        ),
        KidsReciter(
            id = "kids.yousef_kalo",
            displayName = "يوسف كالو علي",
            shortName = "يوسف كالو",
            subtitleAr = "قارئ طفل • تلاوة عربية متقنة بجودة عالية (٤٩ سورة)",
            style = RecitationStyle.MUJAWWAD,
            styleBadgeAr = "مجوّد • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = YOUSEF_KALO_SURAHS,
            fullSurahBaseUrl = "https://archive.org/download/192-kb--yosef--kalo---mp3--full--mushaf--quran--49--sora---/"
        ),
        KidsReciter(
            id = "kids.melbes_bariqi",
            displayName = "ملبس البارقي",
            shortName = "ملبس البارقي",
            subtitleAr = "قارئ طفل • الفاتحة وجزء عمّ كاملًا (٣٨ سورة)",
            style = RecitationStyle.MURATTAL,
            styleBadgeAr = "مرتّل • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = MELBES_SURAHS,
            fullSurahBaseUrl = "https://archive.org/download/Melbes-albarke-up-by-muslem/"
        ),
        KidsReciter(
            id = "kids.hassan_haidar",
            displayName = "حسن حيدر",
            shortName = "حسن حيدر",
            subtitleAr = "قارئ طفل • جزء عمّ كاملًا بتلاوة متقنة (٣٧ سورة)",
            style = RecitationStyle.MUJAWWAD,
            styleBadgeAr = "مجوّد • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = JUZ_AMMA,
            fullSurahBaseUrl = "https://archive.org/download/alfirdwsiy13568686585688333568356568gmail_078_201705/"
        ),
        KidsReciter(
            id = "kids.ahmad_saud",
            displayName = "أحمد سعود",
            shortName = "أحمد سعود",
            subtitleAr = "قارئ طفل • مختارات جزء عمّ بصوت نديّ (٣٢ سورة)",
            style = RecitationStyle.MURATTAL,
            styleBadgeAr = "مرتّل • قارئ طفل",
            isAyahByAyah = false,
            availableSurahIds = AHMAD_SAUD_JOZZ_SURAHS,
            fullSurahBaseUrl = "https://archive.org/download/JOZZ.AMMA.Ahmed-Saoud-Up-By-MusleM/"
        )
    )

    fun byStyle(style: RecitationStyle?): List<KidsReciter> =
        if (style == null) all else all.filter { it.style == style }

    fun fromId(id: String): KidsReciter = all.firstOrNull { it.id == id } ?: all.first()
}

enum class CalculationMethod(
    val id: String,
    val labelAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double? = null,
    val ishaMinutesAfterMaghrib: Int? = null,
    val fajrOffsetMinutes: Int = 0,
    val sunriseOffsetMinutes: Int = 0,
    val dhuhrOffsetMinutes: Int = 0,
    val asrOffsetMinutes: Int = 0,
    val maghribOffsetMinutes: Int = 0,
    val ishaOffsetMinutes: Int = 0
) {
    EGYPT("EGYPT", "الهيئة المصرية العامة للمساحة", 19.5, ishaAngle = 17.5),
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (السعودية)", 18.5, ishaMinutesAfterMaghrib = 90),
    UAE(
        "UAE",
        "الهيئة العامة للشؤون الإسلامية والأوقاف (الإمارات)",
        18.2,
        ishaAngle = 18.2,
        sunriseOffsetMinutes = -3,
        dhuhrOffsetMinutes = 3,
        asrOffsetMinutes = 3,
        maghribOffsetMinutes = 3
    ),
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
