package com.example.audio

import android.content.Context
import com.example.R
import java.io.File

/**
 * Verified catalog of STRICTLY REAL HUMAN Islamic recordings (zero AI / zero TextToSpeech).
 *
 * Every external voice downloads once into app-private storage via [OfflineMediaManager]
 * (`filesDir/offline_media/`) so alarms play 100% locally offline without network lag or stutter,
 * and always falls back safely to the bundled real-human `res/raw/` recordings if not yet downloaded.
 */
data class AdhanMuezzin(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val supportsFajrPhrase: Boolean,
    val isBundled: Boolean = false,
    val bundledFajrResId: Int? = null,
    val bundledRegularResId: Int? = null,
    val remoteUrl: String? = null,
    val sizeMbLabel: String = "مدمج"
) {
    val downloadKey: String get() = "adhan_muezzin_$id"
}

data class AdhanDuaVoice(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val durationAr: String,
    val isBundled: Boolean = false,
    val bundledResId: Int = R.raw.adhan_dua,
    val remoteUrl: String? = null,
    val sizeMbLabel: String = "مدمج"
) {
    val downloadKey: String get() = "adhan_dua_$id"
}

data class SalawatVoice(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val durationAr: String,
    val isBundled: Boolean = false,
    val bundledResId: Int = R.raw.salawat_voice,
    val remoteUrl: String? = null,
    val sizeMbLabel: String = "مدمج"
) {
    val downloadKey: String get() = "salawat_voice_$id"
}

object AudioVoicesCatalog {

    const val DEFAULT_ADHAN_MUEZZIN_ID = "alafasy_bundled"
    const val DEFAULT_ADHAN_DUA_ID = "dua_bundled"
    const val DEFAULT_SALAWAT_VOICE_ID = "raad_kurdi"

    val PRE_ADHAN_MINUTE_OPTIONS: List<Pair<Int, String>> = listOf(
        0 to "إيقاف",
        1 to "١ د",
        5 to "٥ د",
        10 to "١٠ د",
        15 to "١٥ د",
        30 to "٣٠ د"
    )

    val SALAWAT_INTERVAL_OPTIONS: List<Pair<Int, String>> = listOf(
        0 to "إيقاف",
        5 to "٥ د",
        10 to "١٠ د",
        20 to "٢٠ د",
        30 to "٣٠ د",
        60 to "٦٠ د"
    )

    /** Real human Adhan muezzins (all HTTP 200 verified, zero AI/TTS). */
    val adhanMuezzins: List<AdhanMuezzin> = listOf(
        AdhanMuezzin(
            id = DEFAULT_ADHAN_MUEZZIN_ID,
            nameAr = "الشيخ مشاري راشد العفاسي (مدمج)",
            descriptionAr = "أذان الفجر الكامل مع «الصلاة خير من النوم» + أذان كامل لباقي الصلوات — يعمل فورًا بدون نت",
            supportsFajrPhrase = true,
            isBundled = true,
            bundledFajrResId = R.raw.adhan_fajr,
            bundledRegularResId = R.raw.adhan_full,
            sizeMbLabel = "مدمج"
        ),
        AdhanMuezzin(
            id = "makkah_haram",
            nameAr = "أذان الحرم المكي (جودة عالية)",
            descriptionAr = "تسجيل بشري نقي من المسجد الحرام بمكة المكرمة (٣:٢٧ د)",
            supportsFajrPhrase = false,
            remoteUrl = "https://archive.org/download/Athan_Haram_Makkah/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A7%D9%84%D8%AD%D8%B1%D9%85%20%D8%A7%D9%84%D9%85%D9%83%D9%8A%20-%20%D8%AC%D9%88%D8%AF%D8%A9%20%D8%B9%D8%A7%D9%84%D9%8A%D8%A9.mp3",
            sizeMbLabel = "٣.٢ م.ب"
        ),
        AdhanMuezzin(
            id = "minshawi",
            nameAr = "الشيخ محمد صديق المنشاوي",
            descriptionAr = "أذان خاشع من المسجد الأموي بدمشق (٣:٥٤ د)",
            supportsFajrPhrase = false,
            remoteUrl = "https://archive.org/download/Athanlelmenshawy/%D8%A3%D8%B0%D8%A7%D9%86%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%B5%D8%AF%D9%8A%D9%82%20%D8%A7%D9%84%D9%85%D9%86%D8%B4%D8%A7%D9%88%D9%8A.mp3",
            sizeMbLabel = "٥.٤ م.ب"
        ),
        AdhanMuezzin(
            id = "nasser_qatami",
            nameAr = "الشيخ ناصر القطامي",
            descriptionAr = "تسجيل بشري نقي وخاشع للأذان الكامل (٢:٢٥ د)",
            supportsFajrPhrase = false,
            remoteUrl = "https://archive.org/download/adhan.notifications/Nasser_al_Qatami_Adhan.mp3",
            sizeMbLabel = "١.١ م.ب"
        ),
        AdhanMuezzin(
            id = "ahmed_imadi",
            nameAr = "الشيخ أحمد العمادي",
            descriptionAr = "أذان كامل بصوت نقي وواضح (٢:٥٩ د)",
            supportsFajrPhrase = false,
            remoteUrl = "https://archive.org/download/adhan.notifications/Ahmed_al_Imadi_Adhan.mp3",
            sizeMbLabel = "٢.٨ م.ب"
        ),
        AdhanMuezzin(
            id = "majed_hamathani",
            nameAr = "الشيخ ماجد الهمذاني",
            descriptionAr = "أذان هادئ كامل بنقاء صوتي مرتفع (٣:٣٩ د)",
            supportsFajrPhrase = false,
            remoteUrl = "https://archive.org/download/adhan.notifications/Majed_al_Hamathani_Adhan.mp3",
            sizeMbLabel = "١.٨ م.ب"
        ),
        AdhanMuezzin(
            id = "mokhtar_slimane",
            nameAr = "الشيخ مختار حاج سليمان",
            descriptionAr = "أذان كامل بصوت بشري مميز (٣:١٥ د)",
            supportsFajrPhrase = false,
            remoteUrl = "https://archive.org/download/adhan.notifications/Mokhtar_Hadj_Slimane_Adhan.mp3",
            sizeMbLabel = "٣.١ م.ب"
        )
    )

