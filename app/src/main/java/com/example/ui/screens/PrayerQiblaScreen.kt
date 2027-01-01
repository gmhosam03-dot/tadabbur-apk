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
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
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

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (selectedTab == 0) "مواقيت الصلاة" else "اتجاه القبلة",
                fontFamily = AmiriFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = schedule.hijriDateAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Mode Tabs
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("المواقيت") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("prayer_tab_times")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    leadingIcon = { Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("بوصلة القبلة") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("prayer_tab_qibla")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Location Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = GoldPrimary)
                            Column {
                                Text(
                                    text = "${prefs.cityNameAr}${if (prefs.countryNameAr.isNotBlank()) "، ${prefs.countryNameAr}" else ""}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = prefs.calculationMethod.labelAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { showCityPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("prayer_city_button")
                        ) {
                            Text("تغيير الموقع")
                        }
                    }

                    Button(
                        onClick = {
                            if (isLocatingGps) return@Button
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("prayer_gps_button")
                    ) {
                        if (isLocatingGps) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("جاري تحديد موقعك…")
                        } else {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("تحديد المحافظة تلقائيًا (GPS)")
                        }
                    }

                    if (locationMessage != null) {
                        Text(
                            text = locationMessage!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Countdown Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldMid, EmeraldDarkBg)))
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "الصلاة القادمة: ${schedule.nextPrayer.nameAr}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldBright
                                )
                                LivePrayerCountdownText(
                                    targetTimeMillis = schedule.nextPrayer.timeMillis,
                                    nowMillisFlow = nowMillisFlow,
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontSize = 36.sp,
                                    color = Color.White,
                                    onReachedZero = onPrayerRollover
                                )
                                Text(
                                    text = "الساعة ${PrayerTimeCalculator.formatTimeAr(schedule.nextPrayer.timeMillis, tz)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFDCE7E1)
                                )
                            }
                        }
                    }

                    // Individual Prayer Times (with manual Adhan play/stop button per obligatory prayer)
                    items(schedule.prayers, key = { it.id }) { prayer ->
                        val isObligatory = AdhanSequence.isObligatoryPrayer(prayer.id)
                        val isThisPrayerPlaying = adhanState.isActive && adhanState.prayerId.equals(prayer.id, ignoreCase = true)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (prayer.isNext) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (prayer.isNext || isThisPrayerPlaying) 1.5.dp else 1.dp,
                                color = if (prayer.isNext || isThisPrayerPlaying) GoldPrimary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = if (isObligatory) 6.dp else 18.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (prayer.isNext || isThisPrayerPlaying) GoldPrimary else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                    )
                                    Text(
                                        text = prayer.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (prayer.isNext || isThisPrayerPlaying) FontWeight.Bold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (prayer.isNext) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldDeep
                                        ) {
                                            Text(
                                                text = "القادمة",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldBright,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = PrayerTimeCalculator.formatTimeAr(prayer.timeMillis, tz),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (prayer.isNext) EmeraldDeep else MaterialTheme.colorScheme.primary
                                    )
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
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isThisPrayerPlaying) MaterialTheme.colorScheme.error else EmeraldDeep),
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
                    !hasSensor -> "زاوية القبلة من الشمال: ${ArabicNormalizer.toArabicDigits(qiblaBearing.toInt())}°"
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

