package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Brightness7
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayLesson
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.R
import com.example.data.local.AppPreferencesState
import com.example.data.model.DailyAyahUi
import com.example.data.model.DuaItem
import com.example.data.model.HadithItem
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerSchedule
import com.example.domain.ArabicNormalizer
import com.example.domain.PrayerTimeCalculator
import com.example.ui.components.GoldIconMedallion
import com.example.ui.components.IslamicEightPointStar
import com.example.ui.components.LivePrayerCountdownText
import com.example.ui.components.OrnateGoldCornerOverlay
import com.example.ui.components.OrnamentalDivider
import kotlinx.coroutines.flow.StateFlow
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneMuted
import com.example.ui.theme.CreamGoldText
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonDarkText
import com.example.ui.theme.GoldCardBorder
import com.example.ui.theme.GoldGlowFill
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldMedallionFill
import com.example.ui.theme.GoldMedallionStroke
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoyalEmeraldBannerOverlay
import com.example.ui.theme.RoyalEmeraldCard
import com.example.ui.theme.RoyalEmeraldCardElevated
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldScrimBottom
import com.example.ui.theme.RoyalEmeraldScrimMid
import com.example.ui.theme.RoyalEmeraldScrimTop
import com.example.ui.theme.RoyalEmeraldSurface
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    prefs: AppPreferencesState,
    dailyAyah: DailyAyahUi?,
    dailyHadith: HadithItem?,
    dailyDua: DuaItem,
    hijriInfo: HijriDateInfo,
    prayerSchedule: PrayerSchedule,
    nowMillisFlow: StateFlow<Long>,
    salawatTodayCount: Int,
    tasbeehTodayCount: Int,
    khatmaCompletedCount: Int,
    onOpenQuran: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenKhatma: () -> Unit,
    onOpenAzkar: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenEducation: () -> Unit,
    onOpenProphetsStories: () -> Unit,
    onOpenLearning: () -> Unit,
    onOpenSalawat: () -> Unit,
    onOpenNames: () -> Unit,
    onOpenSheikhsVoices: () -> Unit,
    onOpenKidsVoices: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onQuickSalawatTap: () -> Unit,
    onPrayerRollover: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDailyTafsir by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalEmeraldDeep),
        contentAlignment = Alignment.TopCenter
    ) {
        // Ornate dark emerald & gold Islamic background artwork
        val context = LocalContext.current
        val bgRequest = remember(context) {
            ImageRequest.Builder(context)
                .data(R.drawable.img_dark_emerald_ornament_bg)
                .size(720, 1280)
                .precision(Precision.INEXACT)
                .crossfade(false)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.DISABLED)
                .build()
        }
        val bgPreviewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_dark_emerald_ornament_bg)
        } else null
        AsyncImage(
            model = bgRequest,
            contentDescription = null,
            placeholder = bgPreviewPainter,
            error = bgPreviewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle vertical emerald scrim so filigree stays visible while text stays razor-sharp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            RoyalEmeraldScrimTop,
                            RoyalEmeraldScrimMid,
                            RoyalEmeraldScrimBottom
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Royal Calligraphy Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Start-aligned Dark Mode toggle button
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GoldGlowFill)
                                .border(1.dp, GoldHairline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = onToggleDarkMode,
                                modifier = Modifier.testTag("home_dark_mode_button")
                            ) {
                                Icon(
                                    imageVector = if (prefs.darkMode) Icons.Rounded.Brightness7 else Icons.Rounded.Brightness4,
                                    contentDescription = "تبديل الوضع الليلي",
                                    tint = GoldBright
                                )
                            }
                        }

                        // Centered gold book & crescent icon beside golden Arabic app title
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_tadabbor_logo),
                                contentDescription = "شعار تدبر",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "تدبر",
                                fontFamily = AmiriFontFamily,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldBright
                            )
                        }

                        // End-aligned Settings button
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GoldGlowFill)
                                .border(1.dp, GoldHairline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("home_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "الإعدادات",
                                    tint = GoldBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldGlowFill,
                        border = BorderStroke(1.dp, GoldHairline)
                    ) {
                        Text(
                            text = hijriInfo.formattedAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneMuted,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Next Prayer Countdown Card (Ornate Hero)
            item {
                val next = prayerSchedule.nextPrayer
                val tz = remember(prefs.timeZoneId) { TimeZone.getTimeZone(prefs.timeZoneId) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_next_prayer_card")
                        .clickable { onOpenPrayer() },
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCard),
                    border = BorderStroke(1.3.dp, GoldCardBorder)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RoyalEmeraldDeep, EmeraldMid.copy(alpha = 0.72f), RoyalEmeraldSurface)
                                    )
                                )
                        )
                        OrnateGoldCornerOverlay(
                            color = GoldBright.copy(alpha = 0.65f),
                            inset = 7.dp,
                            armLength = 16.dp,
                            strokeWidth = 1.2.dp,
                            modifier = Modifier.matchParentSize()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        prefs.cityNameAr,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldBright
                                    )
                                }
                                Text(
                                    text = "الصلاة القادمة: ${next.nameAr}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = CreamGoldText
                                )
                                Text(
                                    text = "الساعة ${PrayerTimeCalculator.formatTimeAr(next.timeMillis, tz)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ChampagneMuted
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = GoldMedallionFill,
                                border = BorderStroke(1.2.dp, GoldMedallionStroke)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "المتبقي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright
                                    )
                                    LivePrayerCountdownText(
                                        targetTimeMillis = next.timeMillis,
                                        nowMillisFlow = nowMillisFlow,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = CreamGoldText,
                                        onReachedZero = onPrayerRollover
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Ayah Hero Card
            if (dailyAyah != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_daily_ayah_card"),
                        shape = RoundedCornerShape(26.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCard),
                        border = BorderStroke(1.3.dp, GoldCardBorder)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                            ) {
                                val bannerRequest = remember(context) {
                                    ImageRequest.Builder(context)
                                        .data(R.drawable.img_emerald_arch_banner)
                                        .size(720, 320)
                                        .precision(Precision.INEXACT)
                                        .crossfade(false)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.DISABLED)
                                        .build()
                                }
                                val previewPainter = if (LocalInspectionMode.current) {
                                    painterResource(R.drawable.img_emerald_arch_banner)
                                } else null
                                AsyncImage(
                                    model = bannerRequest,
                                    contentDescription = "زخرفة إسلامية لآية اليوم",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(RoyalEmeraldBannerOverlay)
                                )
                                OrnateGoldCornerOverlay(
                                    color = GoldBright.copy(alpha = 0.72f),
                                    inset = 8.dp,
                                    armLength = 18.dp,
                                    strokeWidth = 1.3.dp,
                                    modifier = Modifier.matchParentSize()
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 22.dp, vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = GoldMedallionFill,
                                        border = BorderStroke(1.dp, GoldBright)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            IslamicEightPointStar(size = 12.dp, color = GoldBright, filled = true, strokeWidth = 1.5f)
                                            Text(
                                                text = "آية اليوم",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GoldBright
                                            )
                                            IslamicEightPointStar(size = 12.dp, color = GoldBright, filled = true, strokeWidth = 1.5f)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "﴿ ${dailyAyah.text} ﴾",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 24.sp,
                                        lineHeight = 44.sp,
                                        color = CreamGoldText,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "${dailyAyah.surahName} • آية ${ArabicNormalizer.toArabicDigits(dailyAyah.ayahNumber)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldBright
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OrnamentalDivider(color = GoldHairline)
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier
                                            .padding(top = 3.dp)
                                            .size(18.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "تدبر قصير",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GoldBright
                                        )
                                        Text(
                                            dailyAyah.reflection,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CreamGoldText
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { showDailyTafsir = true },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_daily_tafsir_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = GoldPrimary,
                                            contentColor = GoldButtonDarkText
                                        )
                                    ) {
                                        Text("التفسير الميسر", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenSurah(dailyAyah.surahId, dailyAyah.ayahNumber) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_open_daily_surah_button"),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.2.dp, GoldBright)
                                    ) {
                                        Text("اقرأ السورة", color = GoldBright, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Hadith Card (Arba'in Nawawi)
            if (dailyHadith != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_daily_hadith_card")
                            .clickable { onOpenLearning() },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCard),
                        border = BorderStroke(1.dp, GoldHairline)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OrnateGoldCornerOverlay(
                                color = GoldPrimary.copy(alpha = 0.45f),
                                inset = 6.dp,
                                armLength = 12.dp,
                                strokeWidth = 1.dp,
                                modifier = Modifier.matchParentSize()
                            )
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = GoldBright,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            "حديث اليوم",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldBright
                                        )
                                    }
                                    Text(
                                        text = "الأربعون النووية • ${ArabicNormalizer.toArabicDigits(dailyHadith.id)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontSize = 13.sp,
                                        color = ChampagneMuted
                                    )
                                }
                                Text(
                                    text = dailyHadith.text,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    lineHeight = 36.sp,
                                    color = CreamGoldText,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Daily Dua Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_daily_dua_card")
                        .clickable { onOpenDuas() },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCardElevated),
                    border = BorderStroke(1.dp, GoldCardBorder.copy(alpha = 0.85f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OrnateGoldCornerOverlay(
                            color = GoldPrimary.copy(alpha = 0.45f),
                            inset = 6.dp,
                            armLength = 12.dp,
                            strokeWidth = 1.dp,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.VolunteerActivism,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        "دعاء اليوم",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldBright
                                    )
                                }
                                Text(
                                    dailyDua.source,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 13.sp,
                                    color = ChampagneMuted
                                )
                            }
                            Text(
                                text = dailyDua.text,
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 38.sp,
                                color = CreamGoldText
                            )
                        }
                    }
                }
            }

            // Continue Reading & Khatma Banner Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("home_continue_reading_card")
                            .clickable { onOpenSurah(prefs.lastSurahId, prefs.lastAyahNumber) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCard),
                        border = BorderStroke(1.dp, GoldCardBorder.copy(alpha = 0.72f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldIconMedallion(icon = Icons.Rounded.Bookmark, size = 42.dp, iconSize = 22.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "متابعة القراءة",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright
                                )
                                Text(
                                    text = "${prefs.lastSurahName} • ${ArabicNormalizer.toArabicDigits(prefs.lastAyahNumber)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    color = CreamGoldText.copy(alpha = 0.92f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("home_khatma_card")
                            .clickable { onOpenKhatma() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCard),
                        border = BorderStroke(1.dp, GoldCardBorder.copy(alpha = 0.72f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GoldIconMedallion(icon = Icons.AutoMirrored.Rounded.MenuBook, size = 42.dp, iconSize = 22.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "ختمة ٣٠ يومًا",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 17.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright
                                )
                                Text(
                                    text = "${ArabicNormalizer.toArabicDigits(khatmaCompletedCount)} / ٣٠ جزءًا",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    color = CreamGoldText.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Access Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IslamicEightPointStar(size = 18.dp, color = GoldBright, filled = true, strokeWidth = 2f)
                    Text(
                        "أقسام سريعة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldBright
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(GoldHairline)
                    )
                }
            }

            // Quick Access Grid (2 columns × 4 rows)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile("القرآن الكريم", "١١٤ سورة • ٣٠ جزءًا", Icons.AutoMirrored.Rounded.MenuBook, onOpenQuran, "quick_quran_button", Modifier.weight(1f).fillMaxHeight())
                        QuickActionTile("الأذكار", "٥ أقسام يومية", Icons.Rounded.Favorite, onOpenAzkar, "quick_azkar_button", Modifier.weight(1f).fillMaxHeight())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile("الأدعية", "قرآنية ونبوية", Icons.Rounded.VolunteerActivism, onOpenDuas, "quick_duas_button", Modifier.weight(1f).fillMaxHeight())
                        QuickActionTile("السبحة", "اليوم: ${ArabicNormalizer.toArabicDigits(tasbeehTodayCount)}", Icons.Rounded.TouchApp, onOpenTasbeeh, "quick_tasbeeh_button", Modifier.weight(1f).fillMaxHeight())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile("الحديث والسيرة", "رياض الصالحين والنووية", Icons.Rounded.School, onOpenLearning, "quick_learning_button", Modifier.weight(1f).fillMaxHeight())
                        QuickActionTile(
                            "التقويم ورمضان",
                            if (hijriInfo.isRamadan) "رمضان مبارك" else "باقي ${ArabicNormalizer.toArabicDigits(hijriInfo.daysUntilRamadan)} يوم",
                            Icons.Rounded.NightsStay,
                            onOpenCalendar,
                            "quick_calendar_button",
                            Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile("اتجاه القبلة", "${ArabicNormalizer.toArabicDigits(prayerSchedule.qiblaBearingDegrees.toInt())}°", Icons.Rounded.Explore, onOpenQibla, "quick_qibla_button", Modifier.weight(1f).fillMaxHeight())
                        QuickActionTile("أسماء الله الحسنى", "٩٩ اسمًا ومعانيها", Icons.Rounded.AutoAwesome, onOpenNames, "quick_names_button", Modifier.weight(1f).fillMaxHeight())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            "التعليم",
                            "الصلاة، الوضوء، الزكاة، الصدقات، الصيام • شرح وفيديو",
                            Icons.Rounded.PlayLesson,
                            onOpenEducation,
                            "quick_education_button",
                            Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            "قصص الأنبياء",
                            "الأنبياء الـ ٢٥ كاملة ومبسّطة • بدون إنترنت",
                            Icons.Rounded.AutoStories,
                            onOpenProphetsStories,
                            "quick_prophets_stories_button",
                            Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            "تلاوات الشيوخ",
                            "١٨ شيخًا • ١١٤ سورة",
                            Icons.Rounded.RecordVoiceOver,
                            onOpenSheikhsVoices,
                            "quick_sheikhs_voices_button",
                            Modifier.weight(1f).fillMaxHeight()
                        )
                        QuickActionTile(
                            "أصوات الأطفال",
                            "٧ أطفال • عربي صافي",
                            Icons.Rounded.ChildCare,
                            onOpenKidsVoices,
                            "quick_kids_voices_button",
                            Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }

            // Daily Salawat Quick Tap Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCardElevated),
                    border = BorderStroke(1.2.dp, GoldCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenSalawat() }
                        ) {
                            GoldIconMedallion(icon = Icons.Rounded.NotificationsActive, size = 44.dp, iconSize = 22.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "الصلاة على النبي ﷺ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright
                                )
                                Text(
                                    text = "اليوم: ${ArabicNormalizer.toArabicDigits(salawatTodayCount)} • " +
                                        if (prefs.salawatIntervalMinutes > 0) "كل ${ArabicNormalizer.toArabicDigits(prefs.salawatIntervalMinutes)} د" else "التذكير متوقف",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 14.sp,
                                    color = CreamGoldText.copy(alpha = 0.92f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onQuickSalawatTap,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("home_quick_salawat_tap"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = GoldButtonDarkText
                            )
                        ) {
                            Text("صلِّ +١", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }

    if (showDailyTafsir && dailyAyah != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDailyTafsir = false },
            sheetState = sheetState,
            containerColor = RoyalEmeraldSurface,
            contentColor = CreamGoldText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "التفسير الميسر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldBright
                )
                Text(
                    "${dailyAyah.surahName} • آية ${ArabicNormalizer.toArabicDigits(dailyAyah.ayahNumber)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneMuted
                )
                Text(
                    dailyAyah.text,
                    fontFamily = AmiriFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 42.sp,
                    color = CreamGoldText
                )
                OrnamentalDivider(color = GoldHairline)
                Text(
                    dailyAyah.tafsir,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 28.sp,
                    color = CreamGoldText
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .heightIn(min = 128.dp)
            .testTag(testTag)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = RoyalEmeraldCard),
        border = BorderStroke(1.dp, GoldCardBorder.copy(alpha = 0.78f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GoldIconMedallion(
                icon = icon,
                size = 42.dp,
                iconSize = 22.dp
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = CreamGoldText.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
