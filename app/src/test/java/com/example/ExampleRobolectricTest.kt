package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CalculationMethod
import com.example.data.model.DuaCategory
import com.example.data.model.Reciter
import com.example.data.model.ZekrCategory
import com.example.data.staticdata.AzkarData
import com.example.data.staticdata.CitiesData
import com.example.data.staticdata.DailyAyahsData
import com.example.data.staticdata.DuasData
import com.example.data.staticdata.NamesOfAllahData
import com.example.data.staticdata.SeeraAndEventsData
import com.example.domain.ArabicNormalizer
import com.example.domain.PrayerTimeCalculator
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TadabborVerificationTest {

    @Test
    fun appName_isArabicTadabbor() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("تدبر", context.getString(R.string.app_name))
    }

    @Test
    fun bundledQuranAssets_containAll114Surahs6236Ayahs30Juz604Pages() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val metaRaw = context.assets.open("quran_meta.json").bufferedReader().use { it.readText() }
        val meta = JSONArray(metaRaw)
        assertEquals(114, meta.length())

        var totalAyahs = 0
        for (i in 0 until meta.length()) {
            val s = meta.getJSONObject(i)
            val id = s.getInt("id")
            val expectedCount = s.getInt("count")
            val surahRaw = context.assets.open("surahs/$id.json").bufferedReader().use { it.readText() }
            val ayahs = JSONArray(surahRaw)
            assertEquals("Surah $id count mismatch", expectedCount, ayahs.length())
            for (j in 0 until ayahs.length()) {
                val a = ayahs.getJSONObject(j)
                assertTrue("Empty Quran text at $id:${j + 1}", a.getString("t").isNotBlank())
                assertTrue("Empty Tafsir text at $id:${j + 1}", a.getString("f").isNotBlank())
            }
            totalAyahs += ayahs.length()
        }
        assertEquals(6236, totalAyahs)

        val divRaw = context.assets.open("quran_divisions.json").bufferedReader().use { it.readText() }
        val div = JSONObject(divRaw)
        assertEquals(30, div.getJSONArray("juz").length())
        assertEquals(604, div.getJSONArray("pages").length())

        for (ref in DailyAyahsData.refs) {
            val surahRaw = context.assets.open("surahs/${ref.surahId}.json").bufferedReader().use { it.readText() }
            val ayahs = JSONArray(surahRaw)
            assertTrue(ref.ayahNumber in 1..ayahs.length())
            assertTrue(ref.reflection.isNotBlank())
        }
    }

    @Test
    fun bundledHadithsAndExtraTafsirs_areValidAndNonEmpty() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val nawawi = JSONArray(context.assets.open("nawawi40.json").bufferedReader().use { it.readText() })
        assertEquals(42, nawawi.length())
        for (i in 0 until nawawi.length()) {
            assertTrue(nawawi.getJSONObject(i).getString("text").isNotBlank())
        }

        val riyad = JSONArray(context.assets.open("riyad_salihin.json").bufferedReader().use { it.readText() })
        assertEquals(1896, riyad.length())
        assertTrue(riyad.getJSONObject(0).getString("text").isNotBlank())

        // Verify Fatiha Ibn Kathir & Gharib bundled offline
        val ik1 = JSONArray(context.assets.open("ibn_kathir/1.json").bufferedReader().use { it.readText() })
        assertTrue(ik1.length() > 0 && ik1.getJSONObject(0).getString("t").isNotBlank())
        val gh1 = JSONArray(context.assets.open("gharib/1.json").bufferedReader().use { it.readText() })
        assertTrue(gh1.length() > 0 && gh1.getJSONObject(0).getString("t").isNotBlank())
    }

    @Test
    fun prayerTimesHijriAndQibla_areAccurate() {
        val cairoTimes = PrayerTimeCalculator.calculateForDate(
            year = 2026, month1Based = 6, day = 21,
            latitude = 30.0444, longitude = 31.2357,
            method = CalculationMethod.EGYPT,
            timeZone = TimeZone.getTimeZone("Africa/Cairo")
        )
        assertEquals(6, cairoTimes.size)
        for (i in 0 until cairoTimes.size - 1) {
            assertTrue(cairoTimes[i].timeMillis < cairoTimes[i + 1].timeMillis)
        }
        val cairoQibla = PrayerTimeCalculator.calculateQiblaBearing(30.0444, 31.2357)
        assertTrue(cairoQibla in 132.0..140.0)

        val hijri = PrayerTimeCalculator.getHijriDateInfo()
        assertTrue(hijri.year > 1440 && hijri.month in 1..12 && hijri.day in 1..30)
        assertTrue(hijri.daysUntilRamadan >= 0)
    }

    @Test
    fun arabicNormalizerAndStaticDatasets_areComplete() {
        assertEquals("بسم الله الرحمن الرحيم", ArabicNormalizer.normalize("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"))
        assertEquals("١٤٤٨", ArabicNormalizer.toArabicDigits(1448))
        assertEquals(99, NamesOfAllahData.all.size)
        assertEquals(6, Reciter.entries.size)
        assertEquals(10, SeeraAndEventsData.seeraChapters.size)
        assertTrue(SeeraAndEventsData.islamicEvents.size >= 10)

        for (cat in ZekrCategory.entries) {
            assertTrue("Azkar ${cat.name} empty", AzkarData.byCategory(cat).isNotEmpty())
        }
        for (cat in DuaCategory.entries) {
            assertTrue("Duas ${cat.name} empty", DuasData.byCategory(cat).isNotEmpty())
        }
    }

    @Test
    fun governoratesCitiesCalculationMethodsAndGpsLookup_areAccurate() {
        // Egypt: all 27 governorates using Egyptian General Authority of Survey
        assertEquals(27, CitiesData.egyptGovernorates.size)
        assertTrue(CitiesData.egyptGovernorates.all { it.defaultMethod == CalculationMethod.EGYPT && it.timeZoneId == "Africa/Cairo" })

        // Saudi Arabia: major cities including Makkah, Madinah, Riyadh, Jeddah, Dammam using Umm al-Qura
        val saudiNames = CitiesData.saudiCities.map { it.nameAr }.toSet()
        listOf("مكة المكرمة", "المدينة المنورة", "الرياض", "جدة", "الدمام").forEach { city ->
            assertTrue("Missing Saudi city: $city", saudiNames.contains(city))
        }
        assertTrue(CitiesData.saudiCities.all { it.defaultMethod == CalculationMethod.UMM_AL_QURA && it.timeZoneId == "Asia/Riyadh" })

        // UAE: all 7 emirates using UAE official method
        assertEquals(7, CitiesData.uaeEmirates.size)
        assertTrue(CitiesData.uaeEmirates.all { it.defaultMethod == CalculationMethod.UAE && it.timeZoneId == "Asia/Dubai" })

        // Nearest governorate GPS detection accuracy
        val nearMansoura = CitiesData.findNearest(31.04, 31.38)
        assertEquals("الدقهلية (المنصورة)", nearMansoura?.nameAr)
        assertEquals(CalculationMethod.EGYPT, nearMansoura?.defaultMethod)

        val nearSharjah = CitiesData.findNearest(25.35, 55.42)
        assertEquals("الشارقة", nearSharjah?.nameAr)
        assertEquals(CalculationMethod.UAE, nearSharjah?.defaultMethod)

        val nearDammam = CitiesData.findNearest(26.42, 50.09)
        assertEquals("الدمام", nearDammam?.nameAr)
        assertEquals(CalculationMethod.UMM_AL_QURA, nearDammam?.defaultMethod)

        // Verify UAE prayer times calculate monotonically
        val dubaiTimes = PrayerTimeCalculator.calculateForDate(
            year = 2026, month1Based = 6, day = 21,
            latitude = 25.2048, longitude = 55.2708,
            method = CalculationMethod.UAE,
            timeZone = TimeZone.getTimeZone("Asia/Dubai")
        )
        assertEquals(6, dubaiTimes.size)
        for (i in 0 until dubaiTimes.size - 1) {
            assertTrue(dubaiTimes[i].timeMillis < dubaiTimes[i + 1].timeMillis)
        }
    }
}
