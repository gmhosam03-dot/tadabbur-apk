package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Hd
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import com.example.audio.AudioVolumeHelper
import com.example.audio.PlaybackSharedState
import com.example.data.staticdata.EducationData
import com.example.data.staticdata.EducationStep
import com.example.data.staticdata.EducationTopic
import com.example.data.staticdata.EducationVideoLesson
import com.example.domain.ArabicNormalizer
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldButtonDarkText
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.delay

private enum class VideoQualityMode(val labelAr: String) {
    AUTO("تلقائي"),
    HD("HD"),
    SD("SD")
}

private fun isFastConnection(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return true
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return false
        val bandwidthKbps = caps.linkDownstreamBandwidthKbps
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
            bandwidthKbps <= 0 || bandwidthKbps >= 2500
        } else {
            bandwidthKbps >= 4000
        }
    }.getOrDefault(false)
}

private fun topicIcon(id: String): ImageVector = when (id) {
    "prayer" -> Icons.Rounded.School
    "wudu" -> Icons.Rounded.WaterDrop
    "zakat" -> Icons.Rounded.Savings
    "sadaqah" -> Icons.Rounded.VolunteerActivism
    "fasting" -> Icons.Rounded.NightsStay
    else -> Icons.Rounded.MenuBook
}

@Composable
fun EducationHubScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val topics = remember { EducationData.topics }
    var selectedTopicId by remember { mutableStateOf(topics.first().id) }
    val topic = remember(selectedTopicId) { topics.first { it.id == selectedTopicId } }

    var selectedLessonIndex by remember(topic.id) { mutableIntStateOf(0) }
    val safeLessonIndex = selectedLessonIndex.coerceIn(0, topic.lessons.lastIndex)
    val activeLesson = topic.lessons[safeLessonIndex]

    var isVideoRequested by remember(activeLesson.id) { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            onBack()
        }
    }

    // Manage landscape orientation & immersive bars when fullscreen video is active
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(isFullscreen) {
        val activity = context as? Activity
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (isFullscreen && activity != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (isFullscreen && activity != null) {
                activity.requestedOrientation = originalOrientation
                val controller = WindowCompat.getInsetsController(activity.window, view)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Stop any running Quran recitation when watching a video lesson
    LaunchedEffect(isVideoRequested) {
        if (isVideoRequested) {
            PlaybackSharedState.requestPauseForAdhan()
        }
    }

    // If user entered fullscreen, render video player full-bleed inside the app
    if (isFullscreen && isVideoRequested) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AdaptiveVideoPlayerCard(
                lesson = activeLesson,
                posterResId = topic.imageResId,
                isFullscreen = true,
                onToggleFullscreen = { isFullscreen = false },
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("education_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            "التعليم",
                            fontFamily = AmiriFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "شرح مصوّر بدون نت + فيديوهات حقيقية داخل التطبيق",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 5 Category Selector Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    topics.forEach { item ->
                        val selected = item.id == topic.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selectedTopicId != item.id) {
                                    isVideoRequested = false
                                    isFullscreen = false
                                    selectedTopicId = item.id
                                }
                            },
                            label = {
                                Text(
                                    item.shortTitleAr,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    topicIcon(item.id),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = GoldButtonDarkText,
                                selectedLeadingIconColor = GoldButtonDarkText
                            ),
                            modifier = Modifier.testTag("education_topic_${item.id}")
                        )
                    }
                }
            }

            // Topic Hero Illustration + Embedded Video Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (isVideoRequested) {
                            AdaptiveVideoPlayerCard(
                                lesson = activeLesson,
                                posterResId = topic.imageResId,
                                isFullscreen = false,
                                onToggleFullscreen = { isFullscreen = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            )
                        } else {
                            // Offline bundled illustration with crisp play CTA overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                                    .clickable { isVideoRequested = true }
                                    .testTag("education_play_video_hero")
                            ) {
                                val heroRequest = remember(context, topic.imageResId) {
                                    ImageRequest.Builder(context)
                                        .data(topic.imageResId)
                                        .size(960, 540)
                                        .precision(Precision.INEXACT)
                                        .crossfade(false)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.DISABLED)
                                        .build()
                                }
                                val previewPainter = if (LocalInspectionMode.current) {
                                    painterResource(topic.imageResId)
                                } else null
                                AsyncImage(
                                    model = heroRequest,
                                    contentDescription = topic.titleAr,
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Black.copy(alpha = 0.12f),
                                                    EmeraldDeep.copy(alpha = 0.72f)
                                                )
                                            )
                                        )
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldPrimary.copy(alpha = 0.94f),
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.PlayArrow,
                                            contentDescription = "تشغيل الدرس المرئي",
                                            tint = GoldButtonDarkText,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Text(
                                            "شاهد الشرح بالفيديو",
                                            color = GoldButtonDarkText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        activeLesson.durationAr,
                                        color = GoldBright,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Topic title + summary + lesson switcher
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                topic.titleAr,
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                topic.summaryAr,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (topic.lessons.size > 1) {
                                Text(
                                    "الدروس المرئية (صوت معلمين حقيقيين):",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    topic.lessons.forEachIndexed { idx, lesson ->
                                        val isCurrent = idx == safeLessonIndex
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isCurrent) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            },
                                            border = if (isCurrent) BorderStroke(1.dp, GoldPrimary) else null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    selectedLessonIndex = idx
                                                    isVideoRequested = true
                                                }
                                                .testTag("education_lesson_${lesson.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.PlayCircle,
                                                    contentDescription = null,
                                                    tint = if (isCurrent) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        lesson.titleAr,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        "${lesson.speakerAr} • ${lesson.durationAr}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayCircle,
                                        contentDescription = null,
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "${activeLesson.titleAr} • ${activeLesson.speakerAr} (${activeLesson.durationAr})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Title for Offline Written Steps
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "الشرح المكتوب خطوة بخطوة (يعمل بدون إنترنت)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            items(topic.steps, key = { "${topic.id}_${it.number}" }) { step ->
                EducationStepCard(step = step)
            }

            // Closing Tip Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "فائدة مهمة",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GoldBright
                            )
                            Text(
                                topic.noteAr,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 24.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun EducationStepCard(step: EducationStep) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    ArabicNormalizer.toArabicDigits(step.number),
                    color = GoldButtonDarkText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    step.titleAr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    step.detailAr,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 25.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun AdaptiveVideoPlayerCard(
    lesson: EducationVideoLesson,
    posterResId: Int,
    isFullscreen: Boolean,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val masterVolume by AudioVolumeHelper.volume.collectAsStateWithLifecycle()

    var qualityMode by remember { mutableStateOf(VideoQualityMode.AUTO) }
    var useHdStream by remember(lesson.id, qualityMode) {
        mutableStateOf(
            when (qualityMode) {
                VideoQualityMode.HD -> true
                VideoQualityMode.SD -> false
                VideoQualityMode.AUTO -> isFastConnection(context)
            }
        )
    }
    var isBuffering by remember(lesson.id) { mutableStateOf(true) }
    var hasError by remember(lesson.id, useHdStream) { mutableStateOf(false) }
    var isPlayingNow by remember { mutableStateOf(false) }
    var savedPositionMs by remember(lesson.id) { mutableLongStateOf(0L) }
    var autoDowngraded by remember(lesson.id) { mutableStateOf(false) }
    var stallCount by remember(lesson.id, useHdStream) { mutableIntStateOf(0) }
    var retryCounter by remember(lesson.id) { mutableIntStateOf(0) }

    val activeUrl = if (useHdStream) lesson.hdUrl else lesson.sdUrl

    val exoPlayer = remember(context) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(20_000)
            .setUserAgent("TadabborApp/1.0 (Android)")
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                15_000, // minBufferMs
                60_000, // maxBufferMs
                1_500,  // bufferForPlaybackMs (fast start)
                3_000   // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(ProgressiveMediaSource.Factory(httpFactory))
            .setAudioAttributes(attrs, true)
            .build()
    }

    // Bind live Master Volume Slider + hardware LoudnessEnhancer to the video audio
    val enhancerHolder = remember { arrayOfNulls<android.media.audiofx.LoudnessEnhancer>(1) }
    LaunchedEffect(masterVolume, exoPlayer) {
        val gain = AudioVolumeHelper.computePlayerGain(masterVolume)
        exoPlayer.volume = gain
        val extraMb = AudioVolumeHelper.computeExtraGainMb(masterVolume)
        if (extraMb > 0) {
            if (enhancerHolder[0] == null) {
                enhancerHolder[0] = AudioVolumeHelper.createEnhancer(exoPlayer.audioSessionId, extraMb)
            } else {
                AudioVolumeHelper.updateEnhancer(enhancerHolder[0], masterVolume)
            }
        } else {
            AudioVolumeHelper.updateEnhancer(enhancerHolder[0], 0f)
        }
    }

    // Load or switch stream while preserving playback position
    LaunchedEffect(activeUrl, retryCounter) {
        hasError = false
        isBuffering = true
        val startPos = if (exoPlayer.currentPosition > 0L) exoPlayer.currentPosition else savedPositionMs
        val mediaItem = MediaItem.fromUri(Uri.parse(activeUrl))
        exoPlayer.setMediaItem(mediaItem, startPos)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Auto-downgrade HD -> SD if buffering stalls repeatedly on slow networks
    LaunchedEffect(isBuffering, useHdStream, qualityMode) {
        if (isBuffering && useHdStream && qualityMode == VideoQualityMode.AUTO && !hasError) {
            delay(7_000)
            if (isBuffering && useHdStream && qualityMode == VideoQualityMode.AUTO) {
                stallCount += 1
                if (stallCount >= 1) {
                    savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    autoDowngraded = true
                    useHdStream = false
                }
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    hasError = false
                    // Re-sync enhancer once audio session is definitely initialized
                    val extraMb = AudioVolumeHelper.computeExtraGainMb(AudioVolumeHelper.currentVolume())
                    if (extraMb > 0 && enhancerHolder[0] == null) {
                        enhancerHolder[0] = AudioVolumeHelper.createEnhancer(exoPlayer.audioSessionId, extraMb)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isPlayingNow = isPlaying
                com.example.audio.VideoPlaybackTracker.isPlaying = isPlaying
                if (isPlaying) {
                    PlaybackSharedState.requestPauseForAdhan()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                if (useHdStream && qualityMode == VideoQualityMode.AUTO) {
                    // Seamless automatic fallback to SD
                    autoDowngraded = true
                    useHdStream = false
                } else {
                    isBuffering = false
                    hasError = true
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            com.example.audio.VideoPlaybackTracker.isPlaying = false
            exoPlayer.removeListener(listener)
            AudioVolumeHelper.releaseEnhancer(enhancerHolder[0])
            enhancerHolder[0] = null
            exoPlayer.release()
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    keepScreenOn = true
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setFullscreenButtonClickListener {
                        onToggleFullscreen()
                    }
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) view.player = exoPlayer
                view.keepScreenOn = isPlayingNow
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top overlay controls: Quality selector + Fullscreen toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            qualityMode = when (qualityMode) {
                                VideoQualityMode.AUTO -> VideoQualityMode.HD
                                VideoQualityMode.HD -> VideoQualityMode.SD
                                VideoQualityMode.SD -> VideoQualityMode.AUTO
                            }
                            autoDowngraded = false
                        }
                        .testTag("education_quality_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Hd,
                            contentDescription = "تبديل جودة الفيديو",
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        val activeLabel = if (useHdStream) "HD" else "SD"
                        Text(
                            if (qualityMode == VideoQualityMode.AUTO) "تلقائي ($activeLabel)" else activeLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (autoDowngraded) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.85f)
                    ) {
                        Text(
                            "خُفّضت الجودة لعدم التقطيع",
                            color = GoldButtonDarkText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.testTag("education_fullscreen_button")
            ) {
                Icon(
                    if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                    contentDescription = if (isFullscreen) "إنهاء ملء الشاشة" else "ملء الشاشة",
                    tint = Color.White
                )
            }
        }

        // Lightweight buffering indicator
        if (isBuffering && !hasError) {
            CircularProgressIndicator(
                color = GoldBright,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
            )
        }

        // Graceful offline/error state while offline written steps remain readable below
        if (hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EmeraldDeep.copy(alpha = 0.92f))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(34.dp)
                    )
                    Text(
                        "تعذّر تشغيل الفيديو حاليًا",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "تأكد من اتصال الإنترنت، أو تابع الشرح المصوّر خطوة بخطوة بالأسفل بدون نت.",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { retryCounter += 1 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = GoldButtonDarkText
                        ),
                        modifier = Modifier.testTag("education_retry_video_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
