package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.AppPreferencesState
import com.example.data.model.AyahItem
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.domain.ArabicNormalizer
import com.example.domain.AyahImageSharer
import com.example.ui.components.AyahNumberBadge
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.SurahArchHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surah: SurahMeta?,
    ayahs: List<AyahItem>,
    isLoading: Boolean,
    scrollTargetAyah: Int?,
    prefs: AppPreferencesState,
    favoriteIds: Set<Int>,
    notesByGlobalId: Map<Int, String>,
    audioState: AudioPlaybackState,
    onConsumeScrollTarget: () -> Unit,
    onBack: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onSelectRepeat: (Int) -> Unit,
    onPlayAyah: (Int, AyahItem) -> Unit,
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
    val listState = rememberLazyListState()
    var tafsirAyah by remember { mutableStateOf<AyahItem?>(null) }
    var noteAyah by remember { mutableStateOf<AyahItem?>(null) }
    var memorizationMode by remember { mutableStateOf(false) }
    val revealedAyahs = remember(surah?.id) { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(scrollTargetAyah, ayahs.size) {
        val target = scrollTargetAyah
        if (target != null && ayahs.isNotEmpty()) {
            val index = ayahs.indexOfFirst { it.numberInSurah == target }
            if (index >= 0) {
                listState.scrollToItem(index + 1)
            }
            onConsumeScrollTarget()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 680.dp)) {
            // Sticky Header
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("reader_back_button")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = surah?.name ?: "القرآن الكريم",
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    memorizationMode = !memorizationMode
                                    revealedAyahs.clear()
                                },
                                modifier = Modifier.testTag("reader_memorize_toggle")
                            ) {
                                Icon(
                                    imageVector = if (memorizationMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "وضع الحفظ والاختبار",
                                    tint = if (memorizationMode) GoldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(onClick = { onFontSizeChange(prefs.quranFontSizeSp - 2f) }, modifier = Modifier.testTag("reader_font_decrease")) {
                                Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط")
                            }
                            IconButton(onClick = { onFontSizeChange(prefs.quranFontSizeSp + 2f) }, modifier = Modifier.testTag("reader_font_increase")) {
                                Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط")
                            }
                        }
                    }

                    // Reciters & Repeat Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp)
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Reciter.entries.forEach { reciter ->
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
                        Spacer(modifier = Modifier.size(4.dp))
                        Icon(Icons.Rounded.Repeat, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                        listOf(1 to "١×", 3 to "٣×", 5 to "٥×", 0 to "∞").forEach { (cnt, lbl) ->
                            FilterChip(
                                selected = prefs.audioRepeatCount == cnt,
                                onClick = { onSelectRepeat(cnt) },
                                label = { Text(lbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldPrimary,
                                    selectedLabelColor = EmeraldDeep
                                ),
                                modifier = Modifier.height(48.dp).testTag("reader_repeat_$cnt")
                            )
                        }
                    }
                }
            }

            if (memorizationMode) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "وضع الحفظ نشط: اضغط على الآية لإظهارها واختبار حفظك",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { revealedAyahs.clear() }) { Text("إخفاء الكل") }
                    }
                }
            }

            if (isLoading || surah == null) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = GoldPrimary)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "header") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SurahArchHeader(surah.name, surah.revelationType, surah.ayahCount)
                            if (surah.id != 1 && surah.id != 9) {
                                Text(
                                    "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (prefs.quranFontSizeSp + 2f).coerceAtMost(34f).sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                "اضغط على أي آية لعرض التفسير الميسر وابن كثير ومعاني الكلمات",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    items(ayahs, key = { it.globalNumber }) { ayah ->
                        val isPlayingThis = audioState.currentGlobalNumber == ayah.globalNumber && (audioState.isPlaying || audioState.isLoading)
                        val isFav = favoriteIds.contains(ayah.globalNumber)
                        val isBookmarked = prefs.lastSurahId == surah.id && prefs.lastAyahNumber == ayah.numberInSurah
                        val hasNote = !notesByGlobalId[ayah.globalNumber].isNullOrBlank()
                        val isHidden = memorizationMode && revealedAyahs[ayah.numberInSurah] != true

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ayah_card_${ayah.numberInSurah}")
                                .clickable {
                                    if (isHidden) {
                                        revealedAyahs[ayah.numberInSurah] = true
                                    } else {
                                        tafsirAyah = ayah
                                    }
                                },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isPlayingThis) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (isPlayingThis) 1.5.dp else 1.dp,
                                color = if (isPlayingThis) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isHidden) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f))
                                            .padding(vertical = 22.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "آية ${ArabicNormalizer.toArabicDigits(ayah.numberInSurah)} مخفية • اضغط للإظهار",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                } else {
                                    Text(
                                        text = ayah.text,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = prefs.quranFontSizeSp.sp,
                                        lineHeight = (prefs.quranFontSizeSp * 1.85f).sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (hasNote) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "ملاحظتك: ${notesByGlobalId[ayah.globalNumber]}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AyahNumberBadge(number = ayah.numberInSurah, size = 32.dp)
                                        Text(
                                            "ص ${ArabicNormalizer.toArabicDigits(ayah.page)} • ج ${ArabicNormalizer.toArabicDigits(ayah.juz)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onPlayAyah(surah.id, ayah) }, modifier = Modifier.testTag("play_ayah_${ayah.numberInSurah}")) {
                                            if (audioState.currentGlobalNumber == ayah.globalNumber && audioState.isLoading) {
                                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = GoldPrimary)
                                            } else {
                                                Icon(
                                                    if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = "تشغيل التلاوة",
                                                    tint = if (isPlayingThis) GoldPrimary else MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        IconButton(onClick = { noteAyah = ayah }, modifier = Modifier.testTag("note_ayah_${ayah.numberInSurah}")) {
                                            Icon(
                                                Icons.Rounded.NoteAlt,
                                                contentDescription = "إضافة ملاحظة",
                                                tint = if (hasNote) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onBookmarkAyah(surah.id, ayah.numberInSurah, surah.name) }) {
                                            Icon(
                                                if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "حفظ علامة القراءة",
                                                tint = if (isBookmarked) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onToggleFavorite(surah.id, surah.name, ayah) }) {
                                            Icon(
                                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "المفضلة",
                                                tint = if (isFav) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = {
                                            AyahImageSharer.shareAyahAsImage(context, surah.name, ayah.numberInSurah, ayah.text)
                                        }) {
                                            Icon(Icons.Rounded.Share, contentDescription = "مشاركة كصورة", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }

            // Mini Audio Player Bar
            AnimatedVisibility(visible = audioState.currentGlobalNumber != null || audioState.errorMessage != null) {
                Surface(color = EmeraldDeep, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                    if (audioState.errorMessage != null) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(audioState.errorMessage, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFD8A8), modifier = Modifier.weight(1f))
                            IconButton(onClick = onClearAudioError) { Icon(Icons.Rounded.Stop, contentDescription = "إغلاق", tint = Color.White) }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${surah?.name ?: ""} • آية ${ArabicNormalizer.toArabicDigits(audioState.currentAyahNumber ?: 1)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                val repeatTxt = when (audioState.repeatTarget) {
                                    0 -> " • تكرار مستمر"
                                    1 -> ""
                                    else -> " • تكرار ${ArabicNormalizer.toArabicDigits(audioState.repeatCompleted + 1)}/${ArabicNormalizer.toArabicDigits(audioState.repeatTarget)}"
                                }
                                Text("${audioState.reciter.displayName}$repeatTxt", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {
                                    val playingAyah = ayahs.firstOrNull { it.globalNumber == audioState.currentGlobalNumber }
                                    if (surah != null && playingAyah != null) onPlayAyah(surah.id, playingAyah)
                                }) {
                                    Icon(if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "تشغيل / إيقاف", tint = GoldBright)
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

    // Tafsir Bottom Sheet (Al-Muyassar | Ibn Kathir | Word-by-Word / Gharib)
    val tAyah = tafsirAyah
    if (tAyah != null && surah != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var tTab by remember(tAyah.globalNumber) { mutableIntStateOf(0) }
        var ibnKathirText by remember(tAyah.globalNumber) { mutableStateOf<String?>(null) }
        var gharibText by remember(tAyah.globalNumber) { mutableStateOf<String?>(null) }
        var extraLoading by remember(tAyah.globalNumber) { mutableStateOf(false) }
        var extraError by remember(tAyah.globalNumber) { mutableStateOf<String?>(null) }

        LaunchedEffect(tTab, tAyah.globalNumber) {
            extraError = null
            if (tTab == 1 && ibnKathirText == null) {
                extraLoading = true
                onLoadIbnKathir(surah.id, tAyah.numberInSurah)
                    .onSuccess { ibnKathirText = it }
                    .onFailure { extraError = it.message }
                extraLoading = false
            } else if (tTab == 2 && gharibText == null) {
                extraLoading = true
                onLoadGharibMeaning(surah.id, tAyah.numberInSurah)
                    .onSuccess { gharibText = it }
                    .onFailure { extraError = it.message }
                extraLoading = false
            }
        }

        ModalBottomSheet(onDismissRequest = { tafsirAyah = null }, sheetState = sheetState, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = GoldPrimary)
                    Text("${surah.name} • آية ${ArabicNormalizer.toArabicDigits(tAyah.numberInSurah)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                Text(tAyah.text, fontFamily = AmiriFontFamily, fontSize = 23.sp, lineHeight = 40.sp, color = MaterialTheme.colorScheme.onSurface)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    listOf(0 to "الميسر", 1 to "ابن كثير", 2 to "معاني الكلمات").forEach { (idx, label) ->
                        FilterChip(
                            selected = tTab == idx,
                            onClick = { tTab = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OrnamentalDivider()

                when {
                    tTab == 0 -> Text(tAyah.tafsir, style = MaterialTheme.typography.bodyLarge, lineHeight = 29.sp)
                    extraLoading -> Box(modifier = Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = GoldPrimary) }
                    extraError != null -> Text(extraError!!, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    tTab == 1 -> Text(ibnKathirText.orEmpty(), style = MaterialTheme.typography.bodyLarge, lineHeight = 29.sp)
                    tTab == 2 -> Text(gharibText.orEmpty(), style = MaterialTheme.typography.bodyLarge, lineHeight = 29.sp)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { AyahImageSharer.shareAyahAsImage(context, surah.name, tAyah.numberInSurah, tAyah.text) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("مشاركة كصورة")
                    }
                    Button(
                        onClick = {
                            noteAyah = tAyah
                            tafsirAyah = null
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Rounded.NoteAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("ملاحظة")
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }

    // Personal Note Dialog
    val nAyah = noteAyah
    if (nAyah != null && surah != null) {
        var noteText by remember(nAyah.globalNumber) { mutableStateOf(notesByGlobalId[nAyah.globalNumber] ?: "") }
        AlertDialog(
            onDismissRequest = { noteAyah = null },
            title = { Text("ملاحظة على آية ${ArabicNormalizer.toArabicDigits(nAyah.numberInSurah)}") },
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
                    onSaveNote(surah.id, surah.name, nAyah, noteText)
                    noteAyah = null
                }) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { noteAyah = null }) { Text("إلغاء") }
            }
        )
    }
}
