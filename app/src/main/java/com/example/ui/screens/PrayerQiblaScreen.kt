package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppPreferencesState
import com.example.data.model.CityPreset
import com.example.data.model.PrayerSchedule
import com.example.data.staticdata.CitiesData
import com.example.domain.ArabicNormalizer
import com.example.domain.PrayerTimeCalculator
import com.example.ui.components.LivePrayerCountdownText
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.flow.StateFlow
import com.example.ui.theme.EmeraldDarkBg
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import com.example.notifications.AdhanPlaybackService
import com.example.notifications.AdhanSequence
import com.example.notifications.NotificationScheduler
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Tune
import com.example.ui.components.AdhanMuezzinPickerCard
import com.example.ui.components.AlarmPermissionsGuideCard
import com.example.ui.components.PreAdhanAlertSection
import com.example.ui.theme.ChampagneMuted
import com.example.ui.theme.CreamGoldText
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonDarkText
import com.example.ui.theme.GoldGlowFill
import com.example.ui.theme.GoldHairline
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.RoyalEmeraldCardElevated
import com.example.ui.theme.RoyalEmeraldDeep
import com.example.ui.theme.RoyalEmeraldSurface
import com.example.ui.theme.TextOnDarkMuted
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerQiblaScreen(
    prefs: AppPreferencesState,
    schedule: PrayerSchedule,
    nowMillisFlow: StateFlow<Long>,
    initialTab: Int = 0,
    onTogglePrayerNotifications: (Boolean) -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onApplyGps: (Double, Double, (String) -> Unit) -> Unit,
    onPrayerRollover: () -> Unit = {},
    onAdjustPrayerOffset: (String, Int) -> Unit = { _, _ -> },
    onResetPrayerOffsets: () -> Unit = {},
    onSelectPreAdhanMinutes: (Int) -> Unit = {},
    onSelectAdhanMuezzin: (String) -> Unit = {},
    onSelectAdhanDua: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val adhanState by AdhanSequence.state.collectAsStateWithLifecycle()
    val canExactAlarm = remember(prefs.prayerNotificationsEnabled) {
        NotificationScheduler.canScheduleExactAlarms(context)
    }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 = Times, 1 = Qibla
    var showCityPicker by remember { mutableStateOf(false) }
    var locationMessage by remember { mutableStateOf<String?>(null) }
    var isLocatingGps by remember { mutableStateOf(false) }

    val tz = remember(prefs.timeZoneId) { TimeZone.getTimeZone(prefs.timeZoneId) }

    fun startGpsDetection() {
        if (isLocatingGps) return
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val netEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !netEnabled) {
            locationMessage = "خدمة الموقع (GPS) مغلقة. فعّلها من الهاتف أو اختر المحافظة يدويًا."
            return
        }
        isLocatingGps = true
        locationMessage = "جاري تحديد أقرب محافظة أو مدينة…"
        scope.launch {
            val coords = fetchCurrentOrLastLocation(context)
            isLocatingGps = false
            if (coords != null) {
                onApplyGps(coords.first, coords.second) { msg ->
                    locationMessage = msg
                }
            } else {
                locationMessage = "تعذّر التقاط إشارة GPS حاليًا. يمكنك اختيار محافظتك أو مدينتك يدويًا."
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            startGpsDetection()
        } else {
            locationMessage = "لم يُمنح إذن الموقع. يمكنك اختيار المحافظة أو المدينة يدويًا من القائمة."
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onTogglePrayerNotifications(granted)
    }

    // Auto-detect GPS when opening the Prayer screen (once per screen visit, non-blocking).
    // If permission is already granted and location moved > 15 km, auto-update silently.
    // If GPS is off or denied, stay smoothly on the saved manual city with no freeze/error.
    var autoPromptedGps by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val gpsEnabled = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
            val netEnabled = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
            if (gpsEnabled || netEnabled) {
                val coords = fetchCurrentOrLastLocation(context)
                if (coords != null) {
                    val distKm = PrayerTimeCalculator.calculateDistanceKm(
                        prefs.latitude, prefs.longitude, coords.first, coords.second
                    )
                    if (distKm > 15.0) {
                        onApplyGps(coords.first, coords.second) { msg ->
                            locationMessage = msg
                        }
                    }
                }
            }
        } else if (!autoPromptedGps) {
            autoPromptedGps = true
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    var showAllDetails by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(RoyalEmeraldDeep, EmeraldDarkBg, RoyalEmeraldSurface)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Greeting, Hijri date, and clickable location selector with dropdown chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "السلام عليكم",
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeight = 36.sp
                    )
                    Text(
                        text = "مرحبًا بك في تطبيق تدبر",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = GoldSoft,
                        modifier = Modifier
                            .padding(bottom = 2.dp)
                            .testTag("prayer_welcome_subtitle")
                    )
                    Text(
                        text = schedule.hijriDateAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneMuted,
                        fontSize = 14.sp
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showCityPicker = true }
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                            .testTag("prayer_city_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = prefs.cityNameAr,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "تغيير المكان",
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Compact GPS refresh button (48dp touch target) + Qibla switcher
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isLocatingGps) return@IconButton
                            val hasFine = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                startGpsDetection()
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        enabled = !isLocatingGps,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GoldGlowFill)
                            .testTag("prayer_gps_button")
                    ) {
                        if (isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = GoldBright
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "تحديد الموقع تلقائيًا",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (locationMessage != null) {
                Text(
                    text = locationMessage!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldBright,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Compact mode tabs (Prayer Times / Qibla Compass) matching dark emerald theme
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text("المواقيت", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldBright,
                        selectedLabelColor = GoldButtonDarkText,
                        selectedLeadingIconColor = GoldButtonDarkText,
                        containerColor = RoyalEmeraldSurface,
                        labelColor = ChampagneMuted,
                        iconColor = ChampagneMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTab == 0,
                        borderColor = GoldHairline,
                        selectedBorderColor = GoldBright
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("prayer_tab_times")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Explore,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    label = { Text("بوصلة القبلة", fontWeight = FontWeight.SemiBold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldBright,
                        selectedLabelColor = GoldButtonDarkText,
                        selectedLeadingIconColor = GoldButtonDarkText,
                        containerColor = RoyalEmeraldSurface,
                        labelColor = ChampagneMuted,
                        iconColor = ChampagneMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedTab == 1,
                        borderColor = GoldHairline,
                        selectedBorderColor = GoldBright
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("prayer_tab_qibla")
                )
            }

            if (selectedTab == 0) {
                val previewBannerPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_sunset_mosque_banner_1798798409107)
                } else {
                    null
                }
                val nextPrayerEntry = remember(schedule) {
                    schedule.prayers.firstOrNull { it.isNext } ?: schedule.nextPrayer
                }
                val nextTitleText = if (nextPrayerEntry.id.equals("sunrise", ignoreCase = true)) {
                    nextPrayerEntry.nameAr
                } else {
                    "صلاة ${nextPrayerEntry.nameAr}"
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 2. Large Next Prayer Hero Card with Sunset Mosque Photo
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(204.dp)
                                .testTag("prayer_hero_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = RoyalEmeraldSurface),
                            border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.65f))
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = R.drawable.img_sunset_mosque_banner_1798798409107,
                                    contentDescription = "مسجد وقت الغروب",
                                    placeholder = previewBannerPainter,
                                    error = previewBannerPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Rich dusk-emerald gradient scrim for sharp text contrast
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    RoyalEmeraldDeep.copy(alpha = 0.55f),
                                                    RoyalEmeraldDeep.copy(alpha = 0.38f),
                                                    RoyalEmeraldDeep.copy(alpha = 0.88f)
                                                )
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    RoyalEmeraldDeep.copy(alpha = 0.72f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 20.dp, vertical = 18.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Top: Dynamic next prayer name + "القادمة بعد" + live 1-second countdown
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = nextTitleText,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.testTag("prayer_hero_name")
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "القادمة بعد",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = ChampagneMuted,
                                                fontWeight = FontWeight.Medium
                                            )
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                LivePrayerCountdownText(
                                                    targetTimeMillis = nextPrayerEntry.timeMillis,
                                                    nowMillisFlow = nowMillisFlow,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GoldBright,
                                                    useLatinDigits = true,
                                                    onReachedZero = onPrayerRollover,
                                                    modifier = Modifier.testTag("prayer_live_countdown")
                                                )
                                            }
                                        }
                                    }

                                    // Bottom: High-contrast gold badge showing dynamic next prayer name + its real time
                                    val formattedNextTime = PrayerTimeCalculator.formatTime12En(nextPrayerEntry.timeMillis, tz)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = GoldBright,
                                            border = BorderStroke(1.2.dp, CreamGoldText.copy(alpha = 0.7f)),
                                            shadowElevation = 4.dp,
                                            modifier = Modifier.testTag("prayer_hero_next_badge")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = nextPrayerEntry.nameAr,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = GoldButtonDarkText,
                                                    maxLines = 1,
                                                    modifier = Modifier.testTag("prayer_hero_badge_name")
                                                )
                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                    Text(
                                                        text = formattedNextTime,
                                                        style = MaterialTheme.typography.titleLarge.copy(
                                                            fontFeatureSettings = "tnum"
                                                        ),
                                                        fontSize = 22.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = GoldButtonDarkText,
                                                        maxLines = 1,
                                                        modifier = Modifier.testTag("prayer_hero_time")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Section Header: "مواقيت الصلاة" (right/start) & "عرض الكل" (left/end)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "مواقيت الصلاة",
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (showAllDetails) "إخفاء التفاصيل" else "عرض الكل",
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GoldBright,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showAllDetails = !showAllDetails }
                                    .padding(horizontal = 10.dp, vertical = 12.dp)
                                    .testTag("prayer_show_all_button")
                            )
                        }
                    }

                    // 4 & 5. Individual Prayer Rows in Dark Rounded Cards (next prayer highlighted with gold border & badge)
                    items(schedule.prayers, key = { it.id }) { prayer ->
                        val isObligatory = AdhanSequence.isObligatoryPrayer(prayer.id)
                        val isThisPrayerPlaying = adhanState.isActive && adhanState.prayerId.equals(prayer.id, ignoreCase = true)
                        val isHighlighted = prayer.isNext || isThisPrayerPlaying
                        val rowIcon = prayerIconForId(prayer.id)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prayer_row_${prayer.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isHighlighted) {
                                    RoyalEmeraldCardElevated
                                } else {
                                    RoyalEmeraldSurface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isHighlighted) 1.6.dp else 1.dp,
                                color = if (isHighlighted) GoldBright else GoldPrimary.copy(alpha = 0.16f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = 16.dp,
                                        end = if (isObligatory) 6.dp else 18.dp,
                                        top = if (isObligatory) 6.dp else 14.dp,
                                        bottom = if (isObligatory) 6.dp else 14.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Start (right in RTL): small golden icon + prayer name + القادمة badge
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(GoldGlowFill),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = rowIcon,
                                            contentDescription = null,
                                            tint = if (isHighlighted) GoldBright else GoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = prayer.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontSize = 17.sp,
                                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isHighlighted) CreamGoldText else Color.White
                                    )
                                    if (prayer.isNext) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GoldBright
                                        ) {
                                            Text(
                                                text = "القادمة",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldButtonDarkText,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                // End (left in RTL): clear AM/PM time + subtle Adhan play/stop control
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        Text(
                                            text = PrayerTimeCalculator.formatTime12En(prayer.timeMillis, tz),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isHighlighted) GoldBright else TextOnDarkMuted
                                        )
                                    }
                                    if (isObligatory) {
                                        IconButton(
                                            onClick = {
                                                if (isThisPrayerPlaying) {
                                                    context.startService(AdhanPlaybackService.stopIntent(context))
                                                } else {
                                                    ContextCompat.startForegroundService(
                                                        context,
                                                        AdhanPlaybackService.startIntent(context, prayer.id)
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("prayer_play_adhan_${prayer.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isThisPrayerPlaying) {
                                                            MaterialTheme.colorScheme.error
                                                        } else {
                                                            GoldGlowFill
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isThisPrayerPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                    contentDescription = if (isThisPrayerPlaying) "إيقاف أذان ${prayer.nameAr}" else "تشغيل أذان ${prayer.nameAr}",
                                                    tint = if (isThisPrayerPlaying) Color.White else GoldBright,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showAllDetails) {

                    // Adhan Notifications Toggle + Exact 3-stage Test/Stop Controls
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (prefs.prayerNotificationsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                            contentDescription = null,
                                            tint = if (prefs.prayerNotificationsEnabled) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Column {
                                            Text(
                                                text = "الأذان الكامل عند كل صلاة",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "الأذان الكامل ثم دعاء ما بعد الأذان بصوت بشري حقيقي (بدون صوت آلي)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = prefs.prayerNotificationsEnabled,
                                        onCheckedChange = { enable ->
                                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                ContextCompat.checkSelfPermission(
                                                    context, Manifest.permission.POST_NOTIFICATIONS
                                                ) != PackageManager.PERMISSION_GRANTED
                                            ) {
                                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                onTogglePrayerNotifications(enable)
                                            }
                                        },
                                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldDeep, checkedThumbColor = GoldBright),
                                        modifier = Modifier.testTag("prayer_notif_switch")
                                    )
                                }

                                if (prefs.prayerNotificationsEnabled && !canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    OutlinedButton(
                                        onClick = {
                                            val settingsIntent = Intent(
                                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                Uri.parse("package:${context.packageName}")
                                            )
                                            runCatching { context.startActivity(settingsIntent) }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, GoldPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("prayer_exact_alarm_button")
                                    ) {
                                        Text(
                                            text = "تفعيل التنبيه الدقيق في موعد الأذان",
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (adhanState.isActive) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldDeep,
                                        border = BorderStroke(1.dp, GoldPrimary),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "جاري الآن: ${adhanState.stageLabelAr}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GoldBright,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            context.startService(AdhanPlaybackService.stopIntent(context))
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("prayer_stop_adhan_button")
                                    ) {
                                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text("إيقاف الأذان", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    val testPrayerId = schedule.nextPrayer.id
                                        .takeIf { AdhanSequence.isObligatoryPrayer(it) } ?: "fajr"
                                    val testPrayerName = AdhanSequence.prayerNameAr(testPrayerId)
                                    OutlinedButton(
                                        onClick = {
                                            ContextCompat.startForegroundService(
                                                context,
                                                AdhanPlaybackService.startIntent(context, testPrayerId)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.8f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("prayer_test_adhan_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text(
                                            text = "تجربة الأذان الكامل ($testPrayerName)",
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                PreAdhanAlertSection(
                                    minutesBefore = prefs.preAdhanMinutesBefore,
                                    nextPrayerId = schedule.nextPrayer.id,
                                    onSelectMinutes = onSelectPreAdhanMinutes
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
                        var showOffsets by remember { mutableStateOf(false) }
                        val offsets = prefs.prayerManualAdjustments()
                        val hasAnyOffset = offsets.values.any { it != 0 }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (hasAnyOffset) GoldPrimary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showOffsets = !showOffsets }
                                        .padding(vertical = 4.dp)
                                        .testTag("prayer_manual_offsets_toggle"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = GoldPrimary)
                                        Column {
                                            Text(
                                                text = "تعديل يدوي بالدقائق",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (hasAnyOffset) "تعديلات مخصصة مفعّلة لمطابقة مسجدك" else "اضبط كل صلاة (-٦٠ إلى +٦٠ دقيقة)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (showOffsets) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (showOffsets) "إخفاء" else "عرض",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (showOffsets) {
                                    listOf(
                                        "fajr" to "الفجر",
                                        "dhuhr" to "الظهر",
                                        "asr" to "العصر",
                                        "maghrib" to "المغرب",
                                        "isha" to "العشاء"
                                    ).forEach { (id, label) ->
                                        val value = offsets[id] ?: 0
                                        val valueText = when {
                                            value > 0 -> "+${ArabicNormalizer.toArabicDigits(value)} د"
                                            value < 0 -> "-${ArabicNormalizer.toArabicDigits(-value)} د"
                                            else -> "٠ د"
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                IconButton(
                                                    onClick = { onAdjustPrayerOffset(id, (value - 1).coerceIn(-60, 60)) },
                                                    modifier = Modifier.testTag("prayer_offset_minus_$id")
                                                ) {
                                                    Icon(Icons.Rounded.Remove, contentDescription = "إنقاص دقيقة لـ $label", tint = GoldPrimary)
                                                }
                                                Text(
                                                    text = valueText,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (value != 0) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.widthIn(min = 52.dp)
                                                )
                                                IconButton(
                                                    onClick = { onAdjustPrayerOffset(id, (value + 1).coerceIn(-60, 60)) },
                                                    modifier = Modifier.testTag("prayer_offset_plus_$id")
                                                ) {
                                                    Icon(Icons.Rounded.Add, contentDescription = "زيادة دقيقة لـ $label", tint = GoldPrimary)
                                                }
                                            }
                                        }
                                    }
                                    if (hasAnyOffset) {
                                        OutlinedButton(
                                            onClick = onResetPrayerOffsets,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("prayer_offset_reset")
                                        ) {
                                            Text("إعادة جميع التعديلات للصفر")
                                        }
                                    }
                                }
                            }
                        }
                    }

                        item {
                            AlarmPermissionsGuideCard(
                                title = "ضمان الأذان في الخلفية"
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            } else {
                // Qibla Compass Tab
                QiblaCompassView(
                    qiblaBearing = schedule.qiblaBearingDegrees,
                    distanceKm = schedule.distanceToKaabaKm,
                    cityName = prefs.cityNameAr,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (showCityPicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val initialCountryTab = when (prefs.countryNameAr) {
            "السعودية" -> 1
            "الإمارات" -> 2
            "مصر" -> 0
            else -> 3
        }
        var countryTab by remember { mutableIntStateOf(initialCountryTab) }
        var searchCityQuery by remember { mutableStateOf("") }

        val displayedCities = remember(countryTab, searchCityQuery) {
            val baseList = when (countryTab) {
                0 -> CitiesData.egyptGovernorates
                1 -> CitiesData.saudiCities
                2 -> CitiesData.uaeEmirates
                else -> CitiesData.otherCities
            }
            val q = ArabicNormalizer.normalize(searchCityQuery)
            if (q.isEmpty()) baseList
            else CitiesData.presets.filter {
                ArabicNormalizer.normalize(it.nameAr).contains(q) ||
                    ArabicNormalizer.normalize(it.countryAr).contains(q)
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showCityPicker = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختر المحافظة أو المدينة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = searchCityQuery,
                    onValueChange = { searchCityQuery = it },
                    placeholder = { Text("ابحث عن محافظة أو مدينة…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchCityQuery.isNotEmpty()) {
                            IconButton(onClick = { searchCityQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (searchCityQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            0 to "مصر (٢٧)",
                            1 to "السعودية (${ArabicNormalizer.toArabicDigits(CitiesData.saudiCities.size)})",
                            2 to "الإمارات (٧)",
                            3 to "مدن أخرى"
                        ).forEach { (idx, lbl) ->
                            FilterChip(
                                selected = countryTab == idx,
                                onClick = { countryTab = idx },
                                label = { Text(lbl) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("city_country_tab_$idx")
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(displayedCities, key = { "${it.nameAr}_${it.countryAr}" }) { city ->
                        val isCurrent = city.nameAr == prefs.cityNameAr && city.countryAr == prefs.countryNameAr
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    locationMessage = "تم حفظ موقعك: ${city.nameAr}، ${city.countryAr}"
                                    showCityPicker = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ),
                            border = if (isCurrent) BorderStroke(1.dp, GoldPrimary) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = city.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = "${city.countryAr} • ${city.defaultMethod.labelAr.substringBefore(" (")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isCurrent) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = "الموقع الحالي", tint = GoldPrimary)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun QiblaCompassView(
    qiblaBearing: Double,
    distanceKm: Double,
    cityName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationVector == null && (accel == null || mag == null)) {
            hasSensor = false
            return@DisposableEffect onDispose {}
        }

        val lastAccel = FloatArray(3)
        val lastMag = FloatArray(3)
        var hasAccel = false
        var hasMag = false
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val gotMatrix = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastAccel, 0, 3)
                        hasAccel = true
                        if (hasMag) SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag) else false
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, lastMag, 0, 3)
                        hasMag = true
                        if (hasAccel) SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMag) else false
                    }
                    else -> false
                }
                if (!gotMatrix) return

                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: AndroidSurface.ROTATION_0
                val (axisX, axisY) = when (rotation) {
                    AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientation)
                val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                // Smooth circular low-pass filter with deadband to avoid unnecessary recompositions
                var delta = deg - azimuth
                if (delta > 180f) delta -= 360f
                if (delta < -180f) delta += 360f
                if (abs(delta) > 0.4f) {
                    azimuth = (azimuth + delta * 0.2f + 360f) % 360f
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotationVector != null) {
            sensorManager.registerListener(listener, rotationVector, SensorManager.SENSOR_DELAY_UI)
        } else {
            accel?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            mag?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose { sensorManager.unregisterListener(listener) }
    }

    val diffRaw = ((qiblaBearing - azimuth + 540.0) % 360.0) - 180.0
    val aligned = abs(diffRaw) <= 6.0
    val animatedDialRotation by animateFloatAsState(targetValue = -azimuth, label = "dial_rot")
    val animatedQiblaNeedle by animateFloatAsState(targetValue = (qiblaBearing - azimuth).toFloat(), label = "qibla_rot")

    Column(
        modifier = modifier.padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (aligned && hasSensor) EmeraldDeep else MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, GoldPrimary)
        ) {
            Text(
                text = when {
                    !hasSensor -> "البوصلة غير مدعومة في هذا الجهاز • زاوية القبلة من الشمال: ${ArabicNormalizer.toArabicDigits(qiblaBearing.toInt())}°"
                    aligned -> "أنت الآن متجه نحو القبلة الشريفة"
                    else -> "أدر الهاتف حتى يشير السهم الذهبي للأعلى"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (aligned && hasSensor) GoldBright else MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                textAlign = TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .size(280.dp)
                .testTag("qibla_compass_canvas"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val radius = size.minDimension / 2f - 10.dp.toPx()

                // Deep emerald base disc
                drawCircle(
                    brush = Brush.radialGradient(listOf(EmeraldMid, EmeraldDeep, EmeraldDarkBg)),
                    radius = radius
                )
                drawCircle(
                    color = if (aligned && hasSensor) Color(0xFF4CAF50) else GoldPrimary,
                    radius = radius,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Rotating compass ticks
                rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                    for (deg in 0 until 360 step 15) {
                        val isCardinal = deg % 90 == 0
                        val rad = (deg - 90) * PI / 180.0
                        val inner = radius - if (isCardinal) 20.dp.toPx() else 10.dp.toPx()
                        val outer = radius - 4.dp.toPx()
                        drawLine(
                            color = if (deg == 0) Color(0xFFE53935) else GoldPrimary.copy(alpha = if (isCardinal) 0.9f else 0.4f),
                            start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                            end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                            strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Gold Qibla Needle pointing toward Kaaba
                rotate(degrees = animatedQiblaNeedle, pivot = Offset(cx, cy)) {
                    val needlePath = Path().apply {
                        moveTo(cx, cy - radius + 28.dp.toPx())
                        lineTo(cx - 14.dp.toPx(), cy)
                        lineTo(cx, cy - 12.dp.toPx())
                        lineTo(cx + 14.dp.toPx(), cy)
                        close()
                    }
                    drawPath(path = needlePath, color = GoldBright)

                    // Kaaba golden square emblem at tip
                    drawRect(
                        color = Color(0xFF1A1A1A),
                        topLeft = Offset(cx - 9.dp.toPx(), cy - radius + 12.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx())
                    )
                    drawRect(
                        color = GoldBright,
                        topLeft = Offset(cx - 9.dp.toPx(), cy - radius + 12.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }

                // Center pivot
                drawCircle(color = GoldPrimary, radius = 9.dp.toPx())
                drawCircle(color = EmeraldDeep, radius = 4.dp.toPx())
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("المدينة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(cityName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("زاوية القبلة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${ArabicNormalizer.toArabicDigits(qiblaBearing.toInt())}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("المسافة للكعبة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${ArabicNormalizer.toArabicDigits(distanceKm.toInt())} كم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (!hasSensor) {
            Text(
                text = "لا يتوفر حساس البوصلة المغناطيسية على هذا الجهاز، لكن يمكنك الاعتماد على زاوية القبلة أعلاه من اتجاه الشمال الجغرافي.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

private fun prayerIconForId(id: String): androidx.compose.ui.graphics.vector.ImageVector =
    when (id.lowercase()) {
        "fajr" -> Icons.Rounded.Bedtime
        "sunrise" -> Icons.Rounded.WbTwilight
        "dhuhr" -> Icons.Rounded.WbSunny
        "asr" -> Icons.Rounded.Brightness6
        "maghrib" -> Icons.Rounded.WbTwilight
        "isha" -> Icons.Rounded.DarkMode
        else -> Icons.Rounded.Schedule
    }

@SuppressLint("MissingPermission")
private suspend fun fetchCurrentOrLastLocation(context: Context): Pair<Double, Double>? {
    val lm = runCatching { context.getSystemService(Context.LOCATION_SERVICE) as LocationManager }.getOrNull()
        ?: return null

    // 1. Check cached last known location if reasonably fresh (< 15 minutes)
    val lastGps = runCatching { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) }.getOrNull()
    val lastNet = runCatching { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }.getOrNull()
    val newestCached = when {
        lastGps != null && lastNet != null -> if (lastGps.time >= lastNet.time) lastGps else lastNet
        lastGps != null -> lastGps
        else -> lastNet
    }
    val fifteenMinutesMs = 15 * 60 * 1000L
    if (newestCached != null && (System.currentTimeMillis() - newestCached.time) < fifteenMinutesMs) {
        return newestCached.latitude to newestCached.longitude
    }

    // 2. Request a real fresh location fix with a strict 10-second timeout so the app never freezes
    val provider = when {
        runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) -> LocationManager.NETWORK_PROVIDER
        runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) -> LocationManager.GPS_PROVIDER
        else -> return newestCached?.let { it.latitude to it.longitude }
    }

    val fresh: Location? = withTimeoutOrNull(10_000L) {
        suspendCancellableCoroutine { cont ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val cancelSignal = CancellationSignal()
                cont.invokeOnCancellation { cancelSignal.cancel() }
                try {
                    lm.getCurrentLocation(
                        provider,
                        cancelSignal,
                        ContextCompat.getMainExecutor(context)
                    ) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        if (cont.isActive) cont.resume(location)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                try {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }

    // 3. Fall back gracefully to any cached location if fresh request timed out
    val chosen = fresh ?: newestCached
    return chosen?.let { it.latitude to it.longitude }
}

