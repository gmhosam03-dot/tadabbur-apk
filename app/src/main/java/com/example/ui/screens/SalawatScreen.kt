package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import com.example.notifications.SalawatPlaybackService
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.AppPreferencesState
import com.example.domain.ArabicNormalizer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary

import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import com.example.ui.components.AlarmPermissionsGuideCard
import com.example.ui.components.RealHumanAudioBadge
import com.example.ui.components.SalawatVoicePickerSection

@Composable
fun SalawatScreen(
    prefs: AppPreferencesState,
    todayCount: Int,
    onManualIncrement: () -> Unit,
    onResetToday: () -> Unit,
    onSelectInterval: (Int) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onTogglePauseDuringMedia: (Boolean) -> Unit = {},
    onSelectVoice: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            onSelectInterval(0)
        }
    }

    fun selectWithPermission(minutes: Int) {
        if (minutes > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            onSelectInterval(minutes)
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSelectInterval(minutes)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("salawat_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "رجوع",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "الصلاة على النبي ﷺ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onResetToday, modifier = Modifier.testTag("salawat_reset_button")) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "تصفير عداد اليوم", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Hero Counter Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldMid, EmeraldDeep, EmeraldDarkBg)))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "﴿ إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ ﴾",
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "عداد اليوم",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFD5E3DC)
                        )
                        Text(
                            text = ArabicNormalizer.toArabicDigits(todayCount),
                            fontFamily = AmiriFontFamily,
                            fontSize = 62.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(GoldPrimary)
                                .testTag("salawat_tap_button")
                                .clickable { onManualIncrement() }
                                .padding(horizontal = 28.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى مُحَمَّدٍ ﷺ",
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDarkBg,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Reminder Interval Selector
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = GoldPrimary)
                            Text(
                                text = "فترة التذكير التلقائي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "يظهر لك إشعار هادئ لتذكيرك بالصلاة على النبي ﷺ ويزداد عداد اليوم تلقائيًا.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                0 to "إيقاف",
                                5 to "٥ د",
                                10 to "١٠ د",
                                20 to "٢٠ د",
                                30 to "٣٠ د",
                                60 to "٦٠ د"
                            ).forEach { (minutes, label) ->
                                FilterChip(
                                    selected = prefs.salawatIntervalMinutes == minutes,
                                    onClick = { selectWithPermission(minutes) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("salawat_interval_$minutes")
                                )
                            }
                        }
                    }
                }
            }

            // Sound & Vibration toggles
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = GoldPrimary)
                                Column {
                                    Text("صوت الصلاة على النبي ﷺ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("صوت بشري حقيقي مسجل يعمل محليًا حتى والشاشة مقفلة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = prefs.salawatSoundEnabled,
                                onCheckedChange = onToggleSound,
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                                modifier = Modifier.testTag("salawat_sound_switch")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.Vibration, contentDescription = null, tint = GoldPrimary)
                                Column {
                                    Text("اهتزاز", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("اهتزاز خفيف مع التنبيه", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = prefs.salawatVibrateEnabled,
                                onCheckedChange = onToggleVibrate,
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                                modifier = Modifier.testTag("salawat_vibrate_switch")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.VolumeOff, contentDescription = null, tint = GoldPrimary)
                                Column {
                                    Text("كتم التذكير أثناء القرآن أو الفيديو", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("يبقى الإشعار الصامت ويعمل العداد بدون مقاطعة التلاوة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = prefs.salawatPauseDuringMedia,
                                onCheckedChange = onTogglePauseDuringMedia,
                                colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                                modifier = Modifier.testTag("salawat_pause_media_switch")
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    ContextCompat.startForegroundService(
                                        context,
                                        SalawatPlaybackService.startIntent(context, "تجربة صوت الصلاة على النبي ﷺ")
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, GoldPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("salawat_test_sound_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("تجربة الصوت", color = GoldPrimary, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startService(SalawatPlaybackService.stopIntent(context)) }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("salawat_stop_sound_button")
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = "إيقاف الصوت", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("إيقاف")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RealHumanAudioBadge()
                        SalawatVoicePickerSection(
                            selectedVoiceId = prefs.selectedSalawatVoiceId,
                            onSelectVoice = onSelectVoice
                        )
                    }
                }
            }

            item {
                AlarmPermissionsGuideCard(
                    title = "ضمان عمل التذكير بالخلفية"
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
