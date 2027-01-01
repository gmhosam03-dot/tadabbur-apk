package com.example.ui.screens

import android.content.Context
import android.media.AudioManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppPreferencesState
import com.example.data.model.CalculationMethod
import com.example.data.model.Reciter
import com.example.domain.ArabicNormalizer
import com.example.notifications.AdhanPlaybackService
import com.example.notifications.AdhanSequence
import com.example.notifications.SalawatPlaybackService
import com.example.ui.components.AdhanMuezzinPickerCard
import com.example.ui.components.AlarmPermissionsGuideCard
import com.example.ui.components.PreAdhanAlertSection
import com.example.ui.components.SalawatVoicePickerSection
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

@Composable
fun SettingsScreen(
    prefs: AppPreferencesState,
    onToggleDarkMode: (Boolean) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onSelectRecitationStyle: (com.example.data.model.RecitationStyle) -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onTogglePrayerNotifications: (Boolean) -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onSelectSalawatInterval: (Int) -> Unit,
    onToggleSalawatPauseDuringMedia: (Boolean) -> Unit = {},
    onSelectPreAdhanMinutes: (Int) -> Unit = {},
    onSelectAdhanMuezzin: (String) -> Unit = {},
    onSelectAdhanDua: (String) -> Unit = {},
    onSelectSalawatVoice: (String) -> Unit = {},
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text("الإعدادات", fontFamily = AmiriFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = GoldPrimary)
                            Column {
                                Text("الوضع الليلي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("خلفية خضراء داكنة مريحة للعين", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = prefs.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = GoldPrimary)
                                Text("حجم خط القرآن", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(ArabicNormalizer.toArabicDigits(prefs.quranFontSizeSp.toInt()), style = MaterialTheme.typography.titleSmall, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = prefs.quranFontSizeSp,
                            onValueChange = onFontSizeChange,
                            valueRange = 18f..40f,
                            steps = 10,
                            colors = SliderDefaults.colors(thumbColor = GoldPrimary, activeTrackColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("settings_font_slider")
                        )
                        Text(
                            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = prefs.quranFontSizeSp.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                val context = LocalContext.current
                val audioManager = remember(context) {
                    context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                }
                val maxAlarmVol = remember(audioManager) {
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM).coerceAtLeast(1)
                }
                var alarmVol by remember(audioManager) {
                    mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_ALARM))
                }
                val lifecycleOwner = LocalLifecycleOwner.current
                DisposableEffect(lifecycleOwner, audioManager) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            alarmVol = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }
                val alarmPct = ((alarmVol.toFloat() / maxAlarmVol.toFloat()) * 100f).toInt().coerceIn(0, 100)
                val adhanState by AdhanSequence.state.collectAsStateWithLifecycle()

                val volPercent = (prefs.masterVolume * 100f).toInt().coerceIn(0, 100)
                val volLabel = when {
                    volPercent == 0 -> "كتم"
                    volPercent >= 95 -> "١٠٠٪ (أعلى صوت جدًا +٢٠ dB)"
                    volPercent >= 70 -> "${ArabicNormalizer.toArabicDigits(volPercent)}٪ (صوت عالٍ)"
                    else -> "${ArabicNormalizer.toArabicDigits(volPercent)}٪"
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = GoldPrimary)
                                Text(
                                    "مستوى الصوت العام",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                volLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = prefs.masterVolume,
                            onValueChange = onMasterVolumeChange,
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldPrimary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("settings_master_volume_slider")
                        )
                        Text(
                            "يتحكم في علو صوت الأذان، دعاء ما بعد الأذان، الصلاة على النبي ﷺ، وفيديوهات التعليم.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "مستوى صوت المنبه في الجهاز: ${ArabicNormalizer.toArabicDigits(alarmPct)}٪",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (alarmPct < 85) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (alarmPct < 85) {
                            Button(
                                onClick = {
                                    runCatching {
                                        audioManager.setStreamVolume(
                                            AudioManager.STREAM_ALARM,
                                            maxAlarmVol,
                                            AudioManager.FLAG_SHOW_UI
                                        )
                                        alarmVol = audioManager.getStreamVolume(AudioManager.STREAM_ALARM)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = EmeraldDeep
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_boost_alarm_volume_button")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "  رفع صوت المنبه في الجهاز لأعلى درجة",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                if (adhanState.isActive) {
                                    runCatching { context.startService(AdhanPlaybackService.stopIntent(context)) }
                                } else {
                                    runCatching {
                                        ContextCompat.startForegroundService(
                                            context,
                                            AdhanPlaybackService.startIntent(context, "dhuhr")
                                        )
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_test_adhan_button")
                        ) {
                            Icon(
                                if (adhanState.isActive) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = if (adhanState.isActive) "إيقاف التجربة" else "تجربة الأذان والدعاء الآن",
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                if (adhanState.isActive) "  إيقاف تجربة الأذان" else "  تجربة الأذان والدعاء الآن",
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = GoldPrimary)
                            Text("نوع التلاوة والقارئ الافتراضي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            com.example.data.model.RecitationStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = prefs.selectedRecitationStyle == style,
                                    onClick = { onSelectRecitationStyle(style) },
                                    label = { Text(style.labelAr, fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = EmeraldDeep),
                                    modifier = Modifier.height(48.dp).testTag("settings_style_${style.id}")
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Reciter.byStyle(prefs.selectedRecitationStyle).forEach { reciter ->
                                FilterChip(
                                    selected = prefs.selectedReciter == reciter,
                                    onClick = { onSelectReciter(reciter) },
                                    label = { Text(reciter.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = GoldPrimary)
                                Text("تنبيهات الأذان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Switch(
                                checked = prefs.prayerNotificationsEnabled,
                                onCheckedChange = onTogglePrayerNotifications,
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright)
                            )
                        }
                        PreAdhanAlertSection(
                            minutesBefore = prefs.preAdhanMinutesBefore,
                            onSelectMinutes = onSelectPreAdhanMinutes
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = GoldPrimary)
                            Text("تذكير الصلاة على النبي ﷺ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "إيقاف", 5 to "٥ د", 10 to "١٠ د", 20 to "٢٠ د", 30 to "٣٠ د", 60 to "٦٠ د").forEach { (mins, label) ->
                                FilterChip(
                                    selected = prefs.salawatIntervalMinutes == mins,
                                    onClick = { onSelectSalawatInterval(mins) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary),
                                    modifier = Modifier.height(48.dp).testTag("settings_salawat_interval_$mins")
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.VolumeOff, contentDescription = null, tint = GoldPrimary)
                                Column {
                                    Text("منع تداخل التذكير مع التلاوة أو الفيديو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("يبقى الإشعار الصامت ويعمل العداد بدون مقاطعة الصوت", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = prefs.salawatPauseDuringMedia,
                                onCheckedChange = onToggleSalawatPauseDuringMedia,
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                                modifier = Modifier.testTag("settings_salawat_pause_media_switch")
                            )
                        }
                        val salawatCtx = LocalContext.current
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        ContextCompat.startForegroundService(
                                            salawatCtx,
                                            SalawatPlaybackService.startIntent(salawatCtx, "تجربة صوت الصلاة على النبي ﷺ")
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_test_salawat_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                Text("  تجربة صوت التذكير", color = GoldPrimary, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching { salawatCtx.startService(SalawatPlaybackService.stopIntent(salawatCtx)) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_stop_salawat_button")
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "إيقاف صوت التذكير", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Text("  إيقاف")
                            }
                        }
                        SalawatVoicePickerSection(
                            selectedVoiceId = prefs.selectedSalawatVoiceId,
                            onSelectVoice = onSelectSalawatVoice
                        )
                    }
                }
            }

            item {
                AdhanMuezzinPickerCard(
                    selectedMuezzinId = prefs.selectedAdhanMuezzinId,
                    selectedDuaId = prefs.selectedAdhanDuaId,
                    onSelectMuezzin = onSelectAdhanMuezzin,
                    onSelectDua = onSelectAdhanDua
                )
            }

            item {
                AlarmPermissionsGuideCard(
                    title = "إعداد الأذونات للتنبيهات في الخلفية"
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 6.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = GoldPrimary)
                            Text("طريقة حساب مواقيت الصلاة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        CalculationMethod.entries.forEach { method ->
                            Row(
                                modifier = Modifier.fillMaxWidth().height(48.dp).clickable { onSelectCalculationMethod(method) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = prefs.calculationMethod == method,
                                    onClick = { onSelectCalculationMethod(method) },
                                    colors = RadioButtonDefaults.colors(selectedColor = GoldPrimary)
                                )
                                Text(method.labelAr, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("settings_about_card").clickable { onOpenAbout() },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = EmeraldDeep)
                            Column {
                                Text("عن التطبيق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                Text("تطوير: حسام عباس", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f))
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = EmeraldDeep)
                    }
                }
            }

            item {
                ContactUsCard()
            }
        }
    }
}
