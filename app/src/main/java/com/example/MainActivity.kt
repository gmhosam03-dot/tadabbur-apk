package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.TadabborViewModel
import com.example.ui.components.SubtleIslamicBackground
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AzkarScreen
import com.example.ui.screens.CalendarRamadanScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.EducationHubScreen
import com.example.audio.PlaybackSharedState
import com.example.audio.QuranPlaybackService
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KidsVoicesScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.NamesOfAllahScreen
import com.example.ui.screens.PrayerQiblaScreen
import com.example.ui.screens.ProphetsStoriesScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.RecitersHubMode
import com.example.ui.screens.RecitersHubScreen
import com.example.ui.screens.SalawatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.theme.ChampagneMuted
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoyalEmeraldBar
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.TadabborTheme

private enum class TopTab(
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    QURAN("القرآن", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_quran"),
    AZKAR("الأذكار", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_azkar"),
    PRAYER("الصلاة", Icons.Rounded.Schedule, Icons.Outlined.Schedule, "nav_prayer"),
    MORE("المزيد", Icons.Rounded.GridView, Icons.Outlined.GridView, "nav_more")
}

private enum class SubScreen {
    NONE, SURAH_READER, SHEIKHS_VOICES, KIDS_VOICES, TASBEEH, SALAWAT, NAMES, DUAS, EDUCATION, PROPHETS_STORIES, LEARNING, CALENDAR, SETTINGS, ABOUT
}

class MainActivity : ComponentActivity() {
    private val openPlayingSignal = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getBooleanExtra(QuranPlaybackService.EXTRA_OPEN_PLAYING_AYAH, false) == true) {
            openPlayingSignal.intValue += 1
        }
        setContent {
            val viewModel: TadabborViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            TadabborTheme(darkTheme = prefs.darkMode) {
                var showSplash by remember { mutableStateOf(true) }
                Box(modifier = Modifier.fillMaxSize()) {
                    TadabborRoot(
                        viewModel = viewModel,
                        openPlayingSignal = openPlayingSignal.intValue
                    )
                    if (showSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        if (intent.getBooleanExtra(QuranPlaybackService.EXTRA_OPEN_PLAYING_AYAH, false)) {
            openPlayingSignal.intValue += 1
        }
    }
}

@Composable
private fun TadabborRoot(
    viewModel: TadabborViewModel,
    openPlayingSignal: Int = 0
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(TopTab.HOME) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    var prayerInitialTab by remember { mutableIntStateOf(0) }
    var quranInitialTab by remember { mutableIntStateOf(0) }

    val openSurah: (Int, Int) -> Unit = remember(viewModel) {
        { surahId, ayahNumber ->
            subScreen = SubScreen.SURAH_READER
            viewModel.openSurah(surahId, ayahNumber, autoPlay = true)
        }
    }

    val openSurahNoAutoPlay: (Int, Int) -> Unit = remember(viewModel) {
        { surahId, ayahNumber ->
            subScreen = SubScreen.SURAH_READER
            viewModel.openSurah(surahId, ayahNumber, autoPlay = false)
        }
    }

    val openMushafPage: (Int) -> Unit = remember(viewModel) {
        { pageNumber ->
            subScreen = SubScreen.SURAH_READER
            viewModel.openMushafPage(pageNumber)
        }
    }

    val openQibla: () -> Unit = remember {
        {
            prayerInitialTab = 1
            currentTab = TopTab.PRAYER
            subScreen = SubScreen.NONE
        }
    }

    // Returning from the playback notification jumps straight to the currently playing ayah/surah
    LaunchedEffect(openPlayingSignal) {
        if (openPlayingSignal > 0) {
            val st = PlaybackSharedState.current()
            val sId = st.currentSurahId
            if (st.isKidsMode && st.isFullSurahMode) {
                subScreen = SubScreen.KIDS_VOICES
            } else if (sId != null) {
                subScreen = SubScreen.SURAH_READER
                viewModel.openSurah(sId, st.currentAyahNumber ?: 1, autoPlay = false)
            }
        }
    }

    LaunchedEffect(currentTab) {
        if (currentTab == TopTab.QURAN) {
            viewModel.ensureDivisionsLoaded()
        }
    }

    val isHomeActive = currentTab == TopTab.HOME && subScreen == SubScreen.NONE
    val lightIcons = isHomeActive || prefs.darkMode
    val view = LocalView.current
    LaunchedEffect(lightIcons, view) {
        if (!view.isInEditMode) {
            val window = (view.context as? ComponentActivity)?.window ?: return@LaunchedEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !lightIcons
            controller.isAppearanceLightNavigationBars = !lightIcons
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isHomeActive) RoyalEmeraldDeep else MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && subScreen == SubScreen.NONE) {
                    Column {
                        if (isHomeActive) {
                            HorizontalDivider(thickness = 1.dp, color = GoldHairline)
                        }
                        NavigationBar(
                            containerColor = if (isHomeActive) RoyalEmeraldBar else MaterialTheme.colorScheme.surface,
                            tonalElevation = if (isHomeActive) 0.dp else 4.dp
                        ) {
                            TopTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab == TopTab.PRAYER) prayerInitialTab = 0
                                        if (tab == TopTab.QURAN) quranInitialTab = 0
                                        currentTab = tab
                                        subScreen = SubScreen.NONE
                                    },
                                    icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.labelAr) },
                                    label = { Text(tab.labelAr, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = if (isHomeActive) GoldBright else MaterialTheme.colorScheme.primary,
                                        selectedTextColor = if (isHomeActive) GoldBright else MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = if (isHomeActive) ChampagneMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = if (isHomeActive) ChampagneMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                                        indicatorColor = GoldPrimary.copy(alpha = if (isHomeActive) 0.24f else 0.22f)
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail && subScreen == SubScreen.NONE) {
                    NavigationRail(
                        containerColor = if (isHomeActive) RoyalEmeraldBar else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (tab == TopTab.PRAYER) prayerInitialTab = 0
                                    if (tab == TopTab.QURAN) quranInitialTab = 0
                                    currentTab = tab
                                    subScreen = SubScreen.NONE
                                },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, contentDescription = tab.labelAr) },
                                label = { Text(tab.labelAr) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = if (isHomeActive) GoldBright else MaterialTheme.colorScheme.primary,
                                    selectedTextColor = if (isHomeActive) GoldBright else MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = if (isHomeActive) ChampagneMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = if (isHomeActive) ChampagneMuted else MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = GoldPrimary.copy(alpha = if (isHomeActive) 0.24f else 0.22f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (!isHomeActive) {
                        SubtleIslamicBackground(darkTheme = prefs.darkMode, modifier = Modifier.fillMaxSize())
                    }

                    when (subScreen) {
                        SubScreen.SURAH_READER -> {
                            val activeMushafPage by viewModel.activeMushafPage.collectAsStateWithLifecycle()
                            val highlightedAyahKey by viewModel.highlightedAyahKey.collectAsStateWithLifecycle()
                            val isLoadingReader by viewModel.isLoadingReader.collectAsStateWithLifecycle()
                            val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
                            val notesByGlobalId by viewModel.notesByGlobalId.collectAsStateWithLifecycle()
                            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
                            SurahReaderScreen(
                                activePage = activeMushafPage,
                                highlightedAyahKey = highlightedAyahKey,
                                isLoadingInitial = isLoadingReader,
                                prefs = prefs,
                                favoriteIds = favoriteIds,
                                notesByGlobalId = notesByGlobalId,
                                audioState = audioState,
                                onLoadPage = viewModel::loadMushafPage,
                                onPageChanged = viewModel::onMushafPageChanged,
                                onClearHighlight = viewModel::clearHighlightedAyah,
                                onBack = { subScreen = SubScreen.NONE },
                                onFontSizeChange = viewModel::setQuranFontSize,
                                onSelectRecitationStyle = viewModel::setRecitationStyle,
                                onSelectReciter = viewModel::setReciter,
                                onSelectRepeat = viewModel::setAudioRepeat,
                                onPlayAyah = viewModel::playOrToggleAyah,
                                onToggleCurrentAudio = viewModel::playOrToggleCurrentAudio,
                                onNextTrack = viewModel::nextAudioTrack,
                                onPreviousTrack = viewModel::previousAudioTrack,
                                onStopAudio = viewModel::stopAudio,
                                onClearAudioError = viewModel::clearAudioError,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onBookmarkAyah = viewModel::saveBookmark,
                                onSaveNote = viewModel::saveNote,
                                onLoadIbnKathir = viewModel::loadIbnKathir,
                                onLoadGharibMeaning = viewModel::loadGharibMeaning
                            )
                        }

                        SubScreen.SHEIKHS_VOICES -> {
                            val surahs by viewModel.surahs.collectAsStateWithLifecycle()
                            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) { viewModel.ensureDivisionsLoaded() }
                            RecitersHubScreen(
                                mode = RecitersHubMode.SHEIKHS,
                                prefs = prefs,
                                surahs = surahs,
                                audioState = audioState,
                                onSelectSheikh = viewModel::setReciter,
                                onPlaySheikhSurah = viewModel::playSheikhSurah,
                                onSelectKidsStyle = {},
                                onSelectKidsReciter = {},
                                onPlayKidsSurah = { _, _, _ -> },
                                onOpenSurahInReader = openSurahNoAutoPlay,
                                onToggleCurrentAudio = viewModel::playOrToggleCurrentAudio,
                                onNextTrack = viewModel::nextAudioTrack,
                                onPreviousTrack = viewModel::previousAudioTrack,
                                onStopAudio = viewModel::stopAudio,
                                onClearAudioError = viewModel::clearAudioError,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                        }

                        SubScreen.KIDS_VOICES -> {
                            val surahs by viewModel.surahs.collectAsStateWithLifecycle()
                            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
                            LaunchedEffect(Unit) { viewModel.ensureDivisionsLoaded() }
                            KidsVoicesScreen(
                                prefs = prefs,
                                surahs = surahs,
                                audioState = audioState,
                                onSelectKidsStyle = viewModel::setKidsStyle,
                                onSelectKidsReciter = viewModel::setKidsReciterId,
                                onPlayKidsSurah = viewModel::playKidsSurah,
                                onOpenSurahInReader = openSurahNoAutoPlay,
                                onToggleCurrentAudio = viewModel::playOrToggleCurrentAudio,
                                onNextTrack = viewModel::nextAudioTrack,
                                onPreviousTrack = viewModel::previousAudioTrack,
                                onStopAudio = viewModel::stopAudio,
                                onClearAudioError = viewModel::clearAudioError,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                        }

                        SubScreen.TASBEEH -> {
                            val tasbeehToday by viewModel.tasbeehTodayCount.collectAsStateWithLifecycle()
                            TasbeehScreen(
                                prefs = prefs,
                                todayCount = tasbeehToday,
                                onTap = viewModel::incrementTasbeeh,
                                onReset = viewModel::resetTasbeeh,
                                onSelectTarget = viewModel::setTasbeehTarget,
                                onSelectPhraseIndex = viewModel::setTasbeehPhraseIndex,
                                showBackButton = true,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                        }

                        SubScreen.SALAWAT -> {
                            val salawatToday by viewModel.salawatTodayCount.collectAsStateWithLifecycle()
                            SalawatScreen(
                                prefs = prefs,
                                todayCount = salawatToday,
                                onManualIncrement = viewModel::incrementSalawatManual,
                                onResetToday = viewModel::resetSalawatToday,
                                onSelectInterval = viewModel::setSalawatInterval,
                                onToggleSound = viewModel::setSalawatSound,
                                onToggleVibrate = viewModel::setSalawatVibrate,
                                onTogglePauseDuringMedia = viewModel::setSalawatPauseDuringMedia,
                                onSelectVoice = viewModel::setSelectedSalawatVoiceId,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                        }

                        SubScreen.NAMES -> NamesOfAllahScreen(onBack = { subScreen = SubScreen.NONE })
                        SubScreen.DUAS -> DuasScreen(onBack = { subScreen = SubScreen.NONE })
                        SubScreen.EDUCATION -> EducationHubScreen(onBack = { subScreen = SubScreen.NONE })
                        SubScreen.PROPHETS_STORIES -> ProphetsStoriesScreen(
                            onBack = { subScreen = SubScreen.NONE },
                            prefs = prefs,
                            onSaveVideoPosition = viewModel::saveVideoPosition
                        )
                        SubScreen.LEARNING -> {
                            val nawawiHadiths by viewModel.nawawiHadiths.collectAsStateWithLifecycle()
                            val riyadHadiths by viewModel.riyadHadiths.collectAsStateWithLifecycle()
                            LearningScreen(
                                nawawiHadiths = nawawiHadiths,
                                riyadHadiths = riyadHadiths,
                                onEnsureLoaded = viewModel::loadLearningData,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                        }
                        SubScreen.CALENDAR -> {
                            val hijriInfo by viewModel.hijriInfo.collectAsStateWithLifecycle()
                            val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
                            val ramadanFasted by viewModel.ramadanFastedDays.collectAsStateWithLifecycle()
                            CalendarRamadanScreen(
                                prefs = prefs,
                                hijriInfo = hijriInfo,
                                prayerSchedule = prayerSchedule,
                                fastedDays = ramadanFasted,
                                onToggleRamadanMode = viewModel::setRamadanMode,
                                onToggleFastDay = viewModel::toggleRamadanFastDay,
                                onBack = { subScreen = SubScreen.NONE }
                            )
                        }
                        SubScreen.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            onToggleDarkMode = viewModel::setDarkMode,
                            onFontSizeChange = viewModel::setQuranFontSize,
                            onMasterVolumeChange = viewModel::setMasterVolume,
                            onSelectRecitationStyle = viewModel::setRecitationStyle,
                            onSelectReciter = viewModel::setReciter,
                            onTogglePrayerNotifications = viewModel::setPrayerNotifications,
                            onSelectCalculationMethod = viewModel::setCalculationMethod,
                            onSelectSalawatInterval = viewModel::setSalawatInterval,
                            onToggleSalawatPauseDuringMedia = viewModel::setSalawatPauseDuringMedia,
                            onSelectPreAdhanMinutes = viewModel::setPreAdhanMinutesBefore,
                            onSelectAdhanMuezzin = viewModel::setSelectedAdhanMuezzinId,
                            onSelectAdhanDua = viewModel::setSelectedAdhanDuaId,
                            onSelectSalawatVoice = viewModel::setSelectedSalawatVoiceId,
                            onOpenAbout = { subScreen = SubScreen.ABOUT },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                        SubScreen.ABOUT -> AboutScreen(onBack = { subScreen = SubScreen.SETTINGS })

                        SubScreen.NONE -> when (currentTab) {
                            TopTab.HOME -> {
                                val dailyAyah by viewModel.dailyAyah.collectAsStateWithLifecycle()
                                val dailyHadith by viewModel.dailyHadith.collectAsStateWithLifecycle()
                                val hijriInfo by viewModel.hijriInfo.collectAsStateWithLifecycle()
                                val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
                                val salawatToday by viewModel.salawatTodayCount.collectAsStateWithLifecycle()
                                val tasbeehToday by viewModel.tasbeehTodayCount.collectAsStateWithLifecycle()
                                val khatmaDays by viewModel.khatmaCompletedDays.collectAsStateWithLifecycle()
                                HomeScreen(
                                    prefs = prefs,
                                    dailyAyah = dailyAyah,
                                    dailyHadith = dailyHadith,
                                    dailyDua = viewModel.dailyDua,
                                    hijriInfo = hijriInfo,
                                    prayerSchedule = prayerSchedule,
                                    nowMillisFlow = viewModel.nowMillis,
                                    salawatTodayCount = salawatToday,
                                    tasbeehTodayCount = tasbeehToday,
                                    khatmaCompletedCount = khatmaDays.size,
                                    onOpenQuran = { quranInitialTab = 0; currentTab = TopTab.QURAN },
                                    onOpenSurah = openSurah,
                                    onOpenKhatma = { quranInitialTab = 3; currentTab = TopTab.QURAN },
                                    onOpenAzkar = { currentTab = TopTab.AZKAR },
                                    onOpenDuas = { subScreen = SubScreen.DUAS },
                                    onOpenTasbeeh = { subScreen = SubScreen.TASBEEH },
                                    onOpenPrayer = { prayerInitialTab = 0; currentTab = TopTab.PRAYER },
                                    onOpenQibla = openQibla,
                                    onOpenCalendar = { subScreen = SubScreen.CALENDAR },
                                    onOpenEducation = { subScreen = SubScreen.EDUCATION },
                                    onOpenProphetsStories = { subScreen = SubScreen.PROPHETS_STORIES },
                                    onOpenLearning = { subScreen = SubScreen.LEARNING },
                                    onOpenSalawat = { subScreen = SubScreen.SALAWAT },
                                    onOpenNames = { subScreen = SubScreen.NAMES },
                                    onOpenSheikhsVoices = { subScreen = SubScreen.SHEIKHS_VOICES },
                                    onOpenKidsVoices = { subScreen = SubScreen.KIDS_VOICES },
                                    onOpenSettings = { subScreen = SubScreen.SETTINGS },
                                    onToggleDarkMode = { viewModel.setDarkMode(!prefs.darkMode) },
                                    onQuickSalawatTap = viewModel::incrementSalawatManual,
                                    onPrayerRollover = viewModel::refreshPrayerSchedule
                                )
                            }

                            TopTab.QURAN -> {
                                val surahs by viewModel.surahs.collectAsStateWithLifecycle()
                                val juzList by viewModel.juzList.collectAsStateWithLifecycle()
                                val pageList by viewModel.pageList.collectAsStateWithLifecycle()
                                val favorites by viewModel.favorites.collectAsStateWithLifecycle()
                                val notes by viewModel.notes.collectAsStateWithLifecycle()
                                val khatmaDays by viewModel.khatmaCompletedDays.collectAsStateWithLifecycle()
                                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                                val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
                                val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
                                QuranListScreen(
                                    surahs = surahs,
                                    juzList = juzList,
                                    pageList = pageList,
                                    favorites = favorites,
                                    notes = notes,
                                    khatmaCompletedDays = khatmaDays,
                                    prefs = prefs,
                                    searchQuery = searchQuery,
                                    searchResults = searchResults,
                                    isSearching = isSearching,
                                    initialTab = quranInitialTab,
                                    onSearchQueryChange = viewModel::updateSearchQuery,
                                    onOpenSurah = openSurah,
                                    onOpenMushafPage = openMushafPage,
                                    onRemoveFavorite = viewModel::removeFavorite,
                                    onDeleteNote = viewModel::deleteNote,
                                    onToggleKhatmaDay = viewModel::toggleKhatmaDay,
                                    onResetKhatma = viewModel::resetKhatma
                                )
                            }

                            TopTab.AZKAR -> {
                                val azkarCounts by viewModel.azkarCounts.collectAsStateWithLifecycle()
                                AzkarScreen(
                                    counts = azkarCounts,
                                    onIncrement = viewModel::incrementZekr,
                                    onResetOne = viewModel::resetZekr,
                                    onResetCategory = viewModel::resetAzkarCategory
                                )
                            }

                            TopTab.PRAYER -> {
                                val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
                                PrayerQiblaScreen(
                                    prefs = prefs,
                                    schedule = prayerSchedule,
                                    nowMillisFlow = viewModel.nowMillis,
                                    initialTab = prayerInitialTab,
                                    onTogglePrayerNotifications = viewModel::setPrayerNotifications,
                                    onSelectCity = viewModel::selectCityPreset,
                                    onApplyGps = viewModel::applyGpsCoordinates,
                                    onPrayerRollover = viewModel::refreshPrayerSchedule,
                                    onAdjustPrayerOffset = viewModel::setManualPrayerOffset,
                                    onResetPrayerOffsets = viewModel::resetPrayerOffsets,
                                    onSelectPreAdhanMinutes = viewModel::setPreAdhanMinutesBefore,
                                    onSelectAdhanMuezzin = viewModel::setSelectedAdhanMuezzinId,
                                    onSelectAdhanDua = viewModel::setSelectedAdhanDuaId
                                )
                            }

                            TopTab.MORE -> {
                                val hijriInfo by viewModel.hijriInfo.collectAsStateWithLifecycle()
                                val salawatToday by viewModel.salawatTodayCount.collectAsStateWithLifecycle()
                                val tasbeehToday by viewModel.tasbeehTodayCount.collectAsStateWithLifecycle()
                                MoreHubScreen(
                                    prefs = prefs,
                                    hijriInfo = hijriInfo,
                                    salawatTodayCount = salawatToday,
                                    tasbeehTodayCount = tasbeehToday,
                                    onOpenDuas = { subScreen = SubScreen.DUAS },
                                    onOpenEducation = { subScreen = SubScreen.EDUCATION },
                                    onOpenProphetsStories = { subScreen = SubScreen.PROPHETS_STORIES },
                                    onOpenLearning = { subScreen = SubScreen.LEARNING },
                                    onOpenCalendar = { subScreen = SubScreen.CALENDAR },
                                    onOpenTasbeeh = { subScreen = SubScreen.TASBEEH },
                                    onOpenQibla = openQibla,
                                    onOpenSalawat = { subScreen = SubScreen.SALAWAT },
                                    onOpenNames = { subScreen = SubScreen.NAMES },
                                    onOpenSheikhsVoices = { subScreen = SubScreen.SHEIKHS_VOICES },
                                    onOpenKidsVoices = { subScreen = SubScreen.KIDS_VOICES },
                                    onOpenSettings = { subScreen = SubScreen.SETTINGS },
                                    onOpenAbout = { subScreen = SubScreen.ABOUT }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