    /** Real human post-Adhan Dua recordings ("اللهم رب هذه الدعوة التامة..."). */
    val duaVoices: List<AdhanDuaVoice> = listOf(
        AdhanDuaVoice(
            id = DEFAULT_ADHAN_DUA_ID,
            nameAr = "الدعوة التامة — التسجيل المدمج الكامل",
            descriptionAr = "صوت بشري واضح وكامل حتى النهاية بدون بتر — يعمل فورًا بدون نت",
            durationAr = "٢٤ ث",
            isBundled = true,
            bundledResId = R.raw.adhan_dua,
            sizeMbLabel = "مدمج"
        ),
        AdhanDuaVoice(
            id = "dua_archive_alt",
            nameAr = "الدعوة التامة — تسجيل بشري بديل",
            descriptionAr = "تسجيل بشري نقي لدعاء ما بعد الأذان (يُحمَّل مرة واحدة ويعمل أوفلاين)",
            durationAr = "٣٠ ث",
            isBundled = false,
            bundledResId = R.raw.adhan_dua,
            remoteUrl = "https://archive.org/download/adhan.notifications/Dua_after_Adhan.mp3",
            sizeMbLabel = "٠.٥ م.ب"
        )
    )

    /** Real human Salawat voices (all HTTP 200 verified, zero AI/TTS). */
    val salawatVoices: List<SalawatVoice> = listOf(
        SalawatVoice(
            id = DEFAULT_SALAWAT_VOICE_ID,
            nameAr = "الشيخ رعد الكردي (مدمج)",
            descriptionAr = "الصلاة الإبراهيمية بصوت بشري خاشع — يعمل فورًا بدون نت",
            durationAr = "٣٨ ث",
            isBundled = true,
            bundledResId = R.raw.salawat_voice,
            sizeMbLabel = "مدمج"
        ),
        SalawatVoice(
            id = "peshawa_kurdi",
            nameAr = "القارئ بيشه وا الكردي",
            descriptionAr = "اللهم صلّ على محمد — قصير ومناسب للتذكير المتكرر",
            durationAr = "١٥ ث",
            remoteUrl = "https://archive.org/download/20251213_20251213_2129/%D8%A7%D9%84%D9%84%D9%87%D9%85%20%D8%B5%D9%84%20%D8%B9%D9%84%D9%89%20%D9%85%D8%AD%D9%85%D8%AF%20%D9%88%D8%A2%D9%84%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%A7%D9%84%D9%82%D8%A7%D8%B1%D8%A6%20%D8%A8%D9%8A%D8%B4%D9%87%20%D9%88%D8%A7%20%D8%A7%D9%84%D9%83%D8%B1%D8%AF%D9%8A.mp3",
            sizeMbLabel = "٠.٢ م.ب"
        ),
        SalawatVoice(
            id = "naqshbandi",
            nameAr = "الشيخ سيد النقشبندي",
            descriptionAr = "اللهم صلّ على سيدنا محمد بصوت خاشع أصيل",
            durationAr = "٣٦ ث",
            remoteUrl = "https://archive.org/download/20251209_20251209_2027/%D8%A7%D9%84%D9%84%D9%87%D9%85%20%D8%B5%D9%84%20%D8%B9%D9%84%D9%89%20%D8%B3%D9%8A%D8%AF%D9%86%D8%A7%20%D9%85%D8%AD%D9%85%D8%AF%20%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D8%A7%D9%84%D9%86%D9%82%D8%B4%D8%A8%D9%86%D8%AF%D9%8A.mp3",
            sizeMbLabel = "٠.٨ م.ب"
        ),
        SalawatVoice(
            id = "yaqub",
            nameAr = "الشيخ محمد حسين يعقوب",
            descriptionAr = "تذكير بشري مؤثر بالصلاة على النبي ﷺ",
            durationAr = "٣١ ث",
            remoteUrl = "https://archive.org/download/20251209_20251209_2137/%D8%A7%D9%84%D8%B5%D9%84%D8%A7%D8%A9%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D9%86%D8%A8%D9%8A%20%20%D9%84%D9%84%D8%B4%D9%8A%D8%AE%20%D9%85%D8%AD%D9%85%D8%AF%20%D8%AD%D8%B3%D9%8A%D9%86%20%D9%8A%D8%B9%D9%82%D9%88%D8%A8.mp3",
            sizeMbLabel = "٠.٧ م.ب"
        ),
        SalawatVoice(
            id = "samir_mustafa",
            nameAr = "الشيخ سمير مصطفى",
            descriptionAr = "تذكير عفوي بالصلاة على النبي ﷺ من القلب",
            durationAr = "٣٦ ث",
            remoteUrl = "https://archive.org/download/20251210_20251210_2129/%D9%8A%D8%A7%D8%B9%D9%85%20%D8%B5%D9%84%D9%8A%20%D8%B9%D9%84%D9%89%20%D8%A7%D9%84%D9%86%D8%A8%D9%8A%2C%20%D8%B5%D9%84%20%D8%B9%D9%84%D9%8A%D9%87%20%D9%85%D9%86%20%D8%A3%D8%B9%D9%85%D8%A7%D9%82%20%D8%B9%D9%85%D9%82%D9%83%20-%20%D8%A7%D9%84%D8%B4%D9%8A%D8%AE%20%D8%B3%D9%85%D9%8A%D8%B1%20%D9%85%D8%B5%D8%B7%D9%81%D9%89.mp3",
            sizeMbLabel = "٠.٨ م.ب"
        )
    )

