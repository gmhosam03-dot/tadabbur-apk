package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HadithItem
import com.example.data.staticdata.SeeraAndEventsData
import com.example.domain.ArabicNormalizer
import com.example.ui.components.AyahNumberBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldPrimary

@Composable
fun LearningScreen(
    nawawiHadiths: List<HadithItem>,
    riyadHadiths: List<HadithItem>,
    onEnsureLoaded: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    LaunchedEffect(Unit) { onEnsureLoaded() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 Nawawi, 1 Riyad, 2 Seera
    var query by remember { mutableStateOf("") }
    var selectedRiyadChapter by remember { mutableStateOf("الكل") }

    val riyadChapters = remember(riyadHadiths) {
        listOf("الكل") + riyadHadiths.map { it.chapter }.distinct()
    }

    // Pre-normalize hadith text once off the UI thread for instant searching across 1,896 items
    val nawawiIndex by produceState<List<Pair<HadithItem, String>>>(emptyList(), nawawiHadiths) {
        value = withContext(Dispatchers.Default) {
            nawawiHadiths.map { it to ArabicNormalizer.normalize(it.text) }
        }
    }

    val riyadIndex by produceState<List<Pair<HadithItem, String>>>(emptyList(), riyadHadiths) {
        value = withContext(Dispatchers.Default) {
            riyadHadiths.map { it to ArabicNormalizer.normalize(it.text) }
        }
    }

    val filteredNawawi by produceState(initialValue = nawawiHadiths, nawawiIndex, nawawiHadiths, query) {
        if (query.isBlank()) {
            value = nawawiHadiths
        } else {
            delay(100L)
            value = withContext(Dispatchers.Default) {
                val norm = ArabicNormalizer.normalize(query)
                if (norm.isEmpty()) nawawiHadiths
                else {
                    val idx = if (nawawiIndex.size == nawawiHadiths.size) nawawiIndex
                    else nawawiHadiths.map { it to ArabicNormalizer.normalize(it.text) }
                    idx.filter { it.second.contains(norm) }.map { it.first }
                }
            }
        }
    }

    val filteredRiyad by produceState(initialValue = riyadHadiths, riyadIndex, riyadHadiths, query, selectedRiyadChapter) {
        if (query.isBlank() && selectedRiyadChapter == "الكل") {
            value = riyadHadiths
        } else {
            if (query.isNotBlank()) delay(100L)
            value = withContext(Dispatchers.Default) {
                val norm = ArabicNormalizer.normalize(query)
                val idx = if (riyadIndex.size == riyadHadiths.size) riyadIndex
                else riyadHadiths.map { it to ArabicNormalizer.normalize(it.text) }
                val base = if (selectedRiyadChapter == "الكل") idx
                else idx.filter { it.first.chapter == selectedRiyadChapter }
                if (norm.isEmpty()) base.map { it.first }
                else base.filter { it.second.contains(norm) }.map { it.first }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("learning_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                }
                Text("العلم والحديث والسيرة", fontFamily = AmiriFontFamily, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    0 to "الأربعون النووية (٤٢)",
                    1 to "رياض الصالحين (${ArabicNormalizer.toArabicDigits(riyadHadiths.size)})",
                    2 to "السيرة النبوية (١٠)"
                ).forEach { (idx, label) ->
                    FilterChip(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx; query = "" },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                        modifier = Modifier.height(48.dp).testTag("learning_tab_$idx")
                    )
                }
            }

            if (selectedTab != 2) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث في الأحاديث…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, contentDescription = "مسح") } },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = GoldPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (selectedTab == 1 && riyadChapters.size > 1) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    riyadChapters.forEach { ch ->
                        FilterChip(
                            selected = selectedRiyadChapter == ch,
                            onClick = { selectedRiyadChapter = ch },
                            label = { Text(ch, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = MaterialTheme.colorScheme.onSecondary),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            when (selectedTab) {
                0 -> {
                    if (nawawiHadiths.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = GoldPrimary) }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(filteredNawawi, key = { it.id }) { h ->
                                HadithCard(h)
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
                1 -> {
                    if (riyadHadiths.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = GoldPrimary) }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(filteredRiyad, key = { "${it.chapterId}_${it.id}" }) { h ->
                                HadithCard(h)
                            }
                            item { Spacer(modifier = Modifier.height(16.dp)) }
                        }
                    }
                }
                2 -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(SeeraAndEventsData.seeraChapters, key = { it.number }) { ch ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AyahNumberBadge(number = ch.number, size = 40.dp)
                                        Column {
                                            Text(ch.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(ch.period, style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                                        }
                                    }
                                    Text(ch.summary, style = MaterialTheme.typography.bodyMedium, lineHeight = 25.sp)
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                                        Text("الفائدة: ${ch.lesson}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(10.dp))
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithCard(h: HadithItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(h.chapter, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                }
                Text("حديث ${ArabicNormalizer.toArabicDigits(h.id)}", style = MaterialTheme.typography.labelSmall, color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
            Text(h.text, fontFamily = AmiriFontFamily, fontSize = 20.sp, lineHeight = 36.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
