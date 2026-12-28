package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferencesState
import com.example.data.local.AyahNoteEntity
import com.example.data.local.FavoriteAyahEntity
import com.example.data.model.JuzInfo
import com.example.data.model.MushafPageInfo
import com.example.data.model.QuranSearchResult
import com.example.data.model.SurahMeta
import com.example.domain.ArabicNormalizer
import com.example.ui.components.AyahNumberBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

@Composable
fun QuranListScreen(
    surahs: List<SurahMeta>,
    juzList: List<JuzInfo>,
    pageList: List<MushafPageInfo>,
    favorites: List<FavoriteAyahEntity>,
    notes: List<AyahNoteEntity>,
    khatmaCompletedDays: Set<Int>,
    prefs: AppPreferencesState,
    searchQuery: String,
    searchResults: List<QuranSearchResult>,
    isSearching: Boolean,
    initialTab: Int = 0, // 0 Surah, 1 Juz, 2 Page, 3 Khatma, 4 Favorites, 5 Notes
    onSearchQueryChange: (String) -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenMushafPage: (Int) -> Unit = { _ -> },
    onRemoveFavorite: (Int) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onToggleKhatmaDay: (Int) -> Unit,
    onResetKhatma: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val surahsById = remember(surahs) { surahs.associateBy { it.id } }

    val filteredSurahs = remember(surahs, searchQuery) {
        val q = ArabicNormalizer.normalize(searchQuery)
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.namePlain.contains(q) ||
                it.id.toString() == q ||
                ArabicNormalizer.toArabicDigits(it.id) == searchQuery.trim()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "القرآن الكريم",
                fontFamily = AmiriFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("ابحث بكلمة في الآيات أو اسم السورة…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth().testTag("quran_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (searchQuery.isBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        0 to "السور (${ArabicNormalizer.toArabicDigits(surahs.size)})",
                        1 to "الأجزاء (٣٠)",
                        2 to "الصفحات (٦٠٤)",
                        3 to "الختمة",
                        4 to "المفضلة (${ArabicNormalizer.toArabicDigits(favorites.size)})",
                        5 to "ملاحظاتي (${ArabicNormalizer.toArabicDigits(notes.size)})"
                    )
                    tabs.forEach { (idx, label) ->
                        FilterChip(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(48.dp).testTag("quran_tab_$idx")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (searchQuery.isNotBlank()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredSurahs.isNotEmpty()) {
                        item { Text("السور المطابقة", style = MaterialTheme.typography.titleSmall, color = GoldPrimary) }
                        items(filteredSurahs, key = { "s_${it.id}" }) { surah ->
                            SurahRowCard(surah = surah, onClick = { onOpenSurah(surah.id, 1) })
                        }
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            Text("الآيات المطابقة", style = MaterialTheme.typography.titleSmall, color = GoldPrimary)
                            if (isSearching) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = GoldPrimary)
                        }
                    }
                    if (!isSearching && searchResults.isEmpty() && filteredSurahs.isEmpty()) {
                        item {
                            Text(
                                "لم يتم العثور على نتائج مطابقة. جرّب كلمة أخرى.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
                            )
                        }
                    }
                    items(searchResults, key = { "r_${it.globalNumber}" }) { result ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(result.surahId, result.ayahNumber) },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text(
                                        "${result.surahName} • آية ${ArabicNormalizer.toArabicDigits(result.ayahNumber)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                Text(result.text, fontFamily = AmiriFontFamily, fontSize = 20.sp, lineHeight = 36.sp)
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            } else when (selectedTab) {
                0 -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(prefs.lastSurahId, prefs.lastAyahNumber) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldPrimary)
                                    Column {
                                        Text("آخر موضع قراءة", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text("${prefs.lastSurahName} • آية ${ArabicNormalizer.toArabicDigits(prefs.lastAyahNumber)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        items(surahs, key = { it.id }) { surah ->
                            SurahRowCard(surah = surah, onClick = { onOpenSurah(surah.id, 1) })
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
                1 -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(juzList, key = { it.juz }) { juz ->
                            val startName = surahsById[juz.startSurah]?.name ?: ""
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(juz.startSurah, juz.startAyah) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AyahNumberBadge(number = juz.juz, size = 42.dp)
                                        Column {
                                            Text("الجزء ${ArabicNormalizer.toArabicDigits(juz.juz)}", fontFamily = AmiriFontFamily, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                                            Text("يبدأ من $startName • آية ${ArabicNormalizer.toArabicDigits(juz.startAyah)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text("${ArabicNormalizer.toArabicDigits(juz.count)} آية", style = MaterialTheme.typography.labelMedium, color = GoldPrimary)
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
                2 -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(pageList, key = { it.page }) { pg ->
                            val startName = surahsById[pg.startSurah]?.name ?: ""
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenMushafPage(pg.page) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AyahNumberBadge(number = pg.page, size = 40.dp)
                                        Column {
                                            Text("صفحة ${ArabicNormalizer.toArabicDigits(pg.page)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("$startName • آية ${ArabicNormalizer.toArabicDigits(pg.startAyah)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Text("${ArabicNormalizer.toArabicDigits(pg.count)} آيات", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
                3 -> {
                    // 30-Day Khatma Plan
                    val doneCount = khatmaCompletedDays.size
                    val progress = doneCount / 30f
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column {
                                            Text("خطة ختم القرآن في ٣٠ يومًا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = GoldBright)
                                            Text("تم إنجاز ${ArabicNormalizer.toArabicDigits(doneCount)} من ٣٠ جزءًا", style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color(0xFFDDE7E1))
                                        }
                                        IconButton(onClick = onResetKhatma) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = "إعادة الخطة", tint = GoldBright)
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(5.dp)),
                                        color = GoldBright,
                                        trackColor = androidx.compose.ui.graphics.Color(0x33FFFFFF)
                                    )
                                }
                            }
                        }
                        items(juzList, key = { "k_${it.juz}" }) { juz ->
                            val done = khatmaCompletedDays.contains(juz.juz)
                            val startName = surahsById[juz.startSurah]?.name ?: ""
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(juz.startSurah, juz.startAyah) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface),
                                border = BorderStroke(if (done) 1.5.dp else 1.dp, if (done) GoldPrimary else MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                                        AyahNumberBadge(number = juz.juz, size = 40.dp)
                                        Column {
                                            Text("اليوم ${ArabicNormalizer.toArabicDigits(juz.juz)} • الجزء ${ArabicNormalizer.toArabicDigits(juz.juz)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text("ابدأ من $startName • آية ${ArabicNormalizer.toArabicDigits(juz.startAyah)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(
                                        onClick = { onToggleKhatmaDay(juz.juz) },
                                        modifier = Modifier.testTag("khatma_toggle_${juz.juz}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = if (done) "مكتمل" else "تحديد كمكتمل",
                                            tint = if (done) GoldPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
                4 -> {
                    if (favorites.isEmpty()) {
                        EmptyStateBox(Icons.Rounded.FavoriteBorder, "لا توجد آيات في المفضلة بعد", "اضغط على أيقونة القلب عند قراءة أي آية لحفظها هنا.")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(favorites, key = { it.globalNumber }) { fav ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(fav.surahId, fav.ayahNumber) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${fav.surahName} • آية ${ArabicNormalizer.toArabicDigits(fav.ayahNumber)}", style = MaterialTheme.typography.labelLarge, color = GoldPrimary)
                                            IconButton(onClick = { onRemoveFavorite(fav.globalNumber) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                            }
                                        }
                                        Text(fav.ayahText, fontFamily = AmiriFontFamily, fontSize = 21.sp, lineHeight = 38.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
                5 -> {
                    if (notes.isEmpty()) {
                        EmptyStateBox(Icons.Rounded.NoteAlt, "لا توجد ملاحظات بعد", "يمكنك كتابة تدبرك الشخصي على أي آية من شاشة القراءة.")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(notes, key = { it.globalNumber }) { note ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().clickable { onOpenSurah(note.surahId, note.ayahNumber) },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${note.surahName} • آية ${ArabicNormalizer.toArabicDigits(note.ayahNumber)}", style = MaterialTheme.typography.labelLarge, color = GoldPrimary)
                                            IconButton(onClick = { onDeleteNote(note.globalNumber) }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الملاحظة")
                                            }
                                        }
                                        Text(note.noteText, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(54.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun SurahRowCard(surah: SurahMeta, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag("surah_card_${surah.id}").clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                AyahNumberBadge(number = surah.id, size = 42.dp)
                Column {
                    Text(surah.name, fontFamily = AmiriFontFamily, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("${surah.revelationType} • ${ArabicNormalizer.toArabicDigits(surah.ayahCount)} آية", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(surah.revelationType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
        }
    }
}