    fun muezzinById(id: String): AdhanMuezzin =
        adhanMuezzins.firstOrNull { it.id == id } ?: adhanMuezzins.first()

    fun duaVoiceById(id: String): AdhanDuaVoice =
        duaVoices.firstOrNull { it.id == id } ?: duaVoices.first()

    fun salawatVoiceById(id: String): SalawatVoice =
        salawatVoices.firstOrNull { it.id == id } ?: salawatVoices.first()

    /**
     * Resolves the local MP3 file for a muezzin if downloaded; returns null when the bundled
     * `res/raw/` recording should be used instead.
     *
     * For Fajr, non-Fajr-specific muezzins automatically keep the bundled Fajr Adhan
     * (with "الصلاة خير من النوم") unless [isPreview] is true.
     */
    fun resolveAdhanLocalFile(
        context: Context,
        muezzinId: String,
        prayerId: String,
        isPreview: Boolean = false
    ): File? {
        val muezzin = muezzinById(muezzinId)
        if (muezzin.isBundled) return null
        if (!isPreview && prayerId.equals("fajr", ignoreCase = true) && !muezzin.supportsFajrPhrase) {
            return null
        }
        return OfflineMediaManager.localFileIfReady(context, muezzin.downloadKey, "mp3")
    }

    fun resolveDuaLocalFile(context: Context, duaVoiceId: String): File? {
        val voice = duaVoiceById(duaVoiceId)
        if (voice.isBundled) return null
        return OfflineMediaManager.localFileIfReady(context, voice.downloadKey, "mp3")
    }

    fun resolveSalawatLocalFile(context: Context, voiceId: String): File? {
        val voice = salawatVoiceById(voiceId)
        if (voice.isBundled) return null
        return OfflineMediaManager.localFileIfReady(context, voice.downloadKey, "mp3")
    }

    fun isMuezzinReadyOffline(context: Context, muezzin: AdhanMuezzin): Boolean =
        muezzin.isBundled || OfflineMediaManager.isDownloaded(context, muezzin.downloadKey, "mp3")

    fun isDuaReadyOffline(context: Context, voice: AdhanDuaVoice): Boolean =
        voice.isBundled || OfflineMediaManager.isDownloaded(context, voice.downloadKey, "mp3")

    fun isSalawatReadyOffline(context: Context, voice: SalawatVoice): Boolean =
        voice.isBundled || OfflineMediaManager.isDownloaded(context, voice.downloadKey, "mp3")
}
