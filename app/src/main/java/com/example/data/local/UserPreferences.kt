package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CalculationMethod
import com.example.data.model.KidsRecitersData
import com.example.data.model.RecitationStyle
import com.example.data.model.Reciter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.tadabborDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tadabbor_preferences"
)

data class AppPreferencesState(
    val darkMode: Boolean = false,
    val quranFontSizeSp: Float = 26f,
    val lastSurahId: Int = 1,
    val lastAyahNumber: Int = 1,
    val lastSurahName: String = "سُورَةُ ٱلْفَاتِحَةِ",
    val selectedRecitationStyle: RecitationStyle = RecitationStyle.MURATTAL,
    val selectedReciter: Reciter = Reciter.ALAFASY,
    val selectedKidsStyle: RecitationStyle = RecitationStyle.MURATTAL,
    val selectedKidsReciterId: String = KidsRecitersData.all.first().id,
    val salawatIntervalMinutes: Int = 0, // 0 = off, 5, 10
    val salawatSoundEnabled: Boolean = true,
    val salawatVibrateEnabled: Boolean = true,
    val prayerNotificationsEnabled: Boolean = true,
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val cityNameAr: String = "القاهرة",
    val countryNameAr: String = "مصر",
    val timeZoneId: String = "Africa/Cairo",
    val calculationMethod: CalculationMethod = CalculationMethod.EGYPT,
    val tasbeehTarget: Int = 33,
    val selectedTasbeehPhraseIndex: Int = 0,
    val audioRepeatCount: Int = 1, // 1, 3, 5, or 0 for infinite repeat
    val ramadanModeEnabled: Boolean = false,
    val masterVolume: Float = 1.0f, // 0.0f..1.0f, default 1.0f = loud & clear on first install
    val salawatPauseDuringMedia: Boolean = true,
    val preAdhanMinutesBefore: Int = 5, // 0 = off, 1/5/10/15/30 min before every obligatory prayer
    val selectedAdhanMuezzinId: String = com.example.audio.AudioVoicesCatalog.DEFAULT_ADHAN_MUEZZIN_ID,
    val selectedAdhanDuaId: String = com.example.audio.AudioVoicesCatalog.DEFAULT_ADHAN_DUA_ID,
    val selectedSalawatVoiceId: String = com.example.audio.AudioVoicesCatalog.DEFAULT_SALAWAT_VOICE_ID,
    val fajrAdjustMin: Int = 0,
    val dhuhrAdjustMin: Int = 0,
    val asrAdjustMin: Int = 0,
    val maghribAdjustMin: Int = 0,
    val ishaAdjustMin: Int = 0,
    val videoPositionsJson: String = "{}",
    val lastVideoId: String = "",
    val lastVideoTitle: String = ""
) {
    fun prayerManualAdjustments(): Map<String, Int> = mapOf(
        "fajr" to fajrAdjustMin,
        "dhuhr" to dhuhrAdjustMin,
        "asr" to asrAdjustMin,
        "maghrib" to maghribAdjustMin,
        "isha" to ishaAdjustMin
    )

    fun videoPositionMs(videoId: String): Long =
        UserPreferencesRepository.parseVideoPositions(videoPositionsJson)[videoId] ?: 0L
}

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val LAST_SURAH_ID = intPreferencesKey("last_surah_id")
        val LAST_AYAH_NUMBER = intPreferencesKey("last_ayah_number")
        val LAST_SURAH_NAME = stringPreferencesKey("last_surah_name")
        val RECITATION_STYLE = stringPreferencesKey("recitation_style")
        val RECITER = stringPreferencesKey("reciter")
        val KIDS_STYLE = stringPreferencesKey("kids_style")
        val KIDS_RECITER_ID = stringPreferencesKey("kids_reciter_id")
        val SALAWAT_INTERVAL = intPreferencesKey("salawat_interval")
        val SALAWAT_SOUND = booleanPreferencesKey("salawat_sound")
        val SALAWAT_VIBRATE = booleanPreferencesKey("salawat_vibrate")
        val SALAWAT_PAUSE_MEDIA = booleanPreferencesKey("salawat_pause_media")
        val PRAYER_NOTIF = booleanPreferencesKey("prayer_notif")
        val PRE_ADHAN_MINUTES = intPreferencesKey("pre_adhan_minutes")
        val ADHAN_MUEZZIN_ID = stringPreferencesKey("adhan_muezzin_id")
        val ADHAN_DUA_ID = stringPreferencesKey("adhan_dua_id")
        val SALAWAT_VOICE_ID = stringPreferencesKey("salawat_voice_id")
        val LAT = doublePreferencesKey("lat")
        val LNG = doublePreferencesKey("lng")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val TIME_ZONE = stringPreferencesKey("time_zone")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")
        val TASBEEH_PHRASE_INDEX = intPreferencesKey("tasbeeh_phrase_index")
        val AUDIO_REPEAT = intPreferencesKey("audio_repeat")
        val RAMADAN_MODE = booleanPreferencesKey("ramadan_mode")
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val FAJR_ADJUST_MIN = intPreferencesKey("fajr_adjust_min")
        val DHUHR_ADJUST_MIN = intPreferencesKey("dhuhr_adjust_min")
        val ASR_ADJUST_MIN = intPreferencesKey("asr_adjust_min")
        val MAGHRIB_ADJUST_MIN = intPreferencesKey("maghrib_adjust_min")
        val ISHA_ADJUST_MIN = intPreferencesKey("isha_adjust_min")
        val VIDEO_POSITIONS_JSON = stringPreferencesKey("video_positions_json")
        val LAST_VIDEO_ID = stringPreferencesKey("last_video_id")
        val LAST_VIDEO_TITLE = stringPreferencesKey("last_video_title")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.tadabborDataStore.data.map { p ->
        AppPreferencesState(
            darkMode = p[Keys.DARK_MODE] ?: false,
            quranFontSizeSp = (p[Keys.QURAN_FONT_SIZE] ?: 26f).coerceIn(18f, 40f),
            lastSurahId = p[Keys.LAST_SURAH_ID] ?: 1,
            lastAyahNumber = p[Keys.LAST_AYAH_NUMBER] ?: 1,
            lastSurahName = p[Keys.LAST_SURAH_NAME] ?: "سُورَةُ ٱلْفَاتِحَةِ",
            selectedRecitationStyle = RecitationStyle.fromId(
                p[Keys.RECITATION_STYLE] ?: Reciter.fromId(p[Keys.RECITER] ?: Reciter.ALAFASY.id).style.id
            ),
            selectedReciter = Reciter.fromId(p[Keys.RECITER] ?: Reciter.ALAFASY.id),
            selectedKidsStyle = RecitationStyle.fromId(p[Keys.KIDS_STYLE] ?: RecitationStyle.MURATTAL.id),
            selectedKidsReciterId = p[Keys.KIDS_RECITER_ID] ?: KidsRecitersData.all.first().id,
            salawatIntervalMinutes = p[Keys.SALAWAT_INTERVAL] ?: 0,
            salawatSoundEnabled = p[Keys.SALAWAT_SOUND] ?: true,
            salawatVibrateEnabled = p[Keys.SALAWAT_VIBRATE] ?: true,
            salawatPauseDuringMedia = p[Keys.SALAWAT_PAUSE_MEDIA] ?: true,
            prayerNotificationsEnabled = p[Keys.PRAYER_NOTIF] ?: true,
            preAdhanMinutesBefore = (p[Keys.PRE_ADHAN_MINUTES] ?: 5).coerceIn(0, 60),
            selectedAdhanMuezzinId = p[Keys.ADHAN_MUEZZIN_ID] ?: com.example.audio.AudioVoicesCatalog.DEFAULT_ADHAN_MUEZZIN_ID,
            selectedAdhanDuaId = p[Keys.ADHAN_DUA_ID] ?: com.example.audio.AudioVoicesCatalog.DEFAULT_ADHAN_DUA_ID,
            selectedSalawatVoiceId = p[Keys.SALAWAT_VOICE_ID] ?: com.example.audio.AudioVoicesCatalog.DEFAULT_SALAWAT_VOICE_ID,
            latitude = p[Keys.LAT] ?: 30.0444,
            longitude = p[Keys.LNG] ?: 31.2357,
            cityNameAr = p[Keys.CITY_NAME] ?: "القاهرة",
            countryNameAr = p[Keys.COUNTRY_NAME] ?: "مصر",
            timeZoneId = p[Keys.TIME_ZONE] ?: "Africa/Cairo",
            calculationMethod = CalculationMethod.fromId(p[Keys.CALC_METHOD] ?: CalculationMethod.EGYPT.id),
            tasbeehTarget = p[Keys.TASBEEH_TARGET] ?: 33,
            selectedTasbeehPhraseIndex = p[Keys.TASBEEH_PHRASE_INDEX] ?: 0,
            audioRepeatCount = p[Keys.AUDIO_REPEAT] ?: 1,
            ramadanModeEnabled = p[Keys.RAMADAN_MODE] ?: false,
            masterVolume = (p[Keys.MASTER_VOLUME] ?: 1.0f).coerceIn(0f, 1f),
            fajrAdjustMin = (p[Keys.FAJR_ADJUST_MIN] ?: 0).coerceIn(-60, 60),
            dhuhrAdjustMin = (p[Keys.DHUHR_ADJUST_MIN] ?: 0).coerceIn(-60, 60),
            asrAdjustMin = (p[Keys.ASR_ADJUST_MIN] ?: 0).coerceIn(-60, 60),
            maghribAdjustMin = (p[Keys.MAGHRIB_ADJUST_MIN] ?: 0).coerceIn(-60, 60),
            ishaAdjustMin = (p[Keys.ISHA_ADJUST_MIN] ?: 0).coerceIn(-60, 60),
            videoPositionsJson = p[Keys.VIDEO_POSITIONS_JSON] ?: "{}",
            lastVideoId = p[Keys.LAST_VIDEO_ID] ?: "",
            lastVideoTitle = p[Keys.LAST_VIDEO_TITLE] ?: ""
        )
    }

    suspend fun setAudioRepeatCount(count: Int) {
        context.tadabborDataStore.edit { it[Keys.AUDIO_REPEAT] = count }
    }

    suspend fun setRamadanMode(enabled: Boolean) {
        context.tadabborDataStore.edit { it[Keys.RAMADAN_MODE] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.tadabborDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setQuranFontSize(sizeSp: Float) {
        context.tadabborDataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
    }

    suspend fun saveBookmark(surahId: Int, ayahNumber: Int, surahName: String) {
        context.tadabborDataStore.edit {
            it[Keys.LAST_SURAH_ID] = surahId
            it[Keys.LAST_AYAH_NUMBER] = ayahNumber
            it[Keys.LAST_SURAH_NAME] = surahName
        }
    }

    suspend fun setRecitationStyle(style: RecitationStyle) {
        context.tadabborDataStore.edit { it[Keys.RECITATION_STYLE] = style.id }
    }

    suspend fun setReciter(reciter: Reciter) {
        context.tadabborDataStore.edit {
            it[Keys.RECITER] = reciter.id
            it[Keys.RECITATION_STYLE] = reciter.style.id
        }
    }

    suspend fun setKidsStyle(style: RecitationStyle) {
        context.tadabborDataStore.edit { it[Keys.KIDS_STYLE] = style.id }
    }

    suspend fun setKidsReciterId(reciterId: String) {
        context.tadabborDataStore.edit { it[Keys.KIDS_RECITER_ID] = reciterId }
    }

    suspend fun setSalawatInterval(minutes: Int) {
        context.tadabborDataStore.edit { it[Keys.SALAWAT_INTERVAL] = minutes }
    }

    suspend fun setSalawatSound(enabled: Boolean) {
        context.tadabborDataStore.edit { it[Keys.SALAWAT_SOUND] = enabled }
    }

    suspend fun setSalawatVibrate(enabled: Boolean) {
        context.tadabborDataStore.edit { it[Keys.SALAWAT_VIBRATE] = enabled }
    }

    suspend fun setSalawatPauseDuringMedia(enabled: Boolean) {
        context.tadabborDataStore.edit { it[Keys.SALAWAT_PAUSE_MEDIA] = enabled }
    }

    suspend fun setPrayerNotifications(enabled: Boolean) {
        context.tadabborDataStore.edit { it[Keys.PRAYER_NOTIF] = enabled }
    }

    suspend fun setPreAdhanMinutesBefore(minutes: Int) {
        context.tadabborDataStore.edit { it[Keys.PRE_ADHAN_MINUTES] = minutes.coerceIn(0, 60) }
    }

    suspend fun setSelectedAdhanMuezzinId(id: String) {
        context.tadabborDataStore.edit { it[Keys.ADHAN_MUEZZIN_ID] = id }
    }

    suspend fun setSelectedAdhanDuaId(id: String) {
        context.tadabborDataStore.edit { it[Keys.ADHAN_DUA_ID] = id }
    }

    suspend fun setSelectedSalawatVoiceId(id: String) {
        context.tadabborDataStore.edit { it[Keys.SALAWAT_VOICE_ID] = id }
    }

    suspend fun saveManualPrayerOffset(prayerId: String, minutes: Int) {
        val clamped = minutes.coerceIn(-60, 60)
        context.tadabborDataStore.edit {
            when (prayerId.lowercase()) {
                "fajr" -> it[Keys.FAJR_ADJUST_MIN] = clamped
                "dhuhr" -> it[Keys.DHUHR_ADJUST_MIN] = clamped
                "asr" -> it[Keys.ASR_ADJUST_MIN] = clamped
                "maghrib" -> it[Keys.MAGHRIB_ADJUST_MIN] = clamped
                "isha" -> it[Keys.ISHA_ADJUST_MIN] = clamped
            }
        }
    }

    suspend fun resetPrayerOffsets() {
        context.tadabborDataStore.edit {
            it[Keys.FAJR_ADJUST_MIN] = 0
            it[Keys.DHUHR_ADJUST_MIN] = 0
            it[Keys.ASR_ADJUST_MIN] = 0
            it[Keys.MAGHRIB_ADJUST_MIN] = 0
            it[Keys.ISHA_ADJUST_MIN] = 0
        }
    }

    suspend fun saveVideoPosition(videoId: String, videoTitle: String, positionMs: Long) {
        if (videoId.isBlank()) return
        val safePos = positionMs.coerceAtLeast(0L)
        context.tadabborDataStore.edit { prefs ->
            val map = parseVideoPositions(prefs[Keys.VIDEO_POSITIONS_JSON] ?: "{}").toMutableMap()
            if (safePos > 0L) {
                map[videoId] = safePos
            } else {
                map.remove(videoId)
            }
            // Keep at most 80 most-recent entries so DataStore stays tiny.
            while (map.size > 80) {
                val oldestKey = map.keys.firstOrNull() ?: break
                map.remove(oldestKey)
            }
            prefs[Keys.VIDEO_POSITIONS_JSON] = encodeVideoPositions(map)
            if (safePos > 0L) {
                prefs[Keys.LAST_VIDEO_ID] = videoId
                prefs[Keys.LAST_VIDEO_TITLE] = videoTitle
            }
        }
    }

    suspend fun setLocation(
        latitude: Double,
        longitude: Double,
        cityNameAr: String,
        countryNameAr: String,
        timeZoneId: String,
        method: CalculationMethod
    ) {
        context.tadabborDataStore.edit {
            it[Keys.LAT] = latitude
            it[Keys.LNG] = longitude
            it[Keys.CITY_NAME] = cityNameAr
            it[Keys.COUNTRY_NAME] = countryNameAr
            it[Keys.TIME_ZONE] = timeZoneId
            it[Keys.CALC_METHOD] = method.id
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.tadabborDataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setTasbeehTarget(target: Int) {
        context.tadabborDataStore.edit { it[Keys.TASBEEH_TARGET] = target }
    }

    suspend fun setTasbeehPhraseIndex(index: Int) {
        context.tadabborDataStore.edit { it[Keys.TASBEEH_PHRASE_INDEX] = index }
    }

    suspend fun setMasterVolume(volume: Float) {
        context.tadabborDataStore.edit { it[Keys.MASTER_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    companion object {
        fun parseVideoPositions(json: String): Map<String, Long> {
            return runCatching {
                val obj = org.json.JSONObject(json.ifBlank { "{}" })
                val result = LinkedHashMap<String, Long>()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = obj.optLong(key, 0L)
                    if (value > 0L) result[key] = value
                }
                result
            }.getOrDefault(emptyMap())
        }

        fun encodeVideoPositions(map: Map<String, Long>): String {
            val obj = org.json.JSONObject()
            map.forEach { (k, v) -> if (v > 0L) obj.put(k, v) }
            return obj.toString()
        }
    }
}
