package com.example.ui

import android.app.Application
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.TadabborApp
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioVolumeHelper
import com.example.data.local.AppPreferencesState
import com.example.data.local.AyahNoteEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.model.AyahItem
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.DailyAyahUi
import com.example.data.model.DuaItem
import com.example.data.model.HadithItem
import com.example.data.model.HijriDateInfo
import com.example.data.model.JuzInfo
import com.example.data.model.MushafPageData
import com.example.data.model.MushafPageInfo
import com.example.data.model.KidsReciter
import com.example.data.model.KidsRecitersData
import com.example.data.model.PrayerSchedule
import com.example.data.model.QuranSearchResult
import com.example.data.model.RecitationStyle
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.data.model.ZekrCategory
import com.example.data.staticdata.CitiesData
import com.example.data.staticdata.DuasData
import com.example.domain.HapticsHelper
import com.example.domain.PrayerTimeCalculator
import com.example.notifications.NotificationScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class TadabborViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as TadabborApp
    private val container = app.container
    private val repo get() = container.quranRepository
    private val prefsRepo get() = container.preferencesRepository
    val audioPlayer get() = container.audioPlayer

    val preferences: StateFlow<AppPreferencesState> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferencesState())

    val favorites: StateFlow<List<FavoriteAyahEntity>> = repo.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteIds: StateFlow<Set<Int>> = repo.observeFavoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val notes: StateFlow<List<AyahNoteEntity>> = repo.observeNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notesByGlobalId: StateFlow<Map<Int, String>> = notes
        .map { list -> list.associate { it.globalNumber to it.noteText } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val khatmaCompletedDays: StateFlow<Set<Int>> = repo.observeKhatmaDays()
        .map { list -> list.filter { it.completed }.map { it.dayNumber }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val azkarCounts: StateFlow<Map<String, Int>> = repo.observeTodayAzkarProgress()
        .map { list -> list.associate { it.zekrId to it.count } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val salawatTodayCount: StateFlow<Int> = repo.observeTodayCounters()
        .map { it?.salawatCount ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val tasbeehTodayCount: StateFlow<Int> = repo.observeTodayCounters()
        .map { it?.tasbeehCount ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    private val _surahs = MutableStateFlow<List<SurahMeta>>(emptyList())
    val surahs: StateFlow<List<SurahMeta>> = _surahs.asStateFlow()

    private val _juzList = MutableStateFlow<List<JuzInfo>>(emptyList())
    val juzList: StateFlow<List<JuzInfo>> = _juzList.asStateFlow()

    private val _pageList = MutableStateFlow<List<MushafPageInfo>>(emptyList())
    val pageList: StateFlow<List<MushafPageInfo>> = _pageList.asStateFlow()

    private val _dailyAyah = MutableStateFlow<DailyAyahUi?>(null)
    val dailyAyah: StateFlow<DailyAyahUi?> = _dailyAyah.asStateFlow()

    private val _dailyHadith = MutableStateFlow<HadithItem?>(null)
    val dailyHadith: StateFlow<HadithItem?> = _dailyHadith.asStateFlow()

    val dailyDua: DuaItem = DuasData.dailyDua()

    private val _nawawiHadiths = MutableStateFlow<List<HadithItem>>(emptyList())
    val nawawiHadiths: StateFlow<List<HadithItem>> = _nawawiHadiths.asStateFlow()

    private val _riyadHadiths = MutableStateFlow<List<HadithItem>>(emptyList())
    val riyadHadiths: StateFlow<List<HadithItem>> = _riyadHadiths.asStateFlow()

    private val _activeMushafPage = MutableStateFlow(1)
    val activeMushafPage: StateFlow<Int> = _activeMushafPage.asStateFlow()

    private val _highlightedAyahKey = MutableStateFlow<Pair<Int, Int>?>(null)
    val highlightedAyahKey: StateFlow<Pair<Int, Int>?> = _highlightedAyahKey.asStateFlow()

    private val _isLoadingReader = MutableStateFlow(false)
    val isLoadingReader: StateFlow<Boolean> = _isLoadingReader.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<QuranSearchResult>>(emptyList())
    val searchResults: StateFlow<List<QuranSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Cold 1-second clock ticker that ONLY runs while a LivePrayerCountdownText is visible on screen.
    val nowMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000L), System.currentTimeMillis())

    // Lightweight minute-granularity ticker so prayer/hijri trigonometry runs at most once per minute
    // (or immediately when location/method changes), without waking every second.
    private val minuteBucket = flow {
        while (true) {
            emit(System.currentTimeMillis() / 60_000L)
            delay(30_000L)
        }
    }.distinctUntilChanged()

    private val _prayerRolloverTick = MutableStateFlow(0)

    private val prayerCalcKeyFlow = preferences
        .map { Triple(it.latitude, it.longitude, it.calculationMethod to it.timeZoneId) }
        .distinctUntilChanged()

    private val prayerAdjustKeyFlow = preferences
        .map { it.prayerManualAdjustments() }
        .distinctUntilChanged()

    val hijriInfo: StateFlow<HijriDateInfo> = combine(
        preferences.map { it.timeZoneId }.distinctUntilChanged(),
        minuteBucket.map { it / 60L }.distinctUntilChanged()
    ) { tzId, _ ->
        PrayerTimeCalculator.getHijriDateInfo(System.currentTimeMillis(), TimeZone.getTimeZone(tzId))
    }.flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            PrayerTimeCalculator.getHijriDateInfo(timeZone = TimeZone.getTimeZone("Africa/Cairo"))
        )

    val ramadanFastedDays: StateFlow<Set<Int>> = hijriInfo
        .map { it.year }
        .distinctUntilChanged()
        .flatMapLatest { year -> repo.observeRamadanFasts(year) }
        .map { list -> list.filter { it.fasted }.map { it.ramadanDay }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val prayerSchedule: StateFlow<PrayerSchedule> = combine(
        prayerCalcKeyFlow,
        prayerAdjustKeyFlow,
        minuteBucket,
        _prayerRolloverTick
    ) { loc, manualAdj, _, _ ->
        val (lat, lng, methodAndTz) = loc
        val (method, tzId) = methodAndTz
        PrayerTimeCalculator.calculateSchedule(
            latitude = lat,
            longitude = lng,
            method = method,
            timeZone = TimeZone.getTimeZone(tzId),
            nowMillis = System.currentTimeMillis(),
            manualAdjustments = manualAdj
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            PrayerTimeCalculator.calculateSchedule(
                latitude = 30.0444,
                longitude = 31.2357,
                method = CalculationMethod.EGYPT,
                timeZone = TimeZone.getTimeZone("Africa/Cairo")
            )
        )

    private var searchJob: Job? = null

    init {
        // Priority 1: Load only the tiny Daily Ayah (1 surah JSON) + Surah metadata immediately
        viewModelScope.launch(Dispatchers.IO) {
            _surahs.value = repo.getAllSurahs()
            _dailyAyah.value = repo.getDailyAyah()
        }

        // Priority 2: Load Daily Hadith & Mushaf divisions asynchronously in background
        viewModelScope.launch(Dispatchers.IO) {
            delay(120L)
            _dailyHadith.value = repo.getDailyHadith()
            val (jList, pList) = repo.getDivisions()
            _juzList.value = jList
            _pageList.value = pList
        }

        // Priority 3: Deferred alarm scheduling off the critical first-frame path
        viewModelScope.launch(Dispatchers.IO) {
            delay(800L)
            rescheduleAllAlarms()
        }

        // Sync audio repeat preference
        viewModelScope.launch {
            preferences.map { it.audioRepeatCount }.distinctUntilChanged().collect { repeat ->
                audioPlayer.setRepeatTarget(repeat)
            }
        }

        // Sync master volume preference across Adhan, Dua, Salawat & Education videos
        viewModelScope.launch {
            preferences.map { it.masterVolume }.distinctUntilChanged().collect { level ->
                AudioVolumeHelper.setCachedVolume(level)
            }
        }

        // Keep active Mushaf page synced when background audio moves to a new ayah/page
        viewModelScope.launch {
            audioState
                .map { it.currentPage }
                .distinctUntilChanged()
                .collect { page ->
                    val st = audioState.value
                    if (page != null && st.isPlaying && !st.isFullSurahMode) {
                        _activeMushafPage.value = page.coerceIn(1, 604)
                    }
                }
        }
    }

    fun refreshPrayerSchedule() {
        _prayerRolloverTick.value += 1
    }

    fun ensureDivisionsLoaded() {
        if (_surahs.value.isNotEmpty() && _juzList.value.isNotEmpty() && _pageList.value.isNotEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            if (_surahs.value.isEmpty()) _surahs.value = repo.getAllSurahs()
            if (_juzList.value.isEmpty() || _pageList.value.isEmpty()) {
                val (jList, pList) = repo.getDivisions()
                _juzList.value = jList
                _pageList.value = pList
            }
        }
    }

    fun loadLearningData() {
        viewModelScope.launch(Dispatchers.IO) {
            if (_nawawiHadiths.value.isEmpty()) _nawawiHadiths.value = repo.getNawawiHadiths()
            if (_riyadHadiths.value.isEmpty()) _riyadHadiths.value = repo.getRiyadHadiths()
        }
    }

    fun openSurah(surahId: Int, targetAyahNumber: Int = 1, autoPlay: Boolean = true) {
        val safeAyah = targetAyahNumber.coerceAtLeast(1)
        _highlightedAyahKey.value = if (safeAyah > 1) surahId to safeAyah else null
        _isLoadingReader.value = false
        viewModelScope.launch {
            val page = withContext(Dispatchers.IO) {
                if (_surahs.value.isEmpty()) _surahs.value = repo.getAllSurahs()
                repo.getPageForAyah(surahId, safeAyah)
            }
            _activeMushafPage.value = page
            // Warm neighbors quietly in background after showing the page
            onMushafPageChanged(page)
        }
        if (autoPlay) {
            startSurahPlayback(surahId = surahId, startAyahNumber = safeAyah)
        }
    }

    fun openMushafPage(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        _highlightedAyahKey.value = null
        _activeMushafPage.value = safePage
        _isLoadingReader.value = false
        onMushafPageChanged(safePage)
    }

    fun onMushafPageChanged(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        _activeMushafPage.value = safePage
        // Prefetch immediate neighbors silently in background for silky swiping
        viewModelScope.launch(Dispatchers.IO) {
            if (safePage < 604) repo.getMushafPage(safePage + 1)
            if (safePage > 1) repo.getMushafPage(safePage - 1)
        }
    }

    suspend fun loadMushafPage(pageNumber: Int): MushafPageData =
        repo.getMushafPage(pageNumber)

    fun clearHighlightedAyah() {
        _highlightedAyahKey.value = null
    }

    suspend fun loadIbnKathir(surahId: Int, ayahNumber: Int): Result<String> =
        repo.getIbnKathir(surahId, ayahNumber)

    suspend fun loadGharibMeaning(surahId: Int, ayahNumber: Int): Result<String> =
        repo.getGharibMeaning(surahId, ayahNumber)

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(220L)
            _searchResults.value = repo.searchAyahs(query)
            _isSearching.value = false
        }
    }

    fun toggleFavorite(surahId: Int, surahName: String, ayah: AyahItem) {
        val isFav = favoriteIds.value.contains(ayah.globalNumber)
        viewModelScope.launch {
            repo.toggleFavorite(surahId, surahName, ayah, isFav)
            HapticsHelper.vibrateTick(app, 20L)
        }
    }

    fun removeFavorite(globalNumber: Int) {
        viewModelScope.launch { repo.removeFavorite(globalNumber) }
    }

    fun saveNote(surahId: Int, surahName: String, ayah: AyahItem, text: String) {
        viewModelScope.launch {
            repo.saveNote(surahId, surahName, ayah, text)
            HapticsHelper.vibrateTick(app, 22L)
        }
    }

    fun deleteNote(globalNumber: Int) {
        viewModelScope.launch { repo.deleteNote(globalNumber) }
    }

    fun saveBookmark(surahId: Int, ayahNumber: Int, surahName: String) {
        viewModelScope.launch {
            prefsRepo.saveBookmark(surahId, ayahNumber, surahName)
            HapticsHelper.vibrateTick(app, 25L)
        }
    }

    private fun startSurahPlayback(
        surahId: Int,
        startAyahNumber: Int,
        reciter: Reciter = preferences.value.selectedReciter
    ) {
        val safeSurahId = surahId.coerceIn(1, 114)
        val safeAyah = startAyahNumber.coerceAtLeast(1)
        viewModelScope.launch {
            val (surahName, ayahs) = withContext(Dispatchers.IO) {
                val list = if (_surahs.value.isNotEmpty()) _surahs.value else repo.getAllSurahs()
                if (_surahs.value.isEmpty()) _surahs.value = list
                val name = list.firstOrNull { it.id == safeSurahId }?.name.orEmpty()
                name to repo.getSurahAyahs(safeSurahId)
            }
            if (ayahs.isNotEmpty()) {
                val clampedAyah = safeAyah.coerceIn(1, ayahs.size)
                audioPlayer.playSurahFromAyah(
                    surahId = safeSurahId,
                    surahName = surahName,
                    ayahs = ayahs,
                    startAyahNumber = clampedAyah,
                    reciter = reciter,
                    repeatTarget = preferences.value.audioRepeatCount
                )
            }
        }
    }

    fun playOrToggleAyah(surahId: Int, ayah: AyahItem) {
        val current = audioState.value
        if (!current.isKidsMode &&
            current.currentSurahId == surahId &&
            current.currentAyahNumber == ayah.numberInSurah &&
            current.reciter == preferences.value.selectedReciter
        ) {
            audioPlayer.togglePlayPause()
            return
        }
        startSurahPlayback(
            surahId = surahId,
            startAyahNumber = ayah.numberInSurah,
            reciter = preferences.value.selectedReciter
        )
    }

    fun playOrToggleCurrentAudio() {
        val st = audioState.value
        if (st.currentSurahId != null) {
            audioPlayer.togglePlayPause()
        }
    }

    fun nextAudioTrack() = audioPlayer.nextTrack()
    fun previousAudioTrack() = audioPlayer.previousTrack()
    fun seekAudioTo(positionMs: Long) = audioPlayer.seekTo(positionMs)

    fun setAudioRepeat(repeatCount: Int) {
        viewModelScope.launch {
            prefsRepo.setAudioRepeatCount(repeatCount)
            audioPlayer.setRepeatTarget(repeatCount)
        }
    }

    fun setRecitationStyle(style: RecitationStyle) {
        viewModelScope.launch {
            prefsRepo.setRecitationStyle(style)
            val currentReciter = preferences.value.selectedReciter
            val targetReciter = if (currentReciter.style == style) {
                currentReciter
            } else {
                Reciter.byStyle(style).firstOrNull() ?: Reciter.ALAFASY
            }
            setReciter(targetReciter)
        }
    }

    fun setReciter(reciter: Reciter) {
        viewModelScope.launch {
            prefsRepo.setReciter(reciter)
            val currentAudio = audioState.value
            val targetSurahId = if (!currentAudio.isKidsMode && currentAudio.currentSurahId != null) {
                currentAudio.currentSurahId
            } else {
                preferences.value.lastSurahId.coerceIn(1, 114)
            }
            val targetAyah = if (!currentAudio.isKidsMode && currentAudio.currentSurahId != null) {
                (currentAudio.currentAyahNumber ?: 1).coerceAtLeast(1)
            } else {
                preferences.value.lastAyahNumber.coerceAtLeast(1)
            }
            startSurahPlayback(
                surahId = targetSurahId,
                startAyahNumber = targetAyah,
                reciter = reciter
            )
        }
    }

    fun playSheikhSurah(reciter: Reciter, surahId: Int, surahName: String) {
        viewModelScope.launch {
            prefsRepo.setReciter(reciter)
            prefsRepo.setRecitationStyle(reciter.style)
            val safeSurahId = surahId.coerceIn(1, 114)
            val (resolvedName, ayahs) = withContext(Dispatchers.IO) {
                val list = if (_surahs.value.isNotEmpty()) _surahs.value else repo.getAllSurahs()
                if (_surahs.value.isEmpty()) _surahs.value = list
                val name = surahName.ifBlank { list.firstOrNull { it.id == safeSurahId }?.name.orEmpty() }
                name to repo.getSurahAyahs(safeSurahId)
            }
            if (ayahs.isNotEmpty()) {
                audioPlayer.playSurahFromAyah(
                    surahId = safeSurahId,
                    surahName = resolvedName,
                    ayahs = ayahs,
                    startAyahNumber = 1,
                    reciter = reciter,
                    repeatTarget = preferences.value.audioRepeatCount
                )
            }
        }
    }

    fun setKidsStyle(style: RecitationStyle) {
        viewModelScope.launch {
            prefsRepo.setKidsStyle(style)
            val currentId = preferences.value.selectedKidsReciterId
            val current = KidsRecitersData.fromId(currentId)
            if (current.style != style) {
                val fallback = KidsRecitersData.byStyle(style).firstOrNull()
                if (fallback != null) {
                    setKidsReciterId(fallback.id)
                }
            }
        }
    }

    fun setKidsReciterId(reciterId: String) {
        val reciter = KidsRecitersData.fromId(reciterId)
        val currentAudio = audioState.value
        val candidateSurah = if (currentAudio.isKidsMode && currentAudio.currentSurahId != null &&
            reciter.supportsSurah(currentAudio.currentSurahId)
        ) {
            currentAudio.currentSurahId
        } else {
            reciter.firstSupportedSurahId()
        }
        val knownName = _surahs.value.firstOrNull { it.id == candidateSurah }?.name.orEmpty()
        playKidsSurah(reciter, candidateSurah, knownName)
    }

    fun playKidsSurah(kidsReciter: KidsReciter, surahId: Int, surahName: String) {
        val targetSurahId = if (kidsReciter.supportsSurah(surahId)) {
            surahId
        } else {
            kidsReciter.firstSupportedSurahId()
        }
        viewModelScope.launch {
            prefsRepo.setKidsReciterId(kidsReciter.id)
            prefsRepo.setKidsStyle(kidsReciter.style)
            val allList = withContext(Dispatchers.IO) {
                val list = if (_surahs.value.isNotEmpty()) _surahs.value else repo.getAllSurahs()
                if (_surahs.value.isEmpty()) _surahs.value = list
                list
            }
            audioPlayer.playKidsFullSurah(
                startSurahId = targetSurahId,
                kidsReciter = kidsReciter,
                allSurahs = allList.map { it.id to it.name }
            )
        }
    }

    fun stopAudio() = audioPlayer.stop()
    fun clearAudioError() = audioPlayer.clearError()

    // Khatma Plan
    fun toggleKhatmaDay(dayNumber: Int) {
        val next = !khatmaCompletedDays.value.contains(dayNumber)
        viewModelScope.launch {
            repo.toggleKhatmaDay(dayNumber, next)
            if (next) HapticsHelper.vibrateCompletion(app) else HapticsHelper.vibrateTick(app, 18L)
        }
    }

    fun resetKhatma() {
        viewModelScope.launch { repo.resetKhatma() }
    }

    // Ramadan Mode & Fasting Tracker
    fun setRamadanMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setRamadanMode(enabled) }
    }

    fun toggleRamadanFastDay(day: Int) {
        val year = hijriInfo.value.year
        val next = !ramadanFastedDays.value.contains(day)
        viewModelScope.launch {
            repo.toggleRamadanFast(year, day, next)
            HapticsHelper.vibrateTick(app, 22L)
        }
    }

    // Azkar
    fun incrementZekr(zekrId: String, target: Int) {
        val current = azkarCounts.value[zekrId] ?: 0
        if (current >= target) return
        val next = current + 1
        viewModelScope.launch { repo.setZekrCount(zekrId, next) }
        if (next >= target) HapticsHelper.vibrateCompletion(app) else HapticsHelper.vibrateTick(app, 25L)
    }

    fun resetZekr(zekrId: String) {
        viewModelScope.launch { repo.resetZekr(zekrId) }
    }

    fun resetAzkarCategory(category: ZekrCategory) {
        viewModelScope.launch { repo.resetAzkarCategory(category.prefix) }
    }

    // Tasbeeh
    fun incrementTasbeeh() {
        viewModelScope.launch {
            val newVal = repo.incrementTasbeeh()
            val target = preferences.value.tasbeehTarget
            if (target > 0 && newVal % target == 0) HapticsHelper.vibrateCompletion(app)
            else HapticsHelper.vibrateTick(app, 28L)
        }
    }

    fun resetTasbeeh() {
        viewModelScope.launch { repo.resetTasbeehToday() }
    }

    fun setTasbeehTarget(target: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehTarget(target) }
    }

    fun setTasbeehPhraseIndex(index: Int) {
        viewModelScope.launch { prefsRepo.setTasbeehPhraseIndex(index) }
    }

    // Salawat
    fun incrementSalawatManual() {
        viewModelScope.launch {
            repo.incrementSalawat()
            HapticsHelper.vibrateTick(app, 26L)
        }
    }

    fun resetSalawatToday() {
        viewModelScope.launch { repo.resetSalawatToday() }
    }

    fun setSalawatInterval(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setSalawatInterval(minutes)
            withContext(Dispatchers.IO) {
                NotificationScheduler.scheduleSalawat(app, minutes)
            }
        }
    }

    fun setSalawatSound(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSalawatSound(enabled) }
    }

    fun setSalawatVibrate(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSalawatVibrate(enabled) }
    }

    fun setSalawatPauseDuringMedia(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSalawatPauseDuringMedia(enabled) }
    }

    fun setSelectedSalawatVoiceId(id: String) {
        viewModelScope.launch { prefsRepo.setSelectedSalawatVoiceId(id) }
    }

    fun setSelectedAdhanMuezzinId(id: String) {
        viewModelScope.launch { prefsRepo.setSelectedAdhanMuezzinId(id) }
    }

    fun setSelectedAdhanDuaId(id: String) {
        viewModelScope.launch { prefsRepo.setSelectedAdhanDuaId(id) }
    }

    fun setPreAdhanMinutesBefore(minutes: Int) {
        val clamped = minutes.coerceIn(0, 60)
        viewModelScope.launch {
            prefsRepo.setPreAdhanMinutesBefore(clamped)
            val p = preferences.value
            withContext(Dispatchers.IO) {
                NotificationScheduler.schedulePreAdhanAlarms(
                    context = app,
                    enabled = p.prayerNotificationsEnabled,
                    minutesBefore = clamped,
                    latitude = p.latitude,
                    longitude = p.longitude,
                    method = p.calculationMethod,
                    timeZoneId = p.timeZoneId,
                    manualAdjustments = p.prayerManualAdjustments()
                )
            }
        }
    }

    private fun reschedulePrayerAndPreAdhan(
        enabled: Boolean,
        preAdhanMinutes: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZoneId: String,
        manualAdjustments: Map<String, Int>
    ) {
        NotificationScheduler.scheduleNextPrayerAlarms(
            context = app,
            enabled = enabled,
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZoneId = timeZoneId,
            manualAdjustments = manualAdjustments
        )
        NotificationScheduler.schedulePreAdhanAlarms(
            context = app,
            enabled = enabled,
            minutesBefore = preAdhanMinutes,
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZoneId = timeZoneId,
            manualAdjustments = manualAdjustments
        )
    }

    fun setManualPrayerOffset(prayerId: String, minutes: Int) {
        val clamped = minutes.coerceIn(-60, 60)
        viewModelScope.launch {
            prefsRepo.saveManualPrayerOffset(prayerId, clamped)
            val p = preferences.value
            val updatedMap = p.prayerManualAdjustments().toMutableMap().apply { put(prayerId.lowercase(), clamped) }
            withContext(Dispatchers.IO) {
                reschedulePrayerAndPreAdhan(
                    enabled = p.prayerNotificationsEnabled,
                    preAdhanMinutes = p.preAdhanMinutesBefore,
                    latitude = p.latitude,
                    longitude = p.longitude,
                    method = p.calculationMethod,
                    timeZoneId = p.timeZoneId,
                    manualAdjustments = updatedMap
                )
            }
        }
    }

    fun resetPrayerOffsets() {
        viewModelScope.launch {
            prefsRepo.resetPrayerOffsets()
            val p = preferences.value
            withContext(Dispatchers.IO) {
                reschedulePrayerAndPreAdhan(
                    enabled = p.prayerNotificationsEnabled,
                    preAdhanMinutes = p.preAdhanMinutesBefore,
                    latitude = p.latitude,
                    longitude = p.longitude,
                    method = p.calculationMethod,
                    timeZoneId = p.timeZoneId,
                    manualAdjustments = emptyMap()
                )
            }
        }
    }

    fun saveVideoPosition(videoId: String, videoTitle: String, positionMs: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            prefsRepo.saveVideoPosition(videoId, videoTitle, positionMs)
        }
    }

    // Settings & Location
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setQuranFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setQuranFontSize(sizeSp) }
    }

    fun setMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        AudioVolumeHelper.setCachedVolume(clamped)
        viewModelScope.launch { prefsRepo.setMasterVolume(clamped) }
    }

    fun setPrayerNotifications(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerNotifications(enabled)
            val p = preferences.value
            withContext(Dispatchers.IO) {
                reschedulePrayerAndPreAdhan(
                    enabled = enabled,
                    preAdhanMinutes = p.preAdhanMinutesBefore,
                    latitude = p.latitude,
                    longitude = p.longitude,
                    method = p.calculationMethod,
                    timeZoneId = p.timeZoneId,
                    manualAdjustments = p.prayerManualAdjustments()
                )
            }
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method)
            val p = preferences.value
            withContext(Dispatchers.IO) {
                reschedulePrayerAndPreAdhan(
                    enabled = p.prayerNotificationsEnabled,
                    preAdhanMinutes = p.preAdhanMinutesBefore,
                    latitude = p.latitude,
                    longitude = p.longitude,
                    method = method,
                    timeZoneId = p.timeZoneId,
                    manualAdjustments = p.prayerManualAdjustments()
                )
            }
        }
    }

    fun selectCityPreset(city: CityPreset) {
        viewModelScope.launch {
            prefsRepo.setLocation(
                latitude = city.latitude,
                longitude = city.longitude,
                cityNameAr = city.nameAr,
                countryNameAr = city.countryAr,
                timeZoneId = city.timeZoneId,
                method = city.defaultMethod
            )
            withContext(Dispatchers.IO) {
                val p = preferences.value
                reschedulePrayerAndPreAdhan(
                    enabled = p.prayerNotificationsEnabled,
                    preAdhanMinutes = p.preAdhanMinutesBefore,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    method = city.defaultMethod,
                    timeZoneId = city.timeZoneId,
                    manualAdjustments = p.prayerManualAdjustments()
                )
            }
        }
    }

    fun applyGpsCoordinates(
        latitude: Double,
        longitude: Double,
        onDetected: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val nearest = CitiesData.findNearest(latitude, longitude, maxDistanceKm = 300.0)
            if (nearest != null) {
                prefsRepo.setLocation(
                    latitude = nearest.latitude,
                    longitude = nearest.longitude,
                    cityNameAr = nearest.nameAr,
                    countryNameAr = nearest.countryAr,
                    timeZoneId = nearest.timeZoneId,
                    method = nearest.defaultMethod
                )
                withContext(Dispatchers.IO) {
                    val p = preferences.value
                    reschedulePrayerAndPreAdhan(
                        enabled = p.prayerNotificationsEnabled,
                        preAdhanMinutes = p.preAdhanMinutesBefore,
                        latitude = nearest.latitude,
                        longitude = nearest.longitude,
                        method = nearest.defaultMethod,
                        timeZoneId = nearest.timeZoneId,
                        manualAdjustments = p.prayerManualAdjustments()
                    )
                }
                onDetected("تم تحديد أقرب موقع تلقائيًا: ${nearest.nameAr}، ${nearest.countryAr}")
            } else {
                val (cityName, countryName) = withContext(Dispatchers.IO) {
                    try {
                        val geocoder = Geocoder(app, Locale.forLanguageTag("ar"))
                        @Suppress("DEPRECATION")
                        val results = geocoder.getFromLocation(latitude, longitude, 1)
                        val addr = results?.firstOrNull()
                        val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: "موقعك الحالي"
                        val country = addr?.countryName ?: ""
                        city to country
                    } catch (_: Exception) {
                        "موقعك الحالي" to ""
                    }
                }
                val tzId = TimeZone.getDefault().id
                val method = CalculationMethod.MWL
                prefsRepo.setLocation(latitude, longitude, cityName, countryName, tzId, method)
                withContext(Dispatchers.IO) {
                    val p = preferences.value
                    reschedulePrayerAndPreAdhan(
                        enabled = p.prayerNotificationsEnabled,
                        preAdhanMinutes = p.preAdhanMinutesBefore,
                        latitude = latitude,
                        longitude = longitude,
                        method = method,
                        timeZoneId = tzId,
                        manualAdjustments = p.prayerManualAdjustments()
                    )
                }
                onDetected("تم تحديث موقعك: $cityName")
            }
        }
    }

    fun rescheduleAllAlarms() {
        val p = preferences.value
        NotificationScheduler.scheduleSalawat(app, p.salawatIntervalMinutes)
        reschedulePrayerAndPreAdhan(
            enabled = p.prayerNotificationsEnabled,
            preAdhanMinutes = p.preAdhanMinutesBefore,
            latitude = p.latitude,
            longitude = p.longitude,
            method = p.calculationMethod,
            timeZoneId = p.timeZoneId,
            manualAdjustments = p.prayerManualAdjustments()
        )
    }

    override fun onCleared() {
        super.onCleared()
        // Keep QuranPlaybackService playing cleanly when the UI/ViewModel clears.
    }
}
