package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferencesState
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerSchedule
import com.example.data.staticdata.SeeraAndEventsData
import com.example.domain.ArabicNormalizer
import com.example.domain.PrayerTimeCalculator
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import java.util.TimeZone

@Composable
fun CalendarRamadanScreen(
    prefs: AppPreferencesState,
    hijriInfo: HijriDateInfo,
    prayerSchedule: PrayerSchedule,
    fastedDays: Set<Int>,
    onToggleRamadanMode: (Boolean) -> Unit,
    onToggleFastDay: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val tz = remember(prefs.timeZoneId) { TimeZone.getTimeZone(prefs.timeZoneId) }
    val suhoorTime = prayerSchedule.prayers.firstOrNull { it.id == "fajr" }?.timeMillis
    val iftarTime = prayerSchedule.prayers.firstOrNull { it.id == "maghrib" }?.timeMillis
    val showRamadanSection = hijriInfo.isRamadan || prefs.ramadanModeEnabled

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("calendar_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text("التقويم الهجري ورمضان", fontFamily = AmiriFontFamily, fontSize = 27.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            // Hijri Hero Card & Ramadan Countdown
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                    border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldMid, EmeraldDarkBg)))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = GoldBright)
                            Text("اليوم الهجري", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                        }
                        Text(hijriInfo.formattedAr, fontFamily = AmiriFontFamily, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)

                        Surface(shape = RoundedCornerShape(50), color = Color(0x30C9A227), border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.7f))) {
                            Text(
                                text = if (hijriInfo.isRamadan) {
                                    "رمضان كريم • اليوم ${ArabicNormalizer.toArabicDigits(hijriInfo.day)} من رمضان"
                                } else {
                                    "باقي على رمضان المبارك: ${ArabicNormalizer.toArabicDigits(hijriInfo.daysUntilRamadan)} يوم"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldBright,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Ramadan Mode Toggle + Suhoor / Iftar Times + Fasting Tracker
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = GoldPrimary)
                            Column {
                                Text("وضع رمضان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("عرض أوقات السحور والإفطار ومتتبع الصيام", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = showRamadanSection,
                            onCheckedChange = onToggleRamadanMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                            modifier = Modifier.testTag("ramadan_mode_switch")
                        )
                    }
                }
            }

            if (showRamadanSection) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = GoldPrimary)
                                Text("السحور (الإمساك / الفجر)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                Text(
                                    suhoorTime?.let { PrayerTimeCalculator.formatTimeAr(it, tz) } ?: "--:--",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = EmeraldDeep)
                                Text("الإفطار (المغرب)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                Text(
                                    iftarTime?.let { PrayerTimeCalculator.formatTimeAr(it, tz) } ?: "--:--",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                            }
                        }
                    }
                }

                // 30-day Fasting Tracker Grid
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("متتبع صيام رمضان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${ArabicNormalizer.toArabicDigits(fastedDays.size)} / ٣٠ يومًا", style = MaterialTheme.typography.labelLarge, color = GoldPrimary)
                            }
                            LinearProgressIndicator(
                                progress = { fastedDays.size / 30f },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = GoldPrimary,
                                trackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (row in 0 until 5) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        for (col in 1..6) {
                                            val day = row * 6 + col
                                            val fasted = fastedDays.contains(day)
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("ramadan_day_$day")
                                                    .clickable { onToggleFastDay(day) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (fasted) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                                border = BorderStroke(1.dp, if (fasted) GoldPrimary else MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    if (fasted) {
                                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GoldBright, modifier = Modifier.size(14.dp))
                                                            Text(ArabicNormalizer.toArabicDigits(day), style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                                        }
                                                    } else {
                                                        Text(ArabicNormalizer.toArabicDigits(day), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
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
            }

            // Islamic Events List
            item {
                Text("المناسبات الإسلامية في العام الهجري", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }
            items(SeeraAndEventsData.islamicEvents, key = { "${it.hijriMonth}_${it.hijriDay}" }) { ev ->
                val isCurrentMonth = ev.hijriMonth == hijriInfo.month
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isCurrentMonth) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (isCurrentMonth) GoldPrimary else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                                Text(
                                    "${ArabicNormalizer.toArabicDigits(ev.hijriDay)} ${PrayerTimeCalculator.hijriMonthName(ev.hijriMonth)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
