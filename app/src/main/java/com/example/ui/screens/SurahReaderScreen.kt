package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.AppPreferencesState
import com.example.data.model.AyahItem
import com.example.data.model.MushafPageData
import com.example.data.model.MushafPageSegment
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.domain.ArabicNormalizer
import com.example.domain.AyahImageSharer
import com.example.ui.components.IslamicEightPointStar
import com.example.ui.components.OrnamentalDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import android.util.LruCache
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private const val TOTAL_MUSHAF_PAGES = 604
private const val AYAH_ANNOTATION_TAG = "AYAH_REF"
private val mushafFittedFontCache = LruCache<String, Float>(160)

private data class SelectedAyahRef(
    val surah: SurahMeta,
    val ayah: AyahItem
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    activePage: Int,
    highlightedAyahKey: Pair<Int, Int>?,
    isLoadingInitial: Boolean,
    prefs: AppPreferencesState,
    favoriteIds: Set<Int>,
    notesByGlobalId: Map<Int, String>,
    audioState: AudioPlaybackState,
    onLoadPage: suspend (Int) -> MushafPageData,
    onPageChanged: (Int) -> Unit,
    onClearHighlight: () -> Unit,
    onBack: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectRecitationStyle: (com.example.data.model.RecitationStyle) -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onSelectRepeat: (Int) -> Unit,
    onPlayAyah: (Int, AyahItem) -> Unit,
    onToggleCurrentAudio: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onStopAudio: () -> Unit,
    onClearAudioError: () -> Unit,
    onToggleFavorite: (Int, String, AyahItem) -> Unit,
    onBookmarkAyah: (Int, Int, String) -> Unit,
    onSaveNote: (Int, String, AyahItem, String) -> Unit,
    onLoadIbnKathir: suspend (Int, Int) -> Result<String>,
    onLoadGharibMeaning: suspend (Int, Int) -> Result<String>,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val safeInitialPage = (activePage - 1).coerceIn(0, TOTAL_MUSHAF_PAGES - 1)
    val pagerState = rememberPagerState(
        initialPage = safeInitialPage,
        pageCount = { TOTAL_MUSHAF_PAGES }
    )

    var selectedAyah by remember { mutableStateOf<SelectedAyahRef?>(null) }
    var noteAyah by remember { mutableStateOf<SelectedAyahRef?>(null) }
    var showAudioSettings by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var memorizationMode by remember { mutableStateOf(false) }
    val revealedGlobals = remember { mutableStateMapOf<Int, Boolean>() }

    // Keep track of current page metadata for the slim top toolbar
    var currentPageMeta by remember { mutableStateOf<MushafPageData?>(null) }

    // Sync pager when activePage changes externally (e.g. opening a surah or audio auto-advance)
    LaunchedEffect(activePage) {
        val targetIdx = (activePage - 1).coerceIn(0, TOTAL_MUSHAF_PAGES - 1)
        if (pagerState.currentPage != targetIdx) {
            pagerState.scrollToPage(targetIdx)
        }
    }

    // Notify ViewModel when user swipes pages so neighbor pages prefetch silently
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settledIdx ->
                onPageChanged(settledIdx + 1)
            }
    }

    val currentPageNumber = pagerState.currentPage + 1
    LaunchedEffect(currentPageNumber) {
        currentPageMeta = onLoadPage(currentPageNumber)
    }

    val mushafBg = if (prefs.darkMode) EmeraldDarkBg else Color(0xFFFAF5E8)
    val mushafInk = if (prefs.darkMode) Color(0xFFF5EFE0) else Color(0xFF13261F)
    val mushafFrameBorder = if (prefs.darkMode) GoldPrimary.copy(alpha = 0.6f) else GoldPrimary.copy(alpha = 0.72f)
    val headerSurahTitle = currentPageMeta?.segments?.firstOrNull()?.surah?.name ?: "القرآن الكريم"
    val headerJuz = currentPageMeta?.juzNumber ?: 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(mushafBg)
    ) {
        // Slim Top Reader Toolbar — leaves maximum vertical space so all 604 pages fit cleanly
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(
                        modifier = Modifier
                            .clickable { showJumpDialog = true }
                            .padding(end = 4.dp)
                    ) {
                        Text(
                            text = headerSurahTitle,
                            fontFamily = AmiriFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ص ${ArabicNormalizer.toArabicDigits(currentPageNumber)} / ٦٠٤ • ج ${ArabicNormalizer.toArabicDigits(headerJuz)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            memorizationMode = !memorizationMode
                            revealedGlobals.clear()
                        },
                        modifier = Modifier.testTag("reader_memorize_toggle")
                    ) {
                        Icon(
                            imageVector = if (memorizationMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "وضع الحفظ والاختبار",
                            tint = if (memorizationMode) GoldPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { showAudioSettings = true },
                        modifier = Modifier.testTag("reader_audio_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "القارئ والتكرار وحجم الخط",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Complete 604-Page HorizontalPager (RTL native: swipe left to turn forward to next page!)
        // Placed inside Modifier.weight(1f) so the bottom audio bar NEVER covers the last ayah.
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoadingInitial) {
                CircularProgressIndicator(color = GoldPrimary)
            } else {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 0,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("mushaf_pager")
                ) { pageIndex ->
                    val pageNum = pageIndex + 1
                    val pageData by produceState<MushafPageData?>(initialValue = null, key1 = pageNum) {
                        value = onLoadPage(pageNum)
                    }

                    val data = pageData
                    if (data == null) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                        }
                    } else {
                        MushafPageView(
                            pageData = data,
                            mushafBg = mushafBg,
                            mushafInk = mushafInk,
                            borderColor = mushafFrameBorder,
                            darkMode = prefs.darkMode,
                            preferredFontSizeSp = prefs.quranFontSizeSp,
                            selectedAyahGlobal = selectedAyah?.ayah?.globalNumber,
                            playingAyahGlobal = if (audioState.isPlaying || audioState.isLoading) audioState.currentGlobalNumber else null,
                            highlightedAyahKey = highlightedAyahKey,
                            bookmarkedSurahId = prefs.lastSurahId,
                            bookmarkedAyahNumber = prefs.lastAyahNumber,
                            memorizationMode = memorizationMode,
                            revealedGlobals = revealedGlobals,
                            onTapAyah = { surahMeta, ayahItem ->
                                if (memorizationMode && revealedGlobals[ayahItem.globalNumber] != true) {
                                    revealedGlobals[ayahItem.globalNumber] = true
                                } else {
                                    if (highlightedAyahKey != null) onClearHighlight()
                                    selectedAyah = SelectedAyahRef(surahMeta, ayahItem)
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Bottom Audio Player Bar — strictly below the pager weight(1f) so it NEVER covers any ayah!
        AnimatedVisibility(visible = audioState.currentSurahId != null || audioState.errorMessage != null) {
            Surface(
                color = EmeraldDeep,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("reader_audio_bar")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (audioState.errorMessage != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                audioState.errorMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD8A8),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onClearAudioError) {
                                Icon(Icons.Rounded.Stop, contentDescription = "إغلاق التنبيه", tint = Color.White)
                            }
                        }
                    }
                    if (audioState.currentSurahId != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val titleSurah = audioState.currentSurahName.ifEmpty { headerSurahTitle }
                                val titleLine = if (audioState.currentAyahNumber != null) {
                                    "$titleSurah • آية ${ArabicNormalizer.toArabicDigits(audioState.currentAyahNumber)}"
                                } else {
                                    titleSurah
                                }
                                Text(
                                    titleLine,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val repeatTxt = when (audioState.repeatTarget) {
                                    0 -> " • تكرار مستمر"
                                    1 -> ""
                                    else -> " • تكرار ${ArabicNormalizer.toArabicDigits(audioState.repeatCompleted + 1)}/${ArabicNormalizer.toArabicDigits(audioState.repeatTarget)}"
                                }
                                val cacheTxt = if (audioState.isPlayingFromCache) " • محفوظة" else ""
                                Text(
                                    "${audioState.currentReciterName} (${audioState.currentStyleLabel})$repeatTxt$cacheTxt",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onPreviousTrack) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "الآية السابقة", tint = Color.White)
                                }
                                if (audioState.isLoading) {
                                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = GoldBright)
                                    }
                                } else {
                                    IconButton(onClick = onToggleCurrentAudio) {
                                        Icon(
                                            if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "تشغيل / إيقاف",
                                            tint = GoldBright
                                        )
                                    }
                                }
                                IconButton(onClick = onNextTrack) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "الآية التالية", tint = Color.White)
                                }
                                IconButton(onClick = onStopAudio) {
                                    Icon(Icons.Rounded.Stop, contentDescription = "إيقاف", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Ayah Tap Sheet: Play / Save (Bookmark & Favorite) / Share / Note + Full Tafsir (Al-Muyassar / Ibn Kathir / Gharib)
    val tRef = selectedAyah
    if (tRef != null) {
        val tSurah = tRef.surah
        val tAyah = tRef.ayah
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var tTab by remember(tAyah.globalNumber) { mutableIntStateOf(0) }
        var ibnKathirText by remember(tAyah.globalNumber) { mutableStateOf<String?>(null) }
        var gharibText by remember(tAyah.globalNumber) { mutableStateOf<String?>(null) }
        var extraLoading by remember(tAyah.globalNumber) { mutableStateOf(false) }
        var extraError by remember(tAyah.globalNumber) { mutableStateOf<String?>(null) }

        val isPlayingThis = audioState.currentGlobalNumber == tAyah.globalNumber && (audioState.isPlaying || audioState.isLoading)
        val isFav = favoriteIds.contains(tAyah.globalNumber)
        val isBookmarked = prefs.lastSurahId == tSurah.id && prefs.lastAyahNumber == tAyah.numberInSurah
        val savedNote = notesByGlobalId[tAyah.globalNumber]

        LaunchedEffect(tTab, tAyah.globalNumber) {
            extraError = null
            if (tTab == 1 && ibnKathirText == null) {
                extraLoading = true
                onLoadIbnKathir(tSurah.id, tAyah.numberInSurah)
                    .onSuccess { ibnKathirText = it }
                    .onFailure { extraError = it.message }
                extraLoading = false
            } else if (tTab == 2 && gharibText == null) {
                extraLoading = true
                onLoadGharibMeaning(tSurah.id, tAyah.numberInSurah)
                    .onSuccess { gharibText = it }
                    .onFailure { extraError = it.message }
                extraLoading = false
            }
        }

        ModalBottomSheet(
            onDismissRequest = { selectedAyah = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldPrimary)
                        Text(
                            "${tSurah.name} • آية ${ArabicNormalizer.toArabicDigits(tAyah.numberInSurah)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "ص ${ArabicNormalizer.toArabicDigits(tAyah.page)} • ج ${ArabicNormalizer.toArabicDigits(tAyah.juz)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldPrimary
                    )
                }

                // Exact Ayah Text
                Text(
                    text = "﴿ ${tAyah.text} ﴾",
                    fontFamily = AmiriFontFamily,
                    fontSize = 23.sp,
                    lineHeight = 40.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Contextual Action Buttons (Play, Bookmark/Save, Favorite, Share, Note) — ONLY shown on tap!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SheetActionButton(
                        icon = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        label = if (isPlayingThis) "إيقاف" else "تشغيل",
                        active = isPlayingThis,
                        testTag = "sheet_play_ayah",
                        onClick = { onPlayAyah(tSurah.id, tAyah) }
                    )
                    SheetActionButton(
                        icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        label = if (isBookmarked) "محفوظة" else "علامة",
                        active = isBookmarked,
                        testTag = "sheet_bookmark_ayah",
                        onClick = { onBookmarkAyah(tSurah.id, tAyah.numberInSurah, tSurah.name) }
                    )
                    SheetActionButton(
                        icon = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        label = "مفضلة",
                        active = isFav,
                        activeTint = Color(0xFFC62828),
                        testTag = "sheet_favorite_ayah",
                        onClick = { onToggleFavorite(tSurah.id, tSurah.name, tAyah) }
                    )
                    SheetActionButton(
                        icon = Icons.Rounded.Share,
                        label = "مشاركة",
                        testTag = "sheet_share_ayah",
                        onClick = {
                            AyahImageSharer.shareAyahAsImage(context, tSurah.name, tAyah.numberInSurah, tAyah.text)
                        }
                    )
                    SheetActionButton(
                        icon = Icons.Rounded.NoteAlt,
                        label = "ملاحظة",
                        active = !savedNote.isNullOrBlank(),
                        testTag = "sheet_note_ayah",
                        onClick = {
                            noteAyah = tRef
                            selectedAyah = null
                        }
                    )
                }

                if (!savedNote.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ملاحظتك: $savedNote",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                // Tafsir Tabs
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    listOf(0 to "الميسر", 1 to "ابن كثير", 2 to "معاني الكلمات").forEach { (idx, label) ->
                        FilterChip(
                            selected = tTab == idx,
                            onClick = { tTab = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OrnamentalDivider()

                when {
                    tTab == 0 -> Text(tAyah.tafsir, style = MaterialTheme.typography.bodyLarge, lineHeight = 29.sp)
                    extraLoading -> Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldPrimary)
                    }
                    extraError != null -> Text(extraError!!, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    tTab == 1 -> Text(ibnKathirText.orEmpty(), style = MaterialTheme.typography.bodyLarge, lineHeight = 29.sp)
                    tTab == 2 -> Text(gharibText.orEmpty(), style = MaterialTheme.typography.bodyLarge, lineHeight = 29.sp)
                }

                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    // Reciter, Repeat & Font Size Sheet (keeps top toolbar slim for maximum Mushaf page height)
    if (showAudioSettings) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAudioSettings = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("إعدادات القراءة والتلاوة", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

                Text("نوع التلاوة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    com.example.data.model.RecitationStyle.entries.forEach { style ->
                        FilterChip(
                            selected = prefs.selectedRecitationStyle == style,
                            onClick = { onSelectRecitationStyle(style) },
                            label = { Text(style.shortLabelAr, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = EmeraldDeep
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reader_style_${style.id}")
                        )
                    }
                }

                val filteredReciters = remember(prefs.selectedRecitationStyle) {
                    Reciter.byStyle(prefs.selectedRecitationStyle)
                }
                Text("القارئ (${prefs.selectedRecitationStyle.labelAr})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filteredReciters.forEach { reciter ->
                        FilterChip(
                            selected = prefs.selectedReciter == reciter,
                            onClick = { onSelectReciter(reciter) },
                            label = { Text(reciter.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Repeat, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                    Text("تكرار الآية للحفظ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1 to "١×", 3 to "٣×", 5 to "٥×", 0 to "∞").forEach { (cnt, lbl) ->
                        FilterChip(
                            selected = prefs.audioRepeatCount == cnt,
                            onClick = { onSelectRepeat(cnt) },
                            label = { Text(lbl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = EmeraldDeep
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reader_repeat_$cnt")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الحد الأقصى لحجم الخط", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(ArabicNormalizer.toArabicDigits(prefs.quranFontSizeSp.toInt()), color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = prefs.quranFontSizeSp,
                    onValueChange = onFontSizeChange,
                    valueRange = 18f..32f,
                    steps = 6,
                    colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = MaterialTheme.colorScheme.primary)
                )
                Text(
                    "يتم ضبط الخط تلقائيًا لكل صفحة حتى تظهر الصفحة كاملة دون تمرير.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Jump to Page Dialog (1..604)
    if (showJumpDialog) {
        var pageInput by remember { mutableStateOf(currentPageNumber.toString()) }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("الانتقال إلى صفحة") },
            text = {
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { pageInput = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("رقم الصفحة (١ - ٦٠٤)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val target = pageInput.toIntOrNull()?.coerceIn(1, TOTAL_MUSHAF_PAGES)
                    if (target != null) {
                        scope.launch { pagerState.scrollToPage(target - 1) }
                    }
                    showJumpDialog = false
                }) { Text("انتقال") }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) { Text("إلغاء") }
            }
        )
    }

    // Personal Note Dialog
    val nRef = noteAyah
    if (nRef != null) {
        var noteText by remember(nRef.ayah.globalNumber) {
            mutableStateOf(notesByGlobalId[nRef.ayah.globalNumber] ?: "")
        }
        AlertDialog(
            onDismissRequest = { noteAyah = null },
            title = { Text("ملاحظة على آية ${ArabicNormalizer.toArabicDigits(nRef.ayah.numberInSurah)}") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text("اكتب تدبرك أو خاطرتك حول هذه الآية…") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(nRef.surah.id, nRef.surah.name, nRef.ayah, noteText)
                    noteAyah = null
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { noteAyah = null }) { Text("إلغاء") }
            }
        )
    }
}

/**
 * Renders ONE complete Mushaf page (1..604) as continuous connected justified Arabic text
 * with inline ayah number markers ﴿١﴾, zero cards, zero scrolling, and automatic font fitting.
 */
@Composable
private fun MushafPageView(
    pageData: MushafPageData,
    mushafBg: Color,
    mushafInk: Color,
    borderColor: Color,
    darkMode: Boolean,
    preferredFontSizeSp: Float,
    selectedAyahGlobal: Int?,
    playingAyahGlobal: Int?,
    highlightedAyahKey: Pair<Int, Int>?,
    bookmarkedSurahId: Int,
    bookmarkedAyahNumber: Int,
    memorizationMode: Boolean,
    revealedGlobals: Map<Int, Boolean>,
    onTapAyah: (SurahMeta, AyahItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isOpeningSpread = pageData.pageNumber == 1 || pageData.pageNumber == 2
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()

    // Lookup map from "surahId:ayahNumber" -> (SurahMeta, AyahItem)
    val ayahLookup = remember(pageData) {
        buildMap {
            for (seg in pageData.segments) {
                for (a in seg.ayahs) {
                    put("${seg.surah.id}:${a.numberInSurah}", seg.surah to a)
                }
            }
        }
    }

    val markerColor = if (darkMode) GoldBright else Color(0xFFA07B10)
    val highlightFill = GoldPrimary.copy(alpha = if (darkMode) 0.28f else 0.22f)
    val playFill = GoldBright.copy(alpha = if (darkMode) 0.34f else 0.30f)
    val bookmarkFill = MaterialTheme.colorScheme.primary.copy(alpha = if (darkMode) 0.25f else 0.10f)
    val hiddenColor = mushafInk.copy(alpha = 0.28f)

    // Build continuous AnnotatedString per surah segment
    val revealSnapshot = if (memorizationMode) revealedGlobals.entries.count { it.value } else 0
    val segmentTexts = remember(
        pageData,
        mushafInk,
        markerColor,
        selectedAyahGlobal,
        playingAyahGlobal,
        highlightedAyahKey,
        bookmarkedSurahId,
        bookmarkedAyahNumber,
        memorizationMode,
        revealSnapshot
    ) {
        pageData.segments.map { seg ->
            seg to buildSegmentAnnotatedString(
                segment = seg,
                markerColor = markerColor,
                selectedGlobal = selectedAyahGlobal,
                playingGlobal = playingAyahGlobal,
                highlightedKey = highlightedAyahKey,
                bookmarkedSurahId = bookmarkedSurahId,
                bookmarkedAyahNumber = bookmarkedAyahNumber,
                memorizationMode = memorizationMode,
                revealedGlobals = revealedGlobals,
                highlightFill = highlightFill,
                playFill = playFill,
                bookmarkFill = bookmarkFill,
                hiddenColor = hiddenColor
            )
        }
    }

    // Authentic double-bordered Mushaf page frame
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(mushafBg)
            .border(1.4.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(4.dp)
            .border(0.8.dp, borderColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Subtle inner Mushaf top header line (Juz / Surah name)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "الجزء ${ArabicNormalizer.toArabicDigits(pageData.juzNumber)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = markerColor,
                    fontSize = 11.sp
                )
                Text(
                    text = pageData.segments.firstOrNull()?.surah?.name ?: "",
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = markerColor
                )
            }
            HorizontalDivider(thickness = 0.6.dp, color = borderColor.copy(alpha = 0.45f))

            // Auto-fitted non-scrolling Mushaf text body
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                contentAlignment = if (isOpeningSpread) Alignment.Center else Alignment.TopCenter
            ) {
                val maxWidthPx = constraints.maxWidth.coerceAtLeast(1)
                val maxHeightPx = constraints.maxHeight.coerceAtLeast(1)

                val headerCount = pageData.segments.count { it.showHeader }
                val basmalaCount = pageData.segments.count { it.showBasmala }
                val headerBannerDp = 34.dp
                val basmalaRowDp = 24.dp
                val segmentGapDp = 4.dp

                val fixedOverheadPx = with(density) {
                    (headerCount * (headerBannerDp + segmentGapDp).toPx()) +
                        (basmalaCount * (basmalaRowDp + segmentGapDp).toPx()) +
                        ((pageData.segments.size - 1).coerceAtLeast(0) * 6.dp.toPx()) +
                        6.dp.toPx() // small safety cushion so descenders/harakat never clip
                }
                val textBudgetPx = (maxHeightPx - fixedOverheadPx).coerceAtLeast(1f)

                val lineMultiplier = if (isOpeningSpread) 1.92f else 1.58f
                val maxAllowedSp = if (isOpeningSpread) 27f else preferredFontSizeSp.coerceIn(18f, 28f)
                val minAllowedSp = 10.5f

                // Build plain strings strictly for font-fit sizing so tap/play/bookmark highlights NEVER trigger re-measurement
                val plainSegmentStrings = remember(pageData) {
                    pageData.segments.map { seg ->
                        buildString {
                            seg.ayahs.forEachIndexed { idx, ayah ->
                                append(ayah.text)
                                append("\u00A0﴿")
                                append(ArabicNormalizer.toArabicDigits(ayah.numberInSurah))
                                append("﴾")
                                if (idx < seg.ayahs.lastIndex) append(' ')
                            }
                        }
                    }
                }

                // Cache fitted font size per page + exact viewport size so revisiting/tapping/highlighting is O(1) instant!
                val fitCacheKey = "${pageData.pageNumber}:$maxWidthPx:$maxHeightPx:$maxAllowedSp:$isOpeningSpread"
                val fittedFontSp = remember(fitCacheKey) {
                    mushafFittedFontCache.get(fitCacheKey)?.let { return@remember it }

                    fun fitsAt(sizeSp: Float): Boolean {
                        val style = TextStyle(
                            fontFamily = AmiriFontFamily,
                            fontSize = sizeSp.sp,
                            lineHeight = (sizeSp * lineMultiplier).sp,
                            textAlign = if (isOpeningSpread) TextAlign.Center else TextAlign.Justify
                        )
                        var totalH = 0
                        for (plainText in plainSegmentStrings) {
                            val result = textMeasurer.measure(
                                text = plainText,
                                style = style,
                                constraints = Constraints(maxWidth = maxWidthPx)
                            )
                            totalH += result.size.height
                            if (totalH > textBudgetPx) return false
                        }
                        return true
                    }

                    var lo = minAllowedSp
                    var hi = maxAllowedSp
                    var best = minAllowedSp
                    if (fitsAt(hi)) {
                        best = hi
                    } else {
                        repeat(6) {
                            val mid = (lo + hi) / 2f
                            if (fitsAt(mid)) {
                                best = mid
                                lo = mid
                            } else {
                                hi = mid
                            }
                        }
                    }
                    // Step slightly safer to absorb sub-pixel font rounding across OEM renderers
                    val result = (best - 0.15f).coerceAtLeast(minAllowedSp)
                    mushafFittedFontCache.put(fitCacheKey, result)
                    result
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (isOpeningSpread) Arrangement.Center else Arrangement.Top
                ) {
                    segmentTexts.forEachIndexed { segIdx, (segment, annotatedText) ->
                        if (segIdx > 0) Spacer(modifier = Modifier.height(5.dp))

                        if (segment.showHeader) {
                            MushafCompactSurahBanner(
                                surahName = segment.surah.name,
                                darkMode = darkMode,
                                borderColor = borderColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(headerBannerDp)
                            )
                            Spacer(modifier = Modifier.height(segmentGapDp))
                        }

                        if (segment.showBasmala) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(basmalaRowDp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (fittedFontSp * 0.94f).coerceIn(13f, 22f).sp,
                                    lineHeight = (fittedFontSp * 1.25f).coerceIn(18f, 28f).sp,
                                    color = if (darkMode) GoldBright else EmeraldDeep,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(segmentGapDp))
                        }

                        val layoutResultHolder = remember(annotatedText, fittedFontSp) {
                            mutableStateOf<TextLayoutResult?>(null)
                        }

                        Text(
                            text = annotatedText,
                            style = TextStyle(
                                fontFamily = AmiriFontFamily,
                                fontSize = fittedFontSp.sp,
                                lineHeight = (fittedFontSp * lineMultiplier).sp,
                                color = mushafInk,
                                textAlign = if (isOpeningSpread) TextAlign.Center else TextAlign.Justify
                            ),
                            onTextLayout = { layoutResultHolder.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(annotatedText, ayahLookup) {
                                    detectTapGestures { tapOffset ->
                                        val layout = layoutResultHolder.value ?: return@detectTapGestures
                                        val charOffset = layout.getOffsetForPosition(tapOffset)
                                        val hit = annotatedText
                                            .getStringAnnotations(AYAH_ANNOTATION_TAG, charOffset, charOffset)
                                            .firstOrNull()
                                            ?: annotatedText
                                                .getStringAnnotations(
                                                    AYAH_ANNOTATION_TAG,
                                                    (charOffset - 1).coerceAtLeast(0),
                                                    charOffset
                                                )
                                                .firstOrNull()
                                        val pair = hit?.let { ayahLookup[it.item] }
                                        if (pair != null) {
                                            onTapAyah(pair.first, pair.second)
                                        }
                                    }
                                }
                        )
                    }
                }
            }

            // Minimal Mushaf bottom page number footer
            HorizontalDivider(thickness = 0.6.dp, color = borderColor.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IslamicEightPointStar(size = 10.dp, color = markerColor, filled = true, strokeWidth = 1.4f)
                Text(
                    text = "  ${ArabicNormalizer.toArabicDigits(pageData.pageNumber)}  ",
                    fontFamily = AmiriFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = markerColor
                )
                IslamicEightPointStar(size = 10.dp, color = markerColor, filled = true, strokeWidth = 1.4f)
            }
        }
    }
}

private fun buildSegmentAnnotatedString(
    segment: MushafPageSegment,
    markerColor: Color,
    selectedGlobal: Int?,
    playingGlobal: Int?,
    highlightedKey: Pair<Int, Int>?,
    bookmarkedSurahId: Int,
    bookmarkedAyahNumber: Int,
    memorizationMode: Boolean,
    revealedGlobals: Map<Int, Boolean>,
    highlightFill: Color,
    playFill: Color,
    bookmarkFill: Color,
    hiddenColor: Color
): AnnotatedString = buildAnnotatedString {
    segment.ayahs.forEachIndexed { idx, ayah ->
        val start = length
        val isPlaying = playingGlobal == ayah.globalNumber
        val isSelected = selectedGlobal == ayah.globalNumber
        val isHighlighted = highlightedKey?.first == segment.surah.id && highlightedKey.second == ayah.numberInSurah
        val isBookmarked = bookmarkedSurahId == segment.surah.id && bookmarkedAyahNumber == ayah.numberInSurah
        val isHidden = memorizationMode && revealedGlobals[ayah.globalNumber] != true

        val bg = when {
            isPlaying -> playFill
            isSelected || isHighlighted -> highlightFill
            isBookmarked -> bookmarkFill
            else -> Color.Transparent
        }

        val displayText = if (isHidden) {
            " • • • • • "
        } else {
            ayah.text
        }

        pushStyle(
            SpanStyle(
                background = bg,
                color = if (isHidden) hiddenColor else Color.Unspecified
            )
        )
        append(displayText)
        pop()

        // Inline Mushaf Ayah Number Marker right on the same line
        append("\u00A0")
        pushStyle(
            SpanStyle(
                color = markerColor,
                fontSize = 0.78.em,
                fontWeight = FontWeight.Bold,
                background = bg
            )
        )
        append("﴿${ArabicNormalizer.toArabicDigits(ayah.numberInSurah)}﴾")
        pop()

        val end = length
        addStringAnnotation(
            tag = AYAH_ANNOTATION_TAG,
            annotation = "${segment.surah.id}:${ayah.numberInSurah}",
            start = start,
            end = end
        )

        if (idx < segment.ayahs.lastIndex) {
            append(" ")
        }
    }
}

@Composable
private fun MushafCompactSurahBanner(
    surahName: String,
    darkMode: Boolean,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    val bg = if (darkMode) GoldPrimary.copy(alpha = 0.14f) else EmeraldDeep.copy(alpha = 0.08f)
    val textCol = if (darkMode) GoldBright else EmeraldDeep
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, borderColor.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IslamicEightPointStar(size = 14.dp, color = GoldPrimary, filled = true, strokeWidth = 1.6f)
        Text(
            text = surahName,
            fontFamily = AmiriFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = textCol,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IslamicEightPointStar(size = 14.dp, color = GoldPrimary, filled = true, strokeWidth = 1.6f)
    }
}

@Composable
private fun SheetActionButton(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    activeTint: Color = GoldPrimary,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (active) activeTint.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) activeTint else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) activeTint else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
