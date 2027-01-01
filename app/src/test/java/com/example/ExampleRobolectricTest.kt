package com.example

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CalculationMethod
import com.example.data.model.DuaCategory
import com.example.data.model.KidsRecitersData
import com.example.data.model.RecitationStyle
import com.example.data.model.Reciter
import com.example.data.model.ZekrCategory
import com.example.audio.AudioVolumeHelper
import com.example.data.staticdata.AzkarData
import com.example.data.staticdata.CitiesData
import com.example.data.staticdata.DailyAyahsData
import com.example.data.staticdata.DuasData
import com.example.data.staticdata.EducationData
import com.example.data.staticdata.NamesOfAllahData
import com.example.data.staticdata.ProphetStoriesRepository
import com.example.data.staticdata.SeeraAndEventsData
import com.example.domain.ArabicNormalizer
import com.example.domain.PrayerTimeCalculator
import com.example.notifications.AdhanPlaybackService
import com.example.notifications.AdhanSequence
import com.example.notifications.AdhanStage
import com.example.notifications.NotificationScheduler
import com.example.ui.screens.ContactLinksHelper
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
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
        assertEquals(18, Reciter.entries.size)
        assertEquals(7, KidsRecitersData.all.size)
        assertEquals(7, KidsRecitersData.byStyle(null).size)
        for (style in RecitationStyle.entries) {
            assertTrue("No adult reciters for $style", Reciter.byStyle(style).isNotEmpty())
            assertTrue("No kids reciters for $style", KidsRecitersData.byStyle(style).isNotEmpty())
        }
        assertTrue(Reciter.ALAFASY.audioUrl(1, 1).endsWith("/Alafasy_128kbps/001001.mp3"))
        assertTrue(KidsRecitersData.all.all { it.supportsSurah(114) })
        // STRICT separation: ZERO adult sheikhs inside KidsRecitersData, ZERO Urdu/English/Walk/TTS
        val adultSheikhMarkers = listOf("منشاوي", "حصري", "معيقلي", "طنيجي", "أيمن", "سويد", "صابر", "عبدالبارئ", "موسى", "عزازي", "عفاسي", "دوسري")
        val sheikhIds = Reciter.entries.map { it.id }.toSet()
        KidsRecitersData.all.forEach { child ->
            assertTrue("Child ID collides with Sheikh ID: ${child.id}", child.id !in sheikhIds)
            adultSheikhMarkers.forEach { marker ->
                assertTrue("Adult sheikh '$marker' found in Kids section: ${child.displayName}", !child.displayName.contains(marker))
            }
            val base = child.fullSurahBaseUrl.orEmpty() + child.everyAyahFolder.orEmpty()
            assertTrue("Disallowed Urdu TahaAlJunaid URL in ${child.id}", !base.contains("TahaAlJunaid", ignoreCase = true))
            assertTrue("Disallowed English URL in ${child.id}", !base.contains("english", ignoreCase = true))
            assertTrue("Disallowed Walk translation in ${child.id}", !base.contains("Walk", ignoreCase = true))
            assertTrue("Empty surah set for ${child.id}", child.availableSurahIds.isNotEmpty())
            assertTrue("Kids reciter must be full-surah child recording: ${child.id}", !child.isAyahByAyah)
            val first = child.firstSupportedSurahId()
            assertTrue(child.supportsSurah(first))
            val next = child.nextSupportedSurahAfter(first)
            if (next != null) {
                assertTrue("Next surah $next not supported for ${child.id}", child.supportsSurah(next))
            }
        }
        assertEquals(
            "https://archive.org/download/muhammad_taha_aljunaid/",
            KidsRecitersData.fromId("kids.taha_junaid_pure").fullSurahBaseUrl
        )
        assertEquals(114, KidsRecitersData.fromId("kids.ahmad_misbahi").availableSurahIds.size)
        assertEquals(65, KidsRecitersData.fromId("kids.taha_junaid_pure").availableSurahIds.size)
        assertEquals(63, KidsRecitersData.fromId("kids.muhammad_barrak").availableSurahIds.size)
        assertEquals(49, KidsRecitersData.fromId("kids.yousef_kalo").availableSurahIds.size)
        assertEquals(38, KidsRecitersData.fromId("kids.melbes_bariqi").availableSurahIds.size)
        assertEquals(37, KidsRecitersData.fromId("kids.hassan_haidar").availableSurahIds.size)
        assertEquals(32, KidsRecitersData.fromId("kids.ahmad_saud").availableSurahIds.size)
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

    @Test
    fun winterAndSummerPrayerTimes_matchOfficialTimetablesWithinTwoMinutes() {
        fun assertHmNear(millis: Long, tz: TimeZone, expectedH: Int, expectedM: Int, label: String) {
            val cal = Calendar.getInstance(tz).apply { timeInMillis = millis }
            val actualMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val expectedMin = expectedH * 60 + expectedM
            val diff = kotlin.math.abs(actualMin - expectedMin)
            assertTrue(
                "$label expected ${expectedH}:${expectedM.toString().padStart(2, '0')} got ${cal.get(Calendar.HOUR_OF_DAY)}:${cal.get(Calendar.MINUTE).toString().padStart(2, '0')} (diff=${diff}m)",
                diff <= 2
            )
        }

        val cairoTz = TimeZone.getTimeZone("Africa/Cairo")
        val riyadhTz = TimeZone.getTimeZone("Asia/Riyadh")
        val dubaiTz = TimeZone.getTimeZone("Asia/Dubai")

        // Dec 28, 2026 — Cairo (EGAS, winter UTC+2)
        val cairoWinter = PrayerTimeCalculator.calculateForDate(2026, 12, 28, 30.0444, 31.2357, CalculationMethod.EGYPT, cairoTz)
        assertHmNear(cairoWinter[0].timeMillis, cairoTz, 5, 17, "Cairo Winter Fajr")
        assertHmNear(cairoWinter[1].timeMillis, cairoTz, 6, 50, "Cairo Winter Sunrise")
        assertHmNear(cairoWinter[2].timeMillis, cairoTz, 11, 57, "Cairo Winter Dhuhr")
        assertHmNear(cairoWinter[3].timeMillis, cairoTz, 14, 45, "Cairo Winter Asr")
        assertHmNear(cairoWinter[4].timeMillis, cairoTz, 17, 3, "Cairo Winter Maghrib")
        assertHmNear(cairoWinter[5].timeMillis, cairoTz, 18, 26, "Cairo Winter Isha")

        // Dec 28, 2026 — Alexandria (EGAS, winter UTC+2)
        val alexWinter = PrayerTimeCalculator.calculateForDate(2026, 12, 28, 31.2001, 29.9187, CalculationMethod.EGYPT, cairoTz)
        assertHmNear(alexWinter[0].timeMillis, cairoTz, 5, 24, "Alex Winter Fajr")
        assertHmNear(alexWinter[1].timeMillis, cairoTz, 6, 58, "Alex Winter Sunrise")
        assertHmNear(alexWinter[2].timeMillis, cairoTz, 12, 2, "Alex Winter Dhuhr")
        assertHmNear(alexWinter[3].timeMillis, cairoTz, 14, 48, "Alex Winter Asr")
        assertHmNear(alexWinter[4].timeMillis, cairoTz, 17, 6, "Alex Winter Maghrib")
        assertHmNear(alexWinter[5].timeMillis, cairoTz, 18, 30, "Alex Winter Isha")

        // Dec 28, 2026 — Makkah (Umm al-Qura, UTC+3)
        val makkahWinter = PrayerTimeCalculator.calculateForDate(2026, 12, 28, 21.4225, 39.8262, CalculationMethod.UMM_AL_QURA, riyadhTz)
        assertHmNear(makkahWinter[0].timeMillis, riyadhTz, 5, 36, "Makkah Winter Fajr")
        assertHmNear(makkahWinter[1].timeMillis, riyadhTz, 6, 57, "Makkah Winter Sunrise")
        assertHmNear(makkahWinter[2].timeMillis, riyadhTz, 12, 22, "Makkah Winter Dhuhr")
        assertHmNear(makkahWinter[3].timeMillis, riyadhTz, 15, 26, "Makkah Winter Asr")
        assertHmNear(makkahWinter[4].timeMillis, riyadhTz, 17, 48, "Makkah Winter Maghrib")
        assertHmNear(makkahWinter[5].timeMillis, riyadhTz, 19, 18, "Makkah Winter Isha")

        // Dec 28, 2026 — Dubai (UAE Awqaf 18.2/18.2, UTC+4)
        val dubaiWinter = PrayerTimeCalculator.calculateForDate(2026, 12, 28, 25.2048, 55.2708, CalculationMethod.UAE, dubaiTz)
        assertHmNear(dubaiWinter[0].timeMillis, dubaiTz, 5, 40, "Dubai Winter Fajr")
        assertHmNear(dubaiWinter[1].timeMillis, dubaiTz, 7, 0, "Dubai Winter Sunrise")
        assertHmNear(dubaiWinter[2].timeMillis, dubaiTz, 12, 23, "Dubai Winter Dhuhr")
        assertHmNear(dubaiWinter[3].timeMillis, dubaiTz, 15, 21, "Dubai Winter Asr")
        assertHmNear(dubaiWinter[4].timeMillis, dubaiTz, 17, 41, "Dubai Winter Maghrib")
        assertHmNear(dubaiWinter[5].timeMillis, dubaiTz, 19, 0, "Dubai Winter Isha")

        // June 21, 2026 — Cairo DST check (UTC+3 automatically from TimeZone)
        val cairoSummer = PrayerTimeCalculator.calculateForDate(2026, 6, 21, 30.0444, 31.2357, CalculationMethod.EGYPT, cairoTz)
        assertHmNear(cairoSummer[0].timeMillis, cairoTz, 4, 8, "Cairo Summer DST Fajr")
        assertHmNear(cairoSummer[2].timeMillis, cairoTz, 12, 57, "Cairo Summer DST Dhuhr")
        assertHmNear(cairoSummer[4].timeMillis, cairoTz, 19, 59, "Cairo Summer DST Maghrib")
    }

    @Test
    fun adhanSequenceAndScheduling_followExactThreeStageOrder() {
        // Exact required Arabic announcement strings for all 5 obligatory prayers
        assertEquals("حان الآن وقت أذان الفجر", AdhanSequence.announcementText("fajr"))
        assertEquals("حان الآن وقت أذان الظهر", AdhanSequence.announcementText("dhuhr"))
        assertEquals("حان الآن وقت أذان العصر", AdhanSequence.announcementText("asr"))
        assertEquals("حان الآن وقت أذان المغرب", AdhanSequence.announcementText("maghrib"))
        assertEquals("حان الآن وقت أذان العشاء", AdhanSequence.announcementText("isha"))

        // Exact required post-Adhan dua string
        assertEquals(
            "اللهم رب هذه الدعوة التامة والصلاة القائمة آت محمداً الوسيلة والفضيلة وابعثه مقاماً محموداً الذي وعدته",
            AdhanSequence.POST_ADHAN_DUA_AR
        )

        // Strictly real human audio stages (ZERO AI/TTS)
        assertEquals(
            listOf(AdhanStage.FULL_ADHAN, AdhanStage.POST_ADHAN_DUA),
            AdhanSequence.ORDERED_AUDIO_STAGES
        )
        assertEquals(null, AdhanSequence.rawAnnouncementResId("fajr"))
        assertEquals(null, AdhanSequence.rawAnnouncementResId("dhuhr"))
        assertEquals(AdhanStage.FULL_ADHAN, AdhanSequence.nextStage(AdhanStage.IDLE))
        assertEquals(AdhanStage.FULL_ADHAN, AdhanSequence.nextStage(AdhanStage.ANNOUNCEMENT))
        assertEquals(AdhanStage.POST_ADHAN_DUA, AdhanSequence.nextStage(AdhanStage.FULL_ADHAN))
        assertEquals(AdhanStage.COMPLETED, AdhanSequence.nextStage(AdhanStage.POST_ADHAN_DUA))
        assertEquals(AdhanStage.COMPLETED, AdhanSequence.nextStage(AdhanStage.COMPLETED))

        // Fajr uses its dedicated Fajr Adhan recording; other 4 prayers use full Adhan
        assertEquals(R.raw.adhan_fajr, AdhanSequence.rawAdhanResId("fajr"))
        assertEquals(R.raw.adhan_full, AdhanSequence.rawAdhanResId("dhuhr"))
        assertEquals(R.raw.adhan_full, AdhanSequence.rawAdhanResId("asr"))
        assertEquals(R.raw.adhan_full, AdhanSequence.rawAdhanResId("maghrib"))
        assertEquals(R.raw.adhan_full, AdhanSequence.rawAdhanResId("isha"))
        assertEquals(R.raw.adhan_dua, AdhanSequence.rawDuaResId())

        // Verify all 4 raw human audio assets (Adhan Fajr, Adhan Full, Dua, Salawat) are bundled and non-empty
        val context = ApplicationProvider.getApplicationContext<Context>()
        listOf(R.raw.adhan_fajr, R.raw.adhan_full, R.raw.adhan_dua, R.raw.salawat_voice).forEach { resId ->
            context.resources.openRawResource(resId).use { stream ->
                assertTrue("Bundled real human audio asset $resId is empty", stream.available() > 10_000)
            }
        }

        // Verify scheduling right after Isha (22:00 Cairo) still schedules ALL 5 tomorrow prayers (no Sunrise)
        val cairoTz = TimeZone.getTimeZone("Africa/Cairo")
        val lateNight = Calendar.getInstance(cairoTz).apply {
            set(2026, Calendar.DECEMBER, 28, 22, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val upcoming = NotificationScheduler.upcomingObligatoryPrayers(
            latitude = 30.0444,
            longitude = 31.2357,
            method = CalculationMethod.EGYPT,
            timeZone = cairoTz,
            nowMillis = lateNight
        )
        assertEquals(5, upcoming.size)
        assertEquals(listOf("fajr", "dhuhr", "asr", "maghrib", "isha"), upcoming.map { it.id })
        assertTrue(upcoming.all { it.timeMillis > lateNight })
        for (i in 0 until upcoming.size - 1) {
            assertTrue(upcoming[i].timeMillis < upcoming[i + 1].timeMillis)
        }
    }

    @Test
    fun audioVolumeHelper_defaultsLoudWithMaxBoost() {
        assertEquals(1.0f, AudioVolumeHelper.DEFAULT_VOLUME, 0.001f)
        assertEquals(0f, AudioVolumeHelper.computePlayerGain(0f), 0.001f)
        assertEquals(1.0f, AudioVolumeHelper.computePlayerGain(0.65f), 0.001f)
        assertEquals(1.0f, AudioVolumeHelper.computePlayerGain(1.0f), 0.001f)
        assertEquals(0, AudioVolumeHelper.computeExtraGainMb(0f))
        assertEquals(0, AudioVolumeHelper.computeExtraGainMb(0.5f))
        assertEquals(1000, AudioVolumeHelper.computeExtraGainMb(0.75f))
        assertEquals(2000, AudioVolumeHelper.computeExtraGainMb(1.0f))
        assertEquals(0f, AdhanPlaybackService.resolveAdhanStartVolume(0f), 0.001f)
        assertEquals(1.0f, AdhanPlaybackService.resolveAdhanStartVolume(0.5f), 0.001f)
        assertEquals(1.0f, AdhanPlaybackService.resolveAdhanStartVolume(1.0f), 0.001f)
    }

    @Test
    fun educationData_containsAllFiveTopicsWithOfflineStepsAndVerifiedVideos() {
        val topics = EducationData.topics
        assertEquals(5, topics.size)
        assertEquals(listOf("prayer", "wudu", "zakat", "sadaqah", "fasting"), topics.map { it.id })

        val context = ApplicationProvider.getApplicationContext<Context>()
        topics.forEach { topic ->
            assertTrue("Empty steps for ${topic.id}", topic.steps.size >= 6)
            topic.steps.forEachIndexed { index, step ->
                assertEquals(index + 1, step.number)
                assertTrue("Empty step title in ${topic.id}", step.titleAr.isNotBlank())
                assertTrue("Empty step detail in ${topic.id}", step.detailAr.isNotBlank())
            }
            assertTrue("Missing note for ${topic.id}", topic.noteAr.isNotBlank())
            val drawableName = context.resources.getResourceEntryName(topic.imageResId)
            assertTrue("Unexpected drawable for ${topic.id}: $drawableName", drawableName.startsWith("img_edu_"))
            assertTrue("Missing video lessons for ${topic.id}", topic.lessons.isNotEmpty())
            topic.lessons.forEach { lesson ->
                assertTrue("Invalid HD URL in ${lesson.id}", lesson.hdUrl.startsWith("https://archive.org/download/") && lesson.hdUrl.endsWith(".mp4"))
                assertTrue("Invalid SD URL in ${lesson.id}", lesson.sdUrl.startsWith("https://archive.org/download/") && lesson.sdUrl.endsWith(".mp4"))
            }
        }
    }

    @Test
    fun contactLinksHelper_buildsExactUrlsAndValidatesComplaint() {
        assertEquals("https://www.facebook.com/HosamAbbas25", ContactLinksHelper.FACEBOOK_URL)
        assertEquals("https://wa.me/201211265650", ContactLinksHelper.WHATSAPP_URL)
        assertEquals("اكتب الشكوى الأول", ContactLinksHelper.EMPTY_COMPLAINT_ERROR)

        // Blank inputs must be rejected
        assertEquals(null, ContactLinksHelper.formatComplaintMessage(""))
        assertEquals(null, ContactLinksHelper.formatComplaintMessage("   \n\t  "))
        assertEquals(null, ContactLinksHelper.buildComplaintWhatsAppUrl(""))
        assertEquals(null, ContactLinksHelper.buildComplaintWhatsAppUrl("   "))

        // Valid Arabic complaint must include exact header prefix and properly decode via Uri
        val url = ContactLinksHelper.buildComplaintWhatsAppUrl("  الصوت واطي في الأذان  ")
        assertTrue("Expected non-null WhatsApp complaint URL", url != null)
        assertTrue(url!!.startsWith("https://wa.me/201211265650?text="))
        val parsed = Uri.parse(url)
        assertEquals("wa.me", parsed.host)
        assertEquals("/201211265650", parsed.path)
        assertEquals(
            "شكوى من تطبيق قرية الإسلام:\nالصوت واطي في الأذان",
            parsed.getQueryParameter("text")
        )
    }

    @Test
    fun prophetsStories_containsAll25CompleteOfflineStoriesAndSearchWorks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val stories = ProphetStoriesRepository.loadAll(context)
        val expectedIds = listOf(
            "adam", "idris", "nuh", "hud", "salih",
            "ibrahim", "lut", "ismail", "ishaq", "yaqub",
            "yusuf", "ayyub", "shuayb", "musa", "harun",
            "dhulkifl", "dawud", "sulayman", "ilyas", "alyasa",
            "yunus", "zakariya", "yahya", "isa", "muhammad"
        )
        assertEquals(25, stories.size)
        assertEquals(expectedIds, stories.map { it.id })
        assertEquals((1..25).toList(), stories.map { it.order })

        stories.forEach { story ->
            assertTrue("Empty name for ${story.id}", story.name.isNotBlank())
            assertTrue("Empty shortName for ${story.id}", story.shortName.isNotBlank())
            assertTrue("Empty title for ${story.id}", story.title.isNotBlank())
            assertTrue("Empty summary for ${story.id}", story.summary.isNotBlank())
            assertTrue("Empty surahs for ${story.id}", story.surahs.isNotBlank())
            assertTrue("Too few sections for ${story.id}", story.sections.size >= 3)
            story.sections.forEach { sec ->
                assertTrue("Empty section heading in ${story.id}", sec.heading.isNotBlank())
                assertTrue("Section body too short in ${story.id}", sec.body.length >= 80)
            }
            assertTrue("Too few lessons for ${story.id}", story.lessons.size >= 3)
        }

        // Arabic-normalized search verification (exact/name matches ranked first)
        assertEquals("adam", ProphetStoriesRepository.search(stories, "ادم").firstOrNull()?.id)
        assertEquals("ibrahim", ProphetStoriesRepository.search(stories, "ابراهيم").firstOrNull()?.id)
        assertEquals("musa", ProphetStoriesRepository.search(stories, "موسي").firstOrNull()?.id)
        assertEquals("yusuf", ProphetStoriesRepository.search(stories, "يوسف").firstOrNull()?.id)
        assertEquals("dhulkifl", ProphetStoriesRepository.search(stories, "الكفل").firstOrNull()?.id)
        assertEquals("muhammad", ProphetStoriesRepository.search(stories, "محمد").firstOrNull()?.id)
        assertEquals("adam", ProphetStoriesRepository.search(stories, "ابو البشر").firstOrNull()?.id)
        assertEquals(25, ProphetStoriesRepository.search(stories, "   ").size)
    }

    @Test
    fun manualPrayerOffsets_shiftPrayerTimesAccuratelyAndClampBounds() {
        val cairoTz = TimeZone.getTimeZone("Africa/Cairo")
        val base = PrayerTimeCalculator.calculateForDate(
            year = 2026, month1Based = 12, day = 28,
            latitude = 30.0444, longitude = 31.2357,
            method = CalculationMethod.EGYPT,
            timeZone = cairoTz
        )
        val adjusted = PrayerTimeCalculator.calculateForDate(
            year = 2026, month1Based = 12, day = 28,
            latitude = 30.0444, longitude = 31.2357,
            method = CalculationMethod.EGYPT,
            timeZone = cairoTz,
            manualAdjustments = mapOf("fajr" to 5, "dhuhr" to -3, "isha" to 120)
        )
        assertEquals(5L * 60_000L, adjusted[0].timeMillis - base[0].timeMillis) // Fajr +5m
        assertEquals(0L, adjusted[1].timeMillis - base[1].timeMillis)            // Sunrise unchanged
        assertEquals(-3L * 60_000L, adjusted[2].timeMillis - base[2].timeMillis) // Dhuhr -3m
        assertEquals(60L * 60_000L, adjusted[5].timeMillis - base[5].timeMillis) // Isha clamped to +60m
    }

    @Test
    fun prophetVideosOfflineManagerAndSheikhDownloadUrls_areValid() {
        val episodes = com.example.data.staticdata.ProphetVideosData.episodes
        assertEquals(29, episodes.size)
        val ids = episodes.map { it.id }.toSet()
        assertEquals("Duplicate episode IDs detected", episodes.size, ids.size)
        episodes.forEach { ep ->
            assertTrue("Invalid high URL for ${ep.id}", ep.highUrl.startsWith("https://archive.org/download/") && ep.highUrl.endsWith(".mp4"))
            assertTrue("Invalid medium URL for ${ep.id}", ep.mediumUrl.startsWith("https://archive.org/download/") && ep.mediumUrl.endsWith(".mp4"))
            assertTrue("Empty title for ${ep.id}", ep.titleAr.isNotBlank())
            assertTrue("Non-positive size for ${ep.id}", ep.highSizeMb > 0 && ep.mediumSizeMb > 0)
        }

        // OfflineMediaManager key sanitization & target file paths stay inside app-private offline_media dir
        val context = ApplicationProvider.getApplicationContext<Context>()
        val k1 = com.example.audio.OfflineMediaManager.sanitizeKey("kids_kids.ahmad_misbahi_1")
        val k2 = com.example.audio.OfflineMediaManager.sanitizeKey("kids_kids.ahmad_misbahi_2")
        assertTrue(k1 != k2)
        assertTrue(k1.matches(Regex("[a-z0-9._-]+")))
        val target = com.example.audio.OfflineMediaManager.targetFile(context, "test/key:1", "mp4")
        assertTrue(target.path.contains("offline_media") && target.name.endsWith(".mp4"))

        // Video position JSON round-trip
        val encoded = com.example.data.local.UserPreferencesRepository.encodeVideoPositions(
            mapOf("ep_01_adam" to 125_000L, "ep_02_adam_sons" to 0L)
        )
        val decoded = com.example.data.local.UserPreferencesRepository.parseVideoPositions(encoded)
        assertEquals(125_000L, decoded["ep_01_adam"])
        assertEquals(null, decoded["ep_02_adam_sons"])

        // Sheikh full-surah download URLs audit (17 verified mp3quran.net endpoints + Ayman Suwaid intentionally null)
        val withFullSurah = Reciter.entries.filter { it.fullSurahAudioUrl(1) != null }
        assertEquals(17, withFullSurah.size)
        withFullSurah.forEach { r ->
            val u = r.fullSurahAudioUrl(1)!!
            assertTrue("Invalid mp3quran URL for ${r.id}", u.startsWith("https://") && u.endsWith("/001.mp3"))
        }
        assertEquals(null, Reciter.AYMAN_SUWAID.fullSurahAudioUrl(1))
    }

    @Test
    fun preAdhanAlarmsAndRealHumanVoiceCatalogs_areValidAndZeroAi() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // All 5 obligatory prayers have crisp Arabic pre-Adhan titles & bodies
        listOf("fajr", "dhuhr", "asr", "maghrib", "isha").forEach { prayerId ->
            val title = AdhanSequence.preAdhanTitleAr(prayerId)
            assertTrue("Missing headline phrase for $prayerId", title.startsWith("حان الآن موعد الاستعداد لصلاة "))
            assertTrue(AdhanSequence.preAdhanBodyAr(prayerId, 1).contains("دقيقة واحدة"))
            assertTrue(AdhanSequence.preAdhanBodyAr(prayerId, 2).contains("دقيقتان"))
            assertTrue(AdhanSequence.preAdhanBodyAr(prayerId, 5).contains("٥ دقائق"))
            assertTrue(AdhanSequence.preAdhanBodyAr(prayerId, 15).contains("١٥ دقيقة"))
        }

        // Exact pre-Adhan trigger timing: exactly 5 min before each obligatory prayer (excluding Sunrise)
        val cairoTz = TimeZone.getTimeZone("Africa/Cairo")
        val lateNight = Calendar.getInstance(cairoTz).apply {
            set(2026, Calendar.DECEMBER, 28, 22, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val prayers = NotificationScheduler.upcomingObligatoryPrayers(
            latitude = 30.0444, longitude = 31.2357,
            method = CalculationMethod.EGYPT, timeZone = cairoTz, nowMillis = lateNight
        )
        val preTriggers = NotificationScheduler.upcomingPreAdhanTriggers(
            latitude = 30.0444, longitude = 31.2357,
            method = CalculationMethod.EGYPT, timeZone = cairoTz, minutesBefore = 5, nowMillis = lateNight
        )
        assertEquals(5, preTriggers.size)
        for (i in 0 until 5) {
            assertEquals(prayers[i].id, preTriggers[i].first.id)
            assertEquals(5L * 60_000L, prayers[i].timeMillis - preTriggers[i].second)
        }
        assertTrue(
            NotificationScheduler.upcomingPreAdhanTriggers(
                30.0444, 31.2357, CalculationMethod.EGYPT, cairoTz, minutesBefore = 0, nowMillis = lateNight
            ).isEmpty()
        )

        // Real-human voice catalogs: unique IDs, valid HTTPS URLs, bundled defaults offline-ready
        val muezzins = com.example.audio.AudioVoicesCatalog.adhanMuezzins
        assertEquals(7, muezzins.size)
        assertEquals(muezzins.size, muezzins.map { it.id }.toSet().size)
        assertTrue(com.example.audio.AudioVoicesCatalog.isMuezzinReadyOffline(context, muezzins.first()))
        assertTrue(muezzins.first().supportsFajrPhrase)
        muezzins.filter { !it.isBundled }.forEach { m ->
            assertTrue("Invalid URL for ${m.id}", m.remoteUrl?.startsWith("https://archive.org/download/") == true)
        }
        // Fajr fallback keeps bundled Fajr Adhan for non-Fajr muezzins
        assertEquals(null, com.example.audio.AudioVoicesCatalog.resolveAdhanLocalFile(context, "nasser_qatami", "fajr", isPreview = false))

        val duas = com.example.audio.AudioVoicesCatalog.duaVoices
        assertEquals(2, duas.size)
        assertEquals(duas.size, duas.map { it.id }.toSet().size)
        assertTrue(com.example.audio.AudioVoicesCatalog.isDuaReadyOffline(context, duas.first()))

        val salawatVoices = com.example.audio.AudioVoicesCatalog.salawatVoices
        assertEquals(5, salawatVoices.size)
        assertEquals(salawatVoices.size, salawatVoices.map { it.id }.toSet().size)
        assertTrue(com.example.audio.AudioVoicesCatalog.isSalawatReadyOffline(context, salawatVoices.first()))
        salawatVoices.filter { !it.isBundled }.forEach { v ->
            assertTrue("Invalid URL for ${v.id}", v.remoteUrl?.startsWith("https://archive.org/download/") == true)
        }
        assertEquals(listOf(0, 5, 10, 20, 30, 60), com.example.audio.AudioVoicesCatalog.SALAWAT_INTERVAL_OPTIONS.map { it.first })
    }

    @Test
    fun nextPrayerNameTimeAndCountdown_staySyncedAcrossAllPrayers() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val makkah = CitiesData.saudiCities.first { it.nameAr == "مكة المكرمة" }
        val baseSchedule = PrayerTimeCalculator.calculateSchedule(
            latitude = makkah.latitude,
            longitude = makkah.longitude,
            method = makkah.defaultMethod,
            timeZone = tz,
            nowMillis = Calendar.getInstance(tz).apply {
                set(2027, Calendar.JANUARY, 1, 0, 10, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
        val prayers = baseSchedule.prayers
        val obligatoryIds = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

        // Test 1 minute before every obligatory prayer -> nextPrayer must match the exact row in schedule.prayers
        for (id in obligatoryIds) {
            val expectedRow = prayers.first { it.id == id }
            val probeNow = expectedRow.timeMillis - 60_000L
            val schedule = PrayerTimeCalculator.calculateSchedule(
                latitude = makkah.latitude,
                longitude = makkah.longitude,
                method = makkah.defaultMethod,
                timeZone = tz,
                nowMillis = probeNow
            )
            val highlighted = schedule.prayers.first { it.isNext }
            assertEquals(id, highlighted.id)
            assertEquals(highlighted.id, schedule.nextPrayer.id)
            assertEquals(highlighted.nameAr, schedule.nextPrayer.nameAr)
            assertEquals(highlighted.timeMillis, schedule.nextPrayer.timeMillis)
            assertEquals(
                PrayerTimeCalculator.formatTime12En(highlighted.timeMillis, tz),
                PrayerTimeCalculator.formatTime12En(schedule.nextPrayer.timeMillis, tz)
            )
            assertEquals("00:01:00", PrayerTimeCalculator.formatCountdownEn(schedule.nextPrayer.timeMillis - probeNow))
        }

        // Test 5 minutes after Isha -> rolls over cleanly to tomorrow's Fajr
        val afterIsha = prayers.first { it.id == "isha" }.timeMillis + 300_000L
        val overnight = PrayerTimeCalculator.calculateSchedule(
            latitude = makkah.latitude,
            longitude = makkah.longitude,
            method = makkah.defaultMethod,
            timeZone = tz,
            nowMillis = afterIsha
        )
        assertEquals("fajr", overnight.nextPrayer.id)
        assertEquals("الفجر", overnight.nextPrayer.nameAr)
        assertTrue(overnight.nextPrayer.timeMillis > afterIsha)
        assertTrue(overnight.prayers.none { it.isNext })
    }
}
