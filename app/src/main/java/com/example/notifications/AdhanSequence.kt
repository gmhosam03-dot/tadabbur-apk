package com.example.notifications

import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AdhanStage {
    IDLE,
    ANNOUNCEMENT,
    FULL_ADHAN,
    POST_ADHAN_DUA,
    COMPLETED
}

data class AdhanPlaybackState(
    val isActive: Boolean = false,
    val prayerId: String = "",
    val prayerNameAr: String = "",
    val stage: AdhanStage = AdhanStage.IDLE,
    val stageLabelAr: String = ""
)

/**
 * Single source of truth for the Adhan workflow using ONLY real human Arabic recordings
 * (zero AI / TextToSpeech anywhere in the app):
 *   - Announcement text is displayed prominently in the lock-screen notification & live banner
 *     (and supports an optional real human MP3 via [rawAnnouncementResId] when available).
 *   - FULL_ADHAN     — complete real human Adhan (Fajr includes "الصلاة خير من النوم")
 *   - POST_ADHAN_DUA — complete real human post-Adhan dua immediately after Adhan finishes
 */
object AdhanSequence {

    const val POST_ADHAN_DUA_AR =
        "اللهم رب هذه الدعوة التامة والصلاة القائمة آت محمداً الوسيلة والفضيلة وابعثه مقاماً محموداً الذي وعدته"

    val OBLIGATORY_PRAYER_IDS: List<String> = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    // Strictly real human audio stages (ZERO AI/TTS)
    val ORDERED_AUDIO_STAGES: List<AdhanStage> = listOf(
        AdhanStage.FULL_ADHAN,
        AdhanStage.POST_ADHAN_DUA
    )

    private val _state = MutableStateFlow(AdhanPlaybackState())
    val state: StateFlow<AdhanPlaybackState> = _state.asStateFlow()

    fun updateState(newState: AdhanPlaybackState) {
        _state.value = newState
    }

    fun resetState() {
        _state.value = AdhanPlaybackState()
    }

    fun isObligatoryPrayer(prayerId: String): Boolean = prayerId.lowercase() in OBLIGATORY_PRAYER_IDS

    fun prayerNameAr(prayerId: String): String = when (prayerId.lowercase()) {
        "fajr" -> "الفجر"
        "dhuhr" -> "الظهر"
        "asr" -> "العصر"
        "maghrib" -> "المغرب"
        "isha" -> "العشاء"
        else -> "الفجر"
    }

    fun announcementText(prayerId: String): String = when (prayerId.lowercase()) {
        "fajr" -> "حان الآن وقت أذان الفجر"
        "dhuhr" -> "حان الآن وقت أذان الظهر"
        "asr" -> "حان الآن وقت أذان العصر"
        "maghrib" -> "حان الآن وقت أذان المغرب"
        "isha" -> "حان الآن وقت أذان العشاء"
        else -> "حان الآن وقت أذان ${prayerNameAr(prayerId)}"
    }

    /** Exact pre-Adhan reminder headline for all 5 obligatory prayers. */
    fun preAdhanTitleAr(prayerId: String): String =
        "حان الآن موعد الاستعداد لصلاة ${prayerNameAr(prayerId)}"

    /** Exact Arabic pre-Adhan body text with proper Arabic singular/dual/plural phrasing. */
    fun preAdhanBodyAr(prayerId: String, minutesBefore: Int): String {
        val prayer = prayerNameAr(prayerId)
        val remaining = when {
            minutesBefore <= 1 -> "دقيقة واحدة"
            minutesBefore == 2 -> "دقيقتان"
            minutesBefore in 3..10 -> "${com.example.domain.ArabicNormalizer.toArabicDigits(minutesBefore)} دقائق"
            else -> "${com.example.domain.ArabicNormalizer.toArabicDigits(minutesBefore)} دقيقة"
        }
        return "متبقٍ $remaining على أذان $prayer — توضأ واستعد للصلاة"
    }

    /**
     * Hook for optional real human male announcement recordings (never AI/TTS).
     * Returns null when no standalone real human recording is bundled so we strictly
     * honor the zero-AI-voice guarantee.
     */
    fun rawAnnouncementResId(prayerId: String): Int? = null

    fun rawAdhanResId(prayerId: String): Int =
        if (prayerId.equals("fajr", ignoreCase = true)) R.raw.adhan_fajr else R.raw.adhan_full

    fun rawDuaResId(): Int = R.raw.adhan_dua

    fun stageLabelAr(stage: AdhanStage, prayerId: String): String = when (stage) {
        AdhanStage.IDLE -> ""
        AdhanStage.ANNOUNCEMENT -> announcementText(prayerId)
        AdhanStage.FULL_ADHAN -> if (prayerId.equals("fajr", ignoreCase = true)) {
            "أذان الفجر الكامل"
        } else {
            "أذان ${prayerNameAr(prayerId)} الكامل"
        }
        AdhanStage.POST_ADHAN_DUA -> "دعاء ما بعد الأذان"
        AdhanStage.COMPLETED -> "تم الأذان"
    }

    fun nextStage(current: AdhanStage): AdhanStage = when (current) {
        AdhanStage.IDLE -> AdhanStage.FULL_ADHAN
        AdhanStage.ANNOUNCEMENT -> AdhanStage.FULL_ADHAN
        AdhanStage.FULL_ADHAN -> AdhanStage.POST_ADHAN_DUA
        AdhanStage.POST_ADHAN_DUA -> AdhanStage.COMPLETED
        AdhanStage.COMPLETED -> AdhanStage.COMPLETED
    }
}
