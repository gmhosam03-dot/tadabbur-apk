package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.DownloadStatus
import com.example.audio.OfflineMediaManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferencesState
import com.example.data.model.KidsReciter
import com.example.data.model.KidsRecitersData
import com.example.data.model.RecitationStyle
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.domain.ArabicNormalizer
import com.example.ui.components.IslamicEightPointStar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

enum class RecitersHubMode {
    SHEIKHS,
    KIDS
}

private enum class ReciterSortMode(val labelAr: String) {
    FEATURED("الأبرز"),
    MOST_SURAHS("الأكثر سورًا"),
    ALPHABETICAL("أبجديًا")
}

private data class HubReciterEntry(
    val id: String,
    val displayName: String,
    val shortName: String,
    val subtitleAr: String,
    val style: RecitationStyle,
    val styleBadgeAr: String,
    val surahCount: Int,
    val isAyahByAyah: Boolean,
    val supportsSurah: (Int) -> Boolean,
    val accentColorHex: Long,
    val sheikhRef: Reciter? = null,
    val childRef: KidsReciter? = null
)

private val SHEIKH_ACCENT_PALETTE = listOf(
    0xFF0E533E, 0xFF134857, 0xFF284737, 0xFF3E3B59, 0xFF4A3B22, 0xFF154E46
)

private val CHILD_ACCENT_PALETTE = listOf(
    0xFF0B5C4B, 0xFF175563, 0xFF265C3A, 0xFF3D4B63, 0xFF56441E, 0xFF1D5450, 0xFF115241
)

private fun buildArabicMonogram(name: String): String {
    val cleaned = name.replace(Regex("\\(.*?\\)"), "").trim()
    val parts = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts.first().take(1)} ${parts.last().take(1)}"
        parts.size == 1 -> parts.first().take(2)
        else -> "ق"
    }
}

