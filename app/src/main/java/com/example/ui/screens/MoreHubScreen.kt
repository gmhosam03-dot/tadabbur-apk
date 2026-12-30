package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayLesson
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppPreferencesState
import com.example.data.model.HijriDateInfo
import com.example.domain.ArabicNormalizer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldPrimary

@Composable
fun MoreHubScreen(
    prefs: AppPreferencesState,
    hijriInfo: HijriDateInfo,
    salawatTodayCount: Int,
    tasbeehTodayCount: Int,
    onOpenDuas: () -> Unit,
    onOpenEducation: () -> Unit,
    onOpenProphetsStories: () -> Unit,
    onOpenLearning: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSalawat: () -> Unit,
    onOpenNames: () -> Unit,
    onOpenSheikhsVoices: () -> Unit,
    onOpenKidsVoices: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("المزيد", fontFamily = AmiriFontFamily, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(4.dp))
            }

            item { MoreMenuRow("تلاوات الشيوخ", "١٨ شيخًا • ١١٤ سورة كاملة آية بآية مع التظليل", Icons.Rounded.RecordVoiceOver, onOpenSheikhsVoices, "more_sheikhs_voices") }
            item { MoreMenuRow("أصوات الأطفال", "٧ قراء أطفال حقيقيين • عربي صافي ١٠٠٪ بدون شيوخ", Icons.Rounded.ChildCare, onOpenKidsVoices, "more_kids_voices") }
            item { MoreMenuRow("الأدعية الجامعة", "أدعية من القرآن والسنة حسب الفئة", Icons.Rounded.VolunteerActivism, onOpenDuas, "more_duas") }
            item { MoreMenuRow("التعليم (فيديو وشرح مصوّر)", "الصلاة، الوضوء، الزكاة، الصدقات، الصيام", Icons.Rounded.PlayLesson, onOpenEducation, "more_education") }
            item { MoreMenuRow("قصص الأنبياء", "الأنبياء الـ ٢٥ كاملة ومبسّطة • تعمل بدون نت", Icons.Rounded.AutoStories, onOpenProphetsStories, "more_prophets_stories") }
            item { MoreMenuRow("العلم والحديث والسيرة", "الأربعون النووية، رياض الصالحين، والسيرة النبوية", Icons.Rounded.School, onOpenLearning, "more_learning") }
            item {
                MoreMenuRow(
                    "التقويم الهجري ورمضان",
                    if (hijriInfo.isRamadan) "رمضان مبارك • متتبع الصيام" else "${hijriInfo.formattedAr} • باقي ${ArabicNormalizer.toArabicDigits(hijriInfo.daysUntilRamadan)} يوم على رمضان",
                    Icons.Rounded.CalendarMonth,
                    onOpenCalendar,
                    "more_calendar"
                )
            }
            item { MoreMenuRow("السبحة الإلكترونية", "تسبيحات اليوم: ${ArabicNormalizer.toArabicDigits(tasbeehTodayCount)}", Icons.Rounded.TouchApp, onOpenTasbeeh, "more_tasbeeh") }
            item {
                MoreMenuRow(
                    "تذكير الصلاة على النبي ﷺ",
                    if (prefs.salawatIntervalMinutes > 0) "مفعّل كل ${ArabicNormalizer.toArabicDigits(prefs.salawatIntervalMinutes)} د • اليوم: ${ArabicNormalizer.toArabicDigits(salawatTodayCount)}"
                    else "متوقف • اليوم: ${ArabicNormalizer.toArabicDigits(salawatTodayCount)}",
                    Icons.Rounded.NotificationsActive,
                    onOpenSalawat,
                    "more_salawat"
                )
            }
            item { MoreMenuRow("أسماء الله الحسنى", "الأسماء الـ ٩٩ مع معانيها الميسّرة", Icons.Rounded.AutoAwesome, onOpenNames, "more_names") }
            item { MoreMenuRow("بوصلة القبلة", "تحديد اتجاه الكعبة المشرفة مباشرة", Icons.Rounded.Explore, onOpenQibla, "more_qibla") }
            item { MoreMenuRow("الإعدادات", "الوضع الليلي، حجم الخط، القارئ، والتنبيهات", Icons.Rounded.Settings, onOpenSettings, "more_settings") }
            item { MoreMenuRow("عن التطبيق", "تدبر • تطوير حسام عباس", Icons.Rounded.Info, onOpenAbout, "more_about") }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MoreMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag(testTag).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(22.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
