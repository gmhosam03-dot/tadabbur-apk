package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.AdhanDuaVoice
import com.example.audio.AdhanMuezzin
import com.example.audio.AudioVoicesCatalog
import com.example.audio.DownloadStatus
import com.example.audio.OfflineMediaManager
import com.example.audio.SalawatVoice
import com.example.domain.ArabicNormalizer
import com.example.notifications.AdhanPlaybackService
import com.example.notifications.NotificationScheduler
import com.example.notifications.SalawatPlaybackService
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

private val ReadyGreen = Color(0xFF1F9D68)

/**
 * Explicit policy badge confirming 100% real human audio (ZERO AI / ZERO TTS).
 */
@Composable
fun RealHumanAudioBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ReadyGreen.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, ReadyGreen.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = ReadyGreen,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "أصوات بشرية حقيقية ١٠٠٪ — بدون أي ذكاء اصطناعي أو صوت آلي في الأذان أو الدعاء أو التذكير",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Pre-Adhan reminder selector ("حان الآن موعد الاستعداد لصلاة ...") for all 5 obligatory prayers.
 */
@Composable
fun PreAdhanAlertSection(
    minutesBefore: Int,
    nextPrayerId: String = "dhuhr",
    onSelectMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val testPrayerId = nextPrayerId.takeIf {
        it in listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
    } ?: "dhuhr"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = GoldPrimary)
            Text(
                text = "تنبيه «حان الآن موعد...» قبل كل صلاة",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = if (minutesBefore > 0) {
                "مفعّل قبل الفجر والظهر والعصر والمغرب والعشاء بـ ${ArabicNormalizer.toArabicDigits(minutesBefore)} دقائق بدقة."
            } else {
                "متوقف حاليًا — اختر عدد الدقائق لتفعيل التنبيه التمهيدي لجميع الصلوات الخمس."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AudioVoicesCatalog.PRE_ADHAN_MINUTE_OPTIONS.forEach { (mins, label) ->
                FilterChip(
                    selected = minutesBefore == mins,
                    onClick = { onSelectMinutes(mins) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("pre_adhan_min_$mins")
                )
            }
        }
        OutlinedButton(
            onClick = {
                NotificationScheduler.showPreAdhanNotification(
                    context = context,
                    prayerId = testPrayerId,
                    minutesBefore = minutesBefore.coerceAtLeast(5)
                )
            },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pre_adhan_test_button")
        ) {
            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("تجربة تنبيه «حان الآن موعد...» الآن", color = GoldPrimary, fontWeight = FontWeight.Bold)
        }
    }
}

/**
 * Full manual picker for Adhan muezzin AND post-Adhan Dua ("اللهم رب هذه الدعوة التامة...").
 */