@Composable
private fun ReciterPortraitFrame(
    mode: RecitersHubMode,
    entry: HubReciterEntry,
    kidsPortraitRequest: ImageRequest,
    size: Dp,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = Color(entry.accentColorHex)
    val borderColor = if (isSelected) GoldBright else GoldPrimary.copy(alpha = 0.65f)
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(accent, EmeraldDeep))
            )
            .border(if (isSelected) 1.8.dp else 1.2.dp, borderColor, shape)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (mode == RecitersHubMode.KIDS) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_kids_quran_reciter_1798513508687)
            } else null
            AsyncImage(
                model = kidsPortraitRequest,
                contentDescription = entry.displayName,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Fit,
                alignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(13.dp))
            )
        } else {
            // Distinct dignified emerald & gold Islamic medallion for each adult Sheikh (uncropped, never mixed with child artwork)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.95f), EmeraldDarkBg))),
                contentAlignment = Alignment.Center
            ) {
                IslamicEightPointStar(
                    size = size - 10.dp,
                    color = GoldPrimary.copy(alpha = if (isSelected) 0.85f else 0.45f),
                    filled = true,
                    strokeWidth = 1.6f
                )
                Text(
                    text = buildArabicMonogram(entry.shortName),
                    fontFamily = AmiriFontFamily,
                    fontSize = if (size >= 72.dp) 24.sp else 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Unified reciters hub shared identically by BOTH:
 * - [RecitersHubMode.SHEIKHS] (18 adult sheikhs ONLY — zero kids, zero child audio)
 * - [RecitersHubMode.KIDS] (7 pure-Arabic REAL child soloists ONLY — zero adult sheikhs, zero English/Urdu/TTS)
 *
 * Both modes share the exact same card layout, uncropped portrait frame, search bar,
 * style filters, sort order, instant auto-play on tap, surah list, and bottom audio bar.
 */
@Composable
fun RecitersHubScreen(
    mode: RecitersHubMode,
    prefs: AppPreferencesState,
    surahs: List<SurahMeta>,
    audioState: AudioPlaybackState,
    onSelectSheikh: (Reciter) -> Unit,
    onPlaySheikhSurah: (Reciter, Int, String) -> Unit,
    onSelectKidsStyle: (RecitationStyle) -> Unit,
    onSelectKidsReciter: (String) -> Unit,
    onPlayKidsSurah: (KidsReciter, Int, String) -> Unit,
    onOpenSurahInReader: (Int, Int) -> Unit,
    onToggleCurrentAudio: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onStopAudio: () -> Unit,
    onClearAudioError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val kidsPortraitRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_kids_quran_reciter_1798513508687)
            .size(256, 256)
            .precision(Precision.INEXACT)
            .crossfade(false)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .build()
    }

    val isKids = mode == RecitersHubMode.KIDS
    val tagPrefix = if (isKids) "kids" else "sheikhs"

    // Build STRICTLY separated entries for this mode only
    val allEntries = remember(mode) {
        if (isKids) {
            KidsRecitersData.all.mapIndexed { idx, child ->
                HubReciterEntry(
                    id = child.id,
                    displayName = child.displayName,
                    shortName = child.shortName,
                    subtitleAr = child.subtitleAr,
                    style = child.style,
                    styleBadgeAr = child.styleBadgeAr,
                    surahCount = child.availableSurahIds.size,
                    isAyahByAyah = false,
                    supportsSurah = child::supportsSurah,
                    accentColorHex = CHILD_ACCENT_PALETTE[idx % CHILD_ACCENT_PALETTE.size],
                    childRef = child
                )
            }
        } else {
            Reciter.entries.mapIndexed { idx, sheikh ->
                HubReciterEntry(
                    id = sheikh.id,
                    displayName = sheikh.displayName,
                    shortName = sheikh.shortName,
                    subtitleAr = "الشيخ القارئ • ${sheikh.style.labelAr} • المصحف كاملًا (١١٤ سورة)",
                    style = sheikh.style,
                    styleBadgeAr = "${sheikh.style.shortLabelAr} • آية بآية",
                    surahCount = 114,
                    isAyahByAyah = true,
                    supportsSurah = { it in 1..114 },
                    accentColorHex = SHEIKH_ACCENT_PALETTE[idx % SHEIKH_ACCENT_PALETTE.size],
                    sheikhRef = sheikh
                )
            }
        }
    }

    var searchQuery by remember(mode) { mutableStateOf("") }
    var selectedStyleFilter by remember(mode) { mutableStateOf<RecitationStyle?>(null) }
    var sortMode by remember(mode) { mutableStateOf(ReciterSortMode.FEATURED) }

    val filteredEntries = remember(allEntries, searchQuery, selectedStyleFilter, sortMode) {
        val normQuery = ArabicNormalizer.normalize(searchQuery)
        val filtered = allEntries.filter { entry ->
            val matchesStyle = selectedStyleFilter == null || entry.style == selectedStyleFilter
            val matchesSearch = normQuery.isEmpty() ||
                ArabicNormalizer.normalize(entry.displayName).contains(normQuery) ||
                ArabicNormalizer.normalize(entry.shortName).contains(normQuery) ||
                ArabicNormalizer.normalize(entry.subtitleAr).contains(normQuery)
            matchesStyle && matchesSearch
        }
        when (sortMode) {
            ReciterSortMode.FEATURED -> filtered
            ReciterSortMode.MOST_SURAHS -> filtered.sortedByDescending { it.surahCount }
            ReciterSortMode.ALPHABETICAL -> filtered.sortedBy { it.displayName }
        }
    }

    val activeReciterId = if (isKids) prefs.selectedKidsReciterId else prefs.selectedReciter.id
    val activeEntry = remember(activeReciterId, filteredEntries, allEntries) {
        filteredEntries.firstOrNull { it.id == activeReciterId }
            ?: allEntries.firstOrNull { it.id == activeReciterId }
            ?: filteredEntries.firstOrNull()
            ?: allEntries.first()
    }

    val hasMatchingReciters = filteredEntries.isNotEmpty()
    val availableSurahs = remember(surahs, activeEntry, searchQuery, hasMatchingReciters) {
        val q = ArabicNormalizer.normalize(searchQuery)
        surahs.filter { meta ->
            activeEntry.supportsSurah(meta.id) && (
                q.isEmpty() ||
                    hasMatchingReciters || // keep active reciter's surahs when searching a reciter name
                    meta.namePlain.contains(q) ||
                    meta.id.toString() == searchQuery.trim()
                )
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("${tagPrefix}_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "رجوع",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = if (isKids) "أصوات الأطفال" else "تلاوات الشيوخ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Unified Hero Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.72f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldMid, EmeraldDarkBg)))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ReciterPortraitFrame(
                                mode = mode,
                                entry = activeEntry,
                                kidsPortraitRequest = kidsPortraitRequest,
                                size = 80.dp,
                                isSelected = true
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = if (isKids) "قسم القراء الأطفال فقط" else "قسم الشيوخ الكبار فقط",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright
                                )
                                Text(
                                    text = if (isKids) {
                                        "قراء أطفال حقيقيون بتلاوات عربية كاملة ١٠٠٪ بدون أي لغة أخرى وبدون أي شيخ بالغ. اضغط على أي قارئ أو سورة ليبدأ التشغيل فورًا."
                                    } else {
                                        "كبار قراء القرآن الكريم (١١٤ سورة كاملة آية بآية مع التظليل). اضغط على أي شيخ أو سورة ليبدأ التشغيل فورًا ويتوقف أي صوت سابق."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE5EDE8)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        if (isKids) Icons.Rounded.Verified else Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isKids) {
                                            "${ArabicNormalizer.toArabicDigits(allEntries.size)} أطفال موثقين • عربي صافي"
                                        } else {
                                            "${ArabicNormalizer.toArabicDigits(allEntries.size)} شيخًا • ١١٤ سورة لكل شيخ"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                // Search bar (identical in both sections)
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(if (isKids) "ابحث باسم الطفل القارئ…" else "ابحث باسم الشيخ القارئ…")
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("${tagPrefix}_search_input")
                    )
                }

                // Style Filters + Sort Order (identical in both sections)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = selectedStyleFilter == null,
                                onClick = { selectedStyleFilter = null },
                                label = {
                                    Text(
                                        "الكل (${ArabicNormalizer.toArabicDigits(allEntries.size)})",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = GoldBright
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("${tagPrefix}_style_all")
                            )
                            RecitationStyle.entries.forEach { style ->
                                val count = allEntries.count { it.style == style }
                                FilterChip(
                                    selected = selectedStyleFilter == style,
                                    onClick = {
                                        selectedStyleFilter = style
                                        if (isKids) onSelectKidsStyle(style)
                                    },
                                    label = {
                                        Text(
                                            "${style.shortLabelAr} (${ArabicNormalizer.toArabicDigits(count)})",
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = GoldBright
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("${tagPrefix}_style_${style.id}")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "الترتيب:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ReciterSortMode.entries.forEach { option ->
                                FilterChip(
                                    selected = sortMode == option,
                                    onClick = { sortMode = option },
                                    label = { Text(option.labelAr) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary.copy(alpha = 0.25f),
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("${tagPrefix}_sort_${option.name.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // Reciters section header
                item {
                    Text(
                        text = if (isKids) {
                            "القراء الأطفال (${ArabicNormalizer.toArabicDigits(filteredEntries.size)})"
                        } else {
                            "الشيوخ القراء (${ArabicNormalizer.toArabicDigits(filteredEntries.size)})"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (filteredEntries.isEmpty()) {
                    item {
                        Text(
                            text = "لا يوجد قارئ يطابق البحث الحالي.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    }
                }

                // Identical card design for EVERY sheikh and EVERY child
                items(filteredEntries, key = { it.id }) { entry ->
                    val isSelected = activeEntry.id == entry.id
                    val isPlayingEntry = if (isKids) {
                        audioState.isKidsMode && audioState.activeKidsReciterId == entry.id && audioState.isPlaying
                    } else {
                        !audioState.isKidsMode && audioState.reciter.id == entry.id && audioState.isPlaying
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("${tagPrefix}_reciter_${entry.id}")
                            .clickable {
                                if (isKids) {
                                    onSelectKidsReciter(entry.id)
                                } else {
                                    entry.sheikhRef?.let(onSelectSheikh)
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ReciterPortraitFrame(
                                mode = mode,
                                entry = entry,
                                kidsPortraitRequest = kidsPortraitRequest,
                                size = 68.dp,
                                isSelected = isSelected
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    entry.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    entry.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = EmeraldDeep.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (isKids) "عربي صافي ١٠٠٪" else "شيخ معتمد",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldDeep,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = GoldPrimary.copy(alpha = 0.18f)
                                    ) {
                                        val surahBadge = if (entry.surahCount == 114) {
                                            "١١٤ سورة كاملة"
                                        } else {
                                            "${ArabicNormalizer.toArabicDigits(entry.surahCount)} سورة"
                                        }
                                        Text(
                                            text = surahBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF7B5C06),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = if (entry.isAyahByAyah) "آية بآية" else "سورة كاملة",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            if (isPlayingEntry) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(GoldPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Pause,
                                        contentDescription = "يعمل الآن",
                                        tint = EmeraldDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Surahs Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "سور ${activeEntry.shortName} (${ArabicNormalizer.toArabicDigits(availableSurahs.size)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            activeEntry.styleBadgeAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Surahs list (tap starts reciting IMMEDIATELY and advances automatically)
                items(availableSurahs, key = { "${activeEntry.id}_${it.id}" }) { surah ->
                    val isPlayingThis = if (isKids) {
                        audioState.isKidsMode &&
                            audioState.activeKidsReciterId == activeEntry.id &&
                            audioState.currentSurahId == surah.id
                    } else {
                        !audioState.isKidsMode &&
                            audioState.reciter.id == activeEntry.id &&
                            audioState.currentSurahId == surah.id
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("${tagPrefix}_surah_${surah.id}")
                            .clickable {
                                if (isKids) {
                                    activeEntry.childRef?.let { onPlayKidsSurah(it, surah.id, surah.name) }
                                } else {
                                    activeEntry.sheikhRef?.let { onPlaySheikhSurah(it, surah.id, surah.name) }
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPlayingThis) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            if (isPlayingThis) 1.5.dp else 1.dp,
                            if (isPlayingThis) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isPlayingThis) EmeraldDeep else MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    ArabicNormalizer.toArabicDigits(surah.id),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPlayingThis) GoldBright else MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    surah.name,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${surah.revelationType} • ${ArabicNormalizer.toArabicDigits(surah.ayahCount)} آية",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (activeEntry.isAyahByAyah) {
                                IconButton(
                                    onClick = {
                                        activeEntry.sheikhRef?.let { onPlaySheikhSurah(it, surah.id, surah.name) }
                                        onOpenSurahInReader(surah.id, 1)
                                    }
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = "فتح في المصحف مع التظليل",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            val dlUrl = if (isKids) {
                                activeEntry.childRef?.fullSurahAudioUrl(surah.id)
                            } else {
                                activeEntry.sheikhRef?.fullSurahAudioUrl(surah.id)
                            }
                            if (dlUrl != null) {
                                val dlKey = if (isKids) {
                                    "kids_${activeEntry.id}_${surah.id}"
                                } else {
                                    "sheikh_${activeEntry.id}_${surah.id}"
                                }
                                val dlCtx = LocalContext.current
                                val allTasks by OfflineMediaManager.tasks.collectAsStateWithLifecycle()
                                val task = allTasks[dlKey] ?: remember(dlKey, allTasks.isEmpty()) {
                                    OfflineMediaManager.taskState(dlCtx, dlKey, "mp3")
                                }
                                when (task.status) {
                                    DownloadStatus.DOWNLOADING -> {
                                        IconButton(
                                            onClick = { OfflineMediaManager.cancel(dlCtx, dlKey, "mp3") },
                                            modifier = Modifier.testTag("${tagPrefix}_dl_cancel_${surah.id}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (task.totalBytes > 0L) {
                                                    CircularProgressIndicator(
                                                        progress = { task.progress },
                                                        modifier = Modifier.size(28.dp),
                                                        strokeWidth = 2.5.dp,
                                                        color = GoldPrimary
                                                    )
                                                } else {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(28.dp),
                                                        strokeWidth = 2.5.dp,
                                                        color = GoldPrimary
                                                    )
                                                }
                                                Text(
                                                    text = if (task.totalBytes > 0L) "${task.progressPercent}%" else "…",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GoldPrimary
                                                )
                                            }
                                        }
                                    }
                                    DownloadStatus.COMPLETED -> {
                                        IconButton(
                                            onClick = { OfflineMediaManager.delete(dlCtx, dlKey, "mp3") },
                                            modifier = Modifier.testTag("${tagPrefix}_dl_done_${surah.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DownloadDone,
                                                contentDescription = "محمّلة بدون إنترنت (اضغط للحذف)",
                                                tint = Color(0xFF1F9D68)
                                            )
                                        }
                                    }
                                    else -> {
                                        IconButton(
                                            onClick = { OfflineMediaManager.startOrResume(dlCtx, dlKey, dlUrl, "mp3") },
                                            modifier = Modifier.testTag("${tagPrefix}_dl_start_${surah.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = if (task.downloadedBytes > 0L) "استكمال التحميل بدون إنترنت" else "تحميل للاستخدام بدون إنترنت",
                                                tint = if (task.status == DownloadStatus.FAILED) MaterialTheme.colorScheme.error else GoldPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (isPlayingThis && audioState.isPlaying) GoldPrimary else EmeraldDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isPlayingThis && audioState.isLoading -> CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = GoldBright
                                    )
                                    isPlayingThis && audioState.isPlaying -> Icon(
                                        Icons.Rounded.Pause,
                                        contentDescription = "إيقاف مؤقت",
                                        tint = EmeraldDeep
                                    )
                                    else -> Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل",
                                        tint = GoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        // Unified bottom audio bar (no AnimatedVisibility wait — instant show/hide!)
        if (audioState.currentSurahId != null || audioState.errorMessage != null) {
            Surface(
                color = EmeraldDeep,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("${tagPrefix}_audio_bar")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (audioState.isFullSurahMode && audioState.durationMs > 0L) {
                        val progress = (audioState.positionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            color = GoldBright,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                        )
                    }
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
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val title = if (audioState.currentAyahNumber != null) {
                                    "${audioState.currentSurahName} • آية ${ArabicNormalizer.toArabicDigits(audioState.currentAyahNumber)}"
                                } else {
                                    audioState.currentSurahName
                                }
                                Text(
                                    title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sectionTag = if (audioState.isKidsMode) "الأطفال" else "الشيوخ"
                                val cacheNote = if (audioState.isPlayingFromCache) " • من الكاش" else ""
                                Text(
                                    "${audioState.currentReciterName} • $sectionTag$cacheNote",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onPreviousTrack) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "السابق", tint = Color.White)
                                }
                                if (audioState.isLoading) {
                                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = GoldBright)
                                    }
                                } else {
                                    IconButton(onClick = onToggleCurrentAudio) {
                                        Icon(
                                            if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "تشغيل / إيقاف مؤقت",
                                            tint = GoldBright
                                        )
                                    }
                                }
                                IconButton(onClick = onNextTrack) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "التالي", tint = Color.White)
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
}
