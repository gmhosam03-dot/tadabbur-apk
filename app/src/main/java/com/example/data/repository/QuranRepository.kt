package com.example.data.repository

import android.content.Context
import android.util.LruCache
import com.example.data.local.AyahNoteDao
import com.example.data.local.AyahNoteEntity
import com.example.data.local.AzkarProgressDao
import com.example.data.local.AzkarProgressEntity
import com.example.data.local.DailyCounterDao
import com.example.data.local.DailyCounterEntity
import com.example.data.local.FavoriteAyahDao
import com.example.data.local.FavoriteAyahEntity
import com.example.data.local.KhatmaDao
import com.example.data.local.KhatmaDayEntity
import com.example.data.local.RamadanFastDao
import com.example.data.local.RamadanFastEntity
import com.example.data.model.AyahItem
import com.example.data.model.DailyAyahUi
import com.example.data.model.HadithItem
import com.example.data.model.JuzInfo
import com.example.data.model.MushafPageData
import com.example.data.model.MushafPageInfo
import com.example.data.model.MushafPageSegment
import com.example.data.model.QuranSearchResult
import com.example.data.model.SurahMeta
import com.example.data.staticdata.DailyAyahsData
import com.example.domain.ArabicNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class QuranRepository(
    private val context: Context,
    private val favoriteAyahDao: FavoriteAyahDao,
    private val ayahNoteDao: AyahNoteDao,
    private val azkarProgressDao: AzkarProgressDao,
    private val dailyCounterDao: DailyCounterDao,
    private val khatmaDao: KhatmaDao,
    private val ramadanFastDao: RamadanFastDao
) {
    private val surahCache = LruCache<Int, List<AyahItem>>(24)
    private val mushafPageCache = LruCache<Int, MushafPageData>(18)
    private var metaCache: List<SurahMeta>? = null
    private var juzCache: List<JuzInfo>? = null
    private var pageCache: List<MushafPageInfo>? = null
    private var searchCache: List<SearchEntry>? = null
    private var nawawiCache: List<HadithItem>? = null
    private var riyadCache: List<HadithItem>? = null
    private val searchMutex = Mutex()
    private val metaMutex = Mutex()
    private val divisionsMutex = Mutex()

    private data class SearchEntry(
        val surahId: Int,
        val ayahNumber: Int,
        val globalNumber: Int,
        val text: String,
        val normalized: String
    )

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun getAllSurahs(): List<SurahMeta> = metaMutex.withLock {
        metaCache?.let { return it }
        withContext(Dispatchers.IO) {
            val raw = context.assets.open("quran_meta.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<SurahMeta>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SurahMeta(
                        id = obj.getInt("id"),
                        name = obj.getString("name"),
                        namePlain = obj.getString("name_plain"),
                        englishName = obj.getString("eng"),
                        revelationType = obj.getString("type"),
                        ayahCount = obj.getInt("count")
                    )
                )
            }
            metaCache = list
            list
        }
    }

    suspend fun getDivisions(): Pair<List<JuzInfo>, List<MushafPageInfo>> = divisionsMutex.withLock {
        val j = juzCache
        val p = pageCache
        if (j != null && p != null) return j to p
        withContext(Dispatchers.IO) {
            val raw = context.assets.open("quran_divisions.json").bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            val jArr = root.getJSONArray("juz")
            val jList = ArrayList<JuzInfo>(jArr.length())
            for (i in 0 until jArr.length()) {
                val o = jArr.getJSONObject(i)
                jList.add(
                    JuzInfo(
                        juz = o.getInt("juz"),
                        startSurah = o.getInt("startSurah"),
                        startAyah = o.getInt("startAyah"),
                        endSurah = o.getInt("endSurah"),
                        endAyah = o.getInt("endAyah"),
                        count = o.getInt("count")
                    )
                )
            }
            val pArr = root.getJSONArray("pages")
            val pList = ArrayList<MushafPageInfo>(pArr.length())
            for (i in 0 until pArr.length()) {
                val o = pArr.getJSONObject(i)
                pList.add(
                    MushafPageInfo(
                        page = o.getInt("page"),
                        startSurah = o.getInt("startSurah"),
                        startAyah = o.getInt("startAyah"),
                        count = o.getInt("count")
                    )
                )
            }
            juzCache = jList
            pageCache = pList
            jList to pList
        }
    }

    suspend fun getSurahAyahs(surahId: Int): List<AyahItem> {
        surahCache.get(surahId)?.let { return it }
        return withContext(Dispatchers.IO) {
            val raw = context.assets.open("surahs/$surahId.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<AyahItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    AyahItem(
                        numberInSurah = obj.getInt("n"),
                        globalNumber = obj.getInt("g"),
                        page = obj.getInt("p"),
                        juz = obj.getInt("j"),
                        text = obj.getString("t"),
                        tafsir = obj.getString("f")
                    )
                )
            }
            surahCache.put(surahId, list)
            list
        }
    }

    /**
     * Finds the exact Mushaf page (1..604) containing the requested (surahId, ayahNumber).
     */
    suspend fun getPageForAyah(surahId: Int, ayahNumber: Int): Int {
        val safeSurah = surahId.coerceIn(1, 114)
        val ayahs = getSurahAyahs(safeSurah)
        val target = ayahs.firstOrNull { it.numberInSurah == ayahNumber } ?: ayahs.firstOrNull()
        return (target?.page ?: 1).coerceIn(1, 604)
    }

    /**
     * Loads a single complete Mushaf page (1..604) with all surah segments appearing on it,
     * cached in memory for smooth zero-lag left/right page swiping.
     */
    suspend fun getMushafPage(pageNumber: Int): MushafPageData {
        val safePage = pageNumber.coerceIn(1, 604)
        mushafPageCache.get(safePage)?.let { return it }

        val surahsById = getAllSurahs().associateBy { it.id }
        val (_, pages) = getDivisions()
        val pageInfo = pages[safePage - 1]

        return withContext(Dispatchers.IO) {
            val segments = ArrayList<MushafPageSegment>(3)
            var currentSurahId = pageInfo.startSurah
            var startAyahInSurah = pageInfo.startAyah
            var remaining = pageInfo.count
            var pageJuz = 1

            while (remaining > 0 && currentSurahId <= 114) {
                val surahMeta = surahsById[currentSurahId] ?: break
                val surahAyahs = getSurahAyahs(currentSurahId)
                val startIdx = (startAyahInSurah - 1).coerceIn(0, surahAyahs.size)
                val available = surahAyahs.size - startIdx
                if (available <= 0) {
                    currentSurahId++
                    startAyahInSurah = 1
                    continue
                }
                val take = minOf(remaining, available)
                val slice = surahAyahs.subList(startIdx, startIdx + take).toList()
                if (segments.isEmpty() && slice.isNotEmpty()) {
                    pageJuz = slice.first().juz
                }
                val startsHere = startAyahInSurah == 1
                segments.add(
                    MushafPageSegment(
                        surah = surahMeta,
                        showHeader = startsHere,
                        showBasmala = startsHere && currentSurahId != 1 && currentSurahId != 9,
                        ayahs = slice
                    )
                )
                remaining -= take
                currentSurahId++
                startAyahInSurah = 1
            }

            val data = MushafPageData(
                pageNumber = safePage,
                juzNumber = pageJuz,
                segments = segments
            )
            mushafPageCache.put(safePage, data)
            data
        }
    }

    suspend fun getDailyAyah(): DailyAyahUi {
        val ref = DailyAyahsData.refForToday()
        val surahs = getAllSurahs()
        val surah = surahs.first { it.id == ref.surahId }
        val ayahs = getSurahAyahs(ref.surahId)
        val ayah = ayahs.first { it.numberInSurah == ref.ayahNumber }
        return DailyAyahUi(
            surahId = surah.id,
            surahName = surah.name,
            ayahNumber = ayah.numberInSurah,
            globalNumber = ayah.globalNumber,
            text = ayah.text,
            tafsir = ayah.tafsir,
            reflection = ref.reflection
        )
    }

    // Tafsir Ibn Kathir & Gharib Al-Quran (bundled for Fatiha + Juz Amma, live fetch + permanent offline cache for others)
    suspend fun getIbnKathir(surahId: Int, ayahNumber: Int): Result<String> =
        loadExtraTafsir(
            folder = "ibn_kathir",
            apiSlug = "ar-tafsir-ibn-kathir",
            surahId = surahId,
            ayahNumber = ayahNumber
        )

    suspend fun getGharibMeaning(surahId: Int, ayahNumber: Int): Result<String> =
        loadExtraTafsir(
            folder = "gharib",
            apiSlug = "asseraj-fi-bayan-gharib-alquran",
            surahId = surahId,
            ayahNumber = ayahNumber
        )

    private suspend fun loadExtraTafsir(
        folder: String,
        apiSlug: String,
        surahId: Int,
        ayahNumber: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 1. Check bundled assets
            val assetText = runCatching {
                context.assets.open("$folder/$surahId.json").bufferedReader().use { it.readText() }
            }.getOrNull()

            // 2. Check disk cache
            val cacheFile = File(context.filesDir, "$folder/$surahId.json")
            val jsonText = assetText ?: if (cacheFile.exists()) {
                cacheFile.readText()
            } else {
                // 3. Fetch live from jsDelivr CDN and cache permanently offline
                val url = URL("https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/$apiSlug/$surahId.json")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                }
                if (conn.responseCode != 200) {
                    return@withContext Result.failure(Exception("تعذّر التحميل. تأكد من الاتصال بالإنترنت."))
                }
                val fetched = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                // Normalize and save compactly
                val arr = JSONArray(fetched)
                val out = JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val cleaned = o.optString("text", "")
                        .replace(Regex("\\[\\[.*?]]"), "")
                        .trim()
                    out.put(JSONObject().apply {
                        put("a", o.optInt("ayah", i + 1))
                        put("t", cleaned)
                    })
                }
                cacheFile.parentFile?.mkdirs()
                cacheFile.writeText(out.toString())
                out.toString()
            }

            val arr = JSONArray(jsonText)
            var matched: String? = null
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                if (obj.optInt("a", i + 1) == ayahNumber) {
                    matched = obj.optString("t", "").trim()
                    break
                }
            }
            if (matched.isNullOrBlank() && arr.length() > 0) {
                matched = arr.getJSONObject(0).optString("t", "").trim()
            }
            if (matched.isNullOrBlank()) {
                Result.failure(Exception("لا يوجد نص متاح لهذه الآية حاليًا."))
            } else {
                Result.success(matched)
            }
        } catch (_: Exception) {
            Result.failure(Exception("يتطلب تحميل هذه السورة أول مرة اتصالًا بالإنترنت، ثم تُحفظ تلقائيًا للعمل دون إنترنت."))
        }
    }

    // Authentic Hadiths (Bundled 100% Offline)
    suspend fun getNawawiHadiths(): List<HadithItem> {
        nawawiCache?.let { return it }
        return withContext(Dispatchers.IO) {
            val raw = context.assets.open("nawawi40.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<HadithItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    HadithItem(
                        id = o.getInt("id"),
                        text = o.getString("text"),
                        chapter = "الأربعون النووية"
                    )
                )
            }
            nawawiCache = list
            list
        }
    }

    suspend fun getDailyHadith(): HadithItem? {
        val list = getNawawiHadiths()
        if (list.isEmpty()) return null
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return list[day % list.size]
    }

    suspend fun getRiyadHadiths(): List<HadithItem> {
        riyadCache?.let { return it }
        return withContext(Dispatchers.IO) {
            val raw = context.assets.open("riyad_salihin.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<HadithItem>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    HadithItem(
                        id = o.getInt("id"),
                        chapterId = o.getInt("chapterId"),
                        chapter = o.getString("chapter"),
                        text = o.getString("text")
                    )
                )
            }
            riyadCache = list
            list
        }
    }

    suspend fun searchAyahs(query: String, limit: Int = 60): List<QuranSearchResult> {
        val normalizedQuery = ArabicNormalizer.normalize(query)
        if (normalizedQuery.length < 2) return emptyList()

        val surahsById = getAllSurahs().associateBy { it.id }
        val index = ensureSearchIndex()

        return withContext(Dispatchers.Default) {
            val results = ArrayList<QuranSearchResult>(minOf(limit, 32))
            for (entry in index) {
                if (entry.normalized.contains(normalizedQuery)) {
                    results.add(
                        QuranSearchResult(
                            surahId = entry.surahId,
                            surahName = surahsById[entry.surahId]?.name ?: "",
                            ayahNumber = entry.ayahNumber,
                            globalNumber = entry.globalNumber,
                            text = entry.text
                        )
                    )
                    if (results.size >= limit) break
                }
            }
            results
        }
    }

    private suspend fun ensureSearchIndex(): List<SearchEntry> = searchMutex.withLock {
        searchCache?.let { return it }
        withContext(Dispatchers.IO) {
            val raw = context.assets.open("quran_search.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(raw)
            val list = ArrayList<SearchEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val row = arr.getJSONArray(i)
                list.add(
                    SearchEntry(
                        surahId = row.getInt(0),
                        ayahNumber = row.getInt(1),
                        globalNumber = row.getInt(2),
                        text = row.getString(3),
                        normalized = row.getString(4)
                    )
                )
            }
            searchCache = list
            list
        }
    }

    // Favorites
    fun observeFavorites(): Flow<List<FavoriteAyahEntity>> = favoriteAyahDao.observeAll()
    fun observeFavoriteIds(): Flow<List<Int>> = favoriteAyahDao.observeIds()

    suspend fun toggleFavorite(
        surahId: Int,
        surahName: String,
        ayah: AyahItem,
        currentlyFavorite: Boolean
    ) {
        if (currentlyFavorite) {
            favoriteAyahDao.deleteByGlobalNumber(ayah.globalNumber)
        } else {
            favoriteAyahDao.insert(
                FavoriteAyahEntity(
                    globalNumber = ayah.globalNumber,
                    surahId = surahId,
                    ayahNumber = ayah.numberInSurah,
                    surahName = surahName,
                    ayahText = ayah.text
                )
            )
        }
    }

    suspend fun removeFavorite(globalNumber: Int) {
        favoriteAyahDao.deleteByGlobalNumber(globalNumber)
    }

    // Ayah Notes
    fun observeNotes(): Flow<List<AyahNoteEntity>> = ayahNoteDao.observeAll()

    suspend fun saveNote(
        surahId: Int,
        surahName: String,
        ayah: AyahItem,
        noteText: String
    ) {
        val trimmed = noteText.trim()
        if (trimmed.isEmpty()) {
            ayahNoteDao.deleteByGlobalNumber(ayah.globalNumber)
        } else {
            ayahNoteDao.upsert(
                AyahNoteEntity(
                    globalNumber = ayah.globalNumber,
                    surahId = surahId,
                    ayahNumber = ayah.numberInSurah,
                    surahName = surahName,
                    noteText = trimmed
                )
            )
        }
    }

    suspend fun deleteNote(globalNumber: Int) {
        ayahNoteDao.deleteByGlobalNumber(globalNumber)
    }

    // Khatma Plan (30 days)
    fun observeKhatmaDays(): Flow<List<KhatmaDayEntity>> = khatmaDao.observeAll()

    suspend fun toggleKhatmaDay(dayNumber: Int, completed: Boolean) {
        khatmaDao.upsert(
            KhatmaDayEntity(
                dayNumber = dayNumber,
                completed = completed,
                completedAt = if (completed) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun resetKhatma() = khatmaDao.resetAll()

    // Ramadan Fasting Tracker
    fun observeRamadanFasts(hijriYear: Int): Flow<List<RamadanFastEntity>> =
        ramadanFastDao.observeForYear(hijriYear)

    suspend fun toggleRamadanFast(hijriYear: Int, day: Int, fasted: Boolean) {
        ramadanFastDao.upsert(RamadanFastEntity(hijriYear, day, fasted))
    }

    // Azkar progress
    fun observeTodayAzkarProgress(): Flow<List<AzkarProgressEntity>> =
        azkarProgressDao.observeForDate(todayKey())

    suspend fun setZekrCount(zekrId: String, count: Int) {
        azkarProgressDao.upsert(AzkarProgressEntity(todayKey(), zekrId, count))
    }

    suspend fun resetZekr(zekrId: String) {
        azkarProgressDao.resetOne(todayKey(), zekrId)
    }

    suspend fun resetAzkarCategory(prefix: String) {
        azkarProgressDao.resetCategory(todayKey(), "$prefix%")
    }

    private val counterMutex = Mutex()

    // Daily Salawat & Tasbeeh counters
    fun observeTodayCounters(): Flow<DailyCounterEntity?> =
        dailyCounterDao.observeForDate(todayKey())

    suspend fun incrementSalawat(): Int = withContext(Dispatchers.IO) {
        counterMutex.withLock {
            val key = todayKey()
            val current = dailyCounterDao.getForDate(key) ?: DailyCounterEntity(key)
            val updated = current.copy(salawatCount = current.salawatCount + 1)
            dailyCounterDao.upsert(updated)
            updated.salawatCount
        }
    }

    suspend fun resetSalawatToday() = withContext(Dispatchers.IO) {
        counterMutex.withLock {
            val key = todayKey()
            val current = dailyCounterDao.getForDate(key) ?: DailyCounterEntity(key)
            dailyCounterDao.upsert(current.copy(salawatCount = 0))
        }
    }

    suspend fun incrementTasbeeh(): Int = withContext(Dispatchers.IO) {
        counterMutex.withLock {
            val key = todayKey()
            val current = dailyCounterDao.getForDate(key) ?: DailyCounterEntity(key)
            val updated = current.copy(tasbeehCount = current.tasbeehCount + 1)
            dailyCounterDao.upsert(updated)
            updated.tasbeehCount
        }
    }

    suspend fun resetTasbeehToday() = withContext(Dispatchers.IO) {
        counterMutex.withLock {
            val key = todayKey()
            val current = dailyCounterDao.getForDate(key) ?: DailyCounterEntity(key)
            dailyCounterDao.upsert(current.copy(tasbeehCount = 0))
        }
    }
}