@Composable
fun AdhanMuezzinPickerCard(
    selectedMuezzinId: String,
    selectedDuaId: String,
    onSelectMuezzin: (String) -> Unit,
    onSelectDua: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tasks by OfflineMediaManager.tasks.collectAsStateWithLifecycle()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = GoldPrimary)
                Column {
                    Text(
                        text = "اختيار مؤذن الأذان ودعاء ما بعد الأذان",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "اختر الشيخ يدويًا — يُحفظ محليًا للعمل بدون إنترنت أو تقطيع",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            RealHumanAudioBadge()

            Text(
                text = "مؤذن الأذان",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            AudioVoicesCatalog.adhanMuezzins.forEach { muezzin ->
                val task = tasks[muezzin.downloadKey] ?: OfflineMediaManager.taskState(context, muezzin.downloadKey, "mp3")
                val readyOffline = AudioVoicesCatalog.isMuezzinReadyOffline(context, muezzin) ||
                    task.status == DownloadStatus.COMPLETED
                AdhanMuezzinRow(
                    muezzin = muezzin,
                    selected = selectedMuezzinId == muezzin.id,
                    readyOffline = readyOffline,
                    downloading = task.status == DownloadStatus.DOWNLOADING,
                    progress = task.progress,
                    progressPercent = task.progressPercent,
                    onSelect = { onSelectMuezzin(muezzin.id) },
                    onDownload = {
                        muezzin.remoteUrl?.let { url ->
                            OfflineMediaManager.startOrResume(context, muezzin.downloadKey, url, "mp3")
                        }
                    },
                    onPreview = {
                        runCatching {
                            ContextCompat.startForegroundService(
                                context,
                                AdhanPlaybackService.startIntent(
                                    context = context,
                                    prayerId = "dhuhr",
                                    muezzinId = muezzin.id,
                                    isPreview = true
                                )
                            )
                        }
                    }
                )
            }

            Text(
                text = "ملاحظة: لصلاة الفجر، إذا اخترت مؤذنًا لا يتضمن عبارة «الصلاة خير من النوم»، يظل أذان الفجر المدمج الكامل يعمل تلقائيًا للفجر.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "صوت دعاء ما بعد الأذان (تمام الدعوة)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            AudioVoicesCatalog.duaVoices.forEach { voice ->
                val task = tasks[voice.downloadKey] ?: OfflineMediaManager.taskState(context, voice.downloadKey, "mp3")
                val readyOffline = AudioVoicesCatalog.isDuaReadyOffline(context, voice) ||
                    task.status == DownloadStatus.COMPLETED
                DuaVoiceRow(
                    voice = voice,
                    selected = selectedDuaId == voice.id,
                    readyOffline = readyOffline,
                    downloading = task.status == DownloadStatus.DOWNLOADING,
                    progress = task.progress,
                    progressPercent = task.progressPercent,
                    onSelect = { onSelectDua(voice.id) },
                    onDownload = {
                        voice.remoteUrl?.let { url ->
                            OfflineMediaManager.startOrResume(context, voice.downloadKey, url, "mp3")
                        }
                    },
                    onPreview = {
                        runCatching {
                            ContextCompat.startForegroundService(
                                context,
                                AdhanPlaybackService.previewDuaIntent(context, voice.id)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AdhanMuezzinRow(
    muezzin: AdhanMuezzin,
    selected: Boolean,
    readyOffline: Boolean,
    downloading: Boolean,
    progress: Float,
    progressPercent: Int,
    onSelect: () -> Unit,
    onDownload: () -> Unit,
    onPreview: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("adhan_muezzin_${muezzin.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, if (selected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selected,
                    onClick = onSelect,
                    colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(muezzin.nameAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (readyOffline) "${muezzin.descriptionAr} • جاهز بدون نت" else "${muezzin.descriptionAr} • ${muezzin.sizeMbLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (readyOffline) {
                    IconButton(
                        onClick = onPreview,
                        modifier = Modifier.testTag("preview_muezzin_${muezzin.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "تجربة ${muezzin.nameAr}", tint = GoldPrimary)
                    }
                } else if (!downloading) {
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier.testTag("download_muezzin_${muezzin.id}")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = "تحميل ${muezzin.nameAr}", tint = GoldPrimary)
                    }
                }
            }
            if (downloading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.weight(1f),
                        color = GoldPrimary
                    )
                    Text(
                        "${ArabicNormalizer.toArabicDigits(progressPercent)}٪",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun DuaVoiceRow(
    voice: AdhanDuaVoice,
    selected: Boolean,
    readyOffline: Boolean,
    downloading: Boolean,
    progress: Float,
    progressPercent: Int,
    onSelect: () -> Unit,
    onDownload: () -> Unit,
    onPreview: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("adhan_dua_${voice.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        border = BorderStroke(1.dp, if (selected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selected,
                    onClick = onSelect,
                    colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(voice.nameAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${voice.durationAr} • ${if (readyOffline) "جاهز بدون نت" else voice.sizeMbLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (readyOffline) {
                    IconButton(
                        onClick = onPreview,
                        modifier = Modifier.testTag("preview_dua_${voice.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "تجربة ${voice.nameAr}", tint = GoldPrimary)
                    }
                } else if (!downloading) {
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier.testTag("download_dua_${voice.id}")
                    ) {
                        Icon(Icons.Rounded.CloudDownload, contentDescription = "تحميل ${voice.nameAr}", tint = GoldPrimary)
                    }
                }
            }
            if (downloading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.weight(1f), color = GoldPrimary)
                    Text("${ArabicNormalizer.toArabicDigits(progressPercent)}٪", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                }
            }
        }
    }
}

/**
 * Reusable manual picker for real-human Salawat voices ("صلِّ على النبي ﷺ").
 */
@Composable
fun SalawatVoicePickerSection(
    selectedVoiceId: String,
    onSelectVoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tasks by OfflineMediaManager.tasks.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "اختيار صوت / شيخ «صلِّ على النبي ﷺ»",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "يُشغَّل محليًا بدون تقطيع — إذا اخترت صوتًا غير محمّل بعد فاضغط زر التحميل بجانبه.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AudioVoicesCatalog.salawatVoices.forEach { voice ->
            val task = tasks[voice.downloadKey] ?: OfflineMediaManager.taskState(context, voice.downloadKey, "mp3")
            val readyOffline = AudioVoicesCatalog.isSalawatReadyOffline(context, voice) ||
                task.status == DownloadStatus.COMPLETED
            val downloading = task.status == DownloadStatus.DOWNLOADING
            val selected = selectedVoiceId == voice.id

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectVoice(voice.id) }
                    .testTag("salawat_voice_${voice.id}"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, if (selected) GoldPrimary else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selected,
                            onClick = { onSelectVoice(voice.id) },
                            colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(voice.nameAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                if (readyOffline) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "جاهز بدون إنترنت",
                                        tint = ReadyGreen,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${voice.descriptionAr} • ${voice.durationAr}${if (!readyOffline) " • ${voice.sizeMbLabel}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (readyOffline) {
                            IconButton(
                                onClick = {
                                    runCatching {
                                        ContextCompat.startForegroundService(
                                            context,
                                            SalawatPlaybackService.startIntent(
                                                context = context,
                                                text = voice.nameAr,
                                                voiceId = voice.id
                                            )
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("preview_salawat_voice_${voice.id}")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "تجربة ${voice.nameAr}", tint = GoldPrimary)
                            }
                        } else if (!downloading) {
                            IconButton(
                                onClick = {
                                    voice.remoteUrl?.let { url ->
                                        OfflineMediaManager.startOrResume(context, voice.downloadKey, url, "mp3")
                                    }
                                },
                                modifier = Modifier.testTag("download_salawat_voice_${voice.id}")
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = "تحميل ${voice.nameAr}", tint = GoldPrimary)
                            }
                        }
                    }
                    if (downloading) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(progress = { task.progress }, modifier = Modifier.weight(1f), color = GoldPrimary)
                            Text("${ArabicNormalizer.toArabicDigits(task.progressPercent)}٪", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            OutlinedButton(
                onClick = {
                    runCatching { context.startService(SalawatPlaybackService.stopIntent(context)) }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("salawat_picker_stop_button")
            ) {
                Icon(Icons.Rounded.Stop, contentDescription = "إيقاف الصوت", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("إيقاف التجربة")
            }
        }
    }
}
