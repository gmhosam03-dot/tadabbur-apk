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
 * Single source of truth for the exact 3-stage sequential Adhan workflow:
 *   1. ANNOUNCEMENT  — exact phrase: "حان الآن وقت أذان الفجر / الظهر / العصر / المغرب / العشاء"
 *   2. FULL_ADHAN    — complete authentic Adhan (Fajr includes "الصلاة خير من النوم")
 *   3. POST_ADHAN_DUA — exact post-Adhan dua with zero extra speech or delay
 */
object AdhanSequence {

    const val POST_ADHAN_DUA_AR =
        "اللهم رب هذه الدعوة التامة والصلاة القائمة آت محمداً الوسيلة والفضيلة وابعثه مقاماً محموداً الذي وعدته"

    val OBLIGATORY_PRAYER_IDS: List<String> = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    val ORDERED_ACTIVE_STAGES: List<AdhanStage> = listOf(
        AdhanStage.ANNOUNCEMENT,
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

    fun isObligatoryPrayer(prayerId: String): Boolean = prayerId in OBLIGATORY_PRAYER_IDS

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
        AdhanStage.IDLE -> AdhanStage.ANNOUNCEMENT
        AdhanStage.ANNOUNCEMENT -> AdhanStage.FULL_ADHAN
        AdhanStage.FULL_ADHAN -> AdhanStage.POST_ADHAN_DUA
        AdhanStage.POST_ADHAN_DUA -> AdhanStage.COMPLETED
        AdhanStage.COMPLETED -> AdhanStage.COMPLETED
    }
}
