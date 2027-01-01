package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.audio.AudioVolumeHelper
import com.example.audio.DownloadStatus
import com.example.audio.OfflineMediaManager
import com.example.audio.PlaybackSharedState
import com.example.audio.VideoPlaybackTracker
import com.example.data.local.AppPreferencesState
import com.example.data.staticdata.ProphetVideoEpisode
import com.example.data.staticdata.ProphetVideosData
import com.example.data.staticdata.VideoQualityOption
import com.example.domain.ArabicNormalizer
import com.example.ui.components.AyahNumberBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.delay

private fun isOnCellular(context: android.content.Context): Boolean =
    runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val caps = cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
        !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
            !caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }.getOrDefault(false)

private fun formatTimestampMmSs(positionMs: Long): String {
    val totalSec = (positionMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return ArabicNormalizer.toArabicDigits("%02d:%02d".format(mins, secs))
}

@Composable
fun ProphetVideosListContent(
    searchQuery: String,
    prefs: AppPreferencesState,
    quality: VideoQualityOption,
    onSelectQuality: (VideoQualityOption) -> Unit,
    onOpenEpisode: (ProphetVideoEpisode) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allTasks by OfflineMediaManager.tasks.collectAsStateWithLifecycle()
    val onCellular = remember(context) { isOnCellular(context) }

    val filtered = remember(searchQuery) {
        val q = ArabicNormalizer.normalize(searchQuery.trim())
        if (q.isEmpty()) ProphetVideosData.episodes
        else ProphetVideosData.episodes.filter {
            ArabicNormalizer.normalize(it.prophetNameAr).contains(q) ||
                ArabicNormalizer.normalize(it.titleAr).contains(q)
        }
    }

    val lastEpisode = remember(prefs.lastVideoId) {
        if (prefs.lastVideoId.isBlank()) null
        else ProphetVideosData.episodes.firstOrNull { it.id == prefs.lastVideoId }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quality Selector Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.HighQuality,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                VideoQualityOption.entries.forEach { opt ->
                    FilterChip(
                        selected = quality == opt,
                        onClick = { onSelectQuality(opt) },
                        label = { Text(opt.labelAr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDeep,
                            selectedLabelColor = GoldBright
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("prophet_video_quality_${opt.id}")
                    )
                }
            }
        }

        // Quick Resume Card if user previously watched a video
        if (lastEpisode != null && searchQuery.isBlank()) {
            val savedMs = prefs.videoPositionMs(lastEpisode.id)
            if (savedMs > 5_000L) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prophet_video_resume_banner")
                            .clickable { onOpenEpisode(lastEpisode) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
                        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = EmeraldDeep)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "استكمال المشاهدة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${lastEpisode.titleAr} • عند ${formatTimestampMmSs(savedMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { ep ->
            val dlUrl = ep.resolveUrl(quality, onCellular)
            val dlKey = "prophet_video_${ep.id}"
            val task = allTasks[dlKey] ?: remember(dlKey, allTasks.isEmpty()) {
                OfflineMediaManager.taskState(context, dlKey, "mp4")
            }
            val savedMs = prefs.videoPositionMs(ep.id)
            val sizeMb = ep.resolveSizeMb(quality, onCellular)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prophet_video_card_${ep.id}")
                    .clickable { onOpenEpisode(ep) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    1.dp,
                    if (task.status == DownloadStatus.COMPLETED) Color(0xFF1F9D68).copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AyahNumberBadge(number = ep.order, size = 40.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = ep.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ep.prophetNameAr} • ${ArabicNormalizer.toArabicDigits(sizeMb)} م.ب",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (task.status == DownloadStatus.COMPLETED) {
                                    Surface(shape = RoundedCornerShape(50), color = Color(0xFF1F9D68).copy(alpha = 0.14f)) {
                                        Text(
                                            text = "محمّل بدون نت",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF1F9D68),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (savedMs > 5_000L) {
                                    Surface(shape = RoundedCornerShape(50), color = GoldPrimary.copy(alpha = 0.16f)) {
                                        Text(
                                            text = "من ${formatTimestampMmSs(savedMs)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Resumable Offline Download control
                        when (task.status) {
                            DownloadStatus.DOWNLOADING -> {
                                IconButton(
                                    onClick = { OfflineMediaManager.cancel(context, dlKey, "mp4") },
                                    modifier = Modifier.testTag("prophet_video_dl_cancel_${ep.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (task.totalBytes > 0L) {
                                            CircularProgressIndicator(
                                                progress = { task.progress },
                                                modifier = Modifier.size(28.dp),
                                                strokeWidth = 2.5.dp,
                                                color = GoldPrimary
                                            )
                                        } else {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(28.dp),
                                                strokeWidth = 2.5.dp,
                                                color = GoldPrimary
                                            )
                                        }
                                        Text(
                                            text = if (task.totalBytes > 0L) "${task.progressPercent}%" else "…",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                            }
                            DownloadStatus.COMPLETED -> {
                                IconButton(
                                    onClick = { OfflineMediaManager.delete(context, dlKey, "mp4") },
                                    modifier = Modifier.testTag("prophet_video_dl_delete_${ep.id}")
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف النسخة المحملة",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            else -> {
                                IconButton(
                                    onClick = { OfflineMediaManager.startOrResume(context, dlKey, dlUrl, "mp4") },
                                    modifier = Modifier.testTag("prophet_video_dl_start_${ep.id}")
                                ) {
                                    Icon(
                                        Icons.Rounded.Download,
                                        contentDescription = if (task.downloadedBytes > 0L) "استكمال التحميل" else "تحميل للاستخدام بدون إنترنت",
                                        tint = if (task.status == DownloadStatus.FAILED) MaterialTheme.colorScheme.error else GoldPrimary
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldDeep),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل الحلقة", tint = GoldBright, modifier = Modifier.size(20.dp))
                        }
                    }

                    if (task.status == DownloadStatus.DOWNLOADING && task.totalBytes > 0L) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { task.progress },
                            color = GoldPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    } else if (task.status == DownloadStatus.FAILED && task.errorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = task.errorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun ProphetVideoPlayerScreen(
    episode: ProphetVideoEpisode,
    initialQuality: VideoQualityOption,
    initialPositionMs: Long,
    onSavePosition: (videoId: String, title: String, posMs: Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val masterVolume by AudioVolumeHelper.volume.collectAsStateWithLifecycle()
    val allTasks by OfflineMediaManager.tasks.collectAsStateWithLifecycle()

    var quality by remember { mutableStateOf(initialQuality) }
    var isBuffering by remember(episode.id) { mutableStateOf(true) }
    var hasError by remember(episode.id, quality) { mutableStateOf(false) }
    var retryTick by remember(episode.id) { mutableIntStateOf(0) }
    val onCellular = remember(context) { isOnCellular(context) }

    val dlKey = "prophet_video_${episode.id}"
    val task = allTasks[dlKey] ?: remember(dlKey, allTasks.isEmpty()) {
        OfflineMediaManager.taskState(context, dlKey, "mp4")
    }
    val offlineFile = remember(dlKey, task.status) {
        OfflineMediaManager.localFileIfReady(context, dlKey, "mp4")
    }
    val activeUri = remember(offlineFile, episode, quality, onCellular) {
        offlineFile?.toURI()?.toString() ?: episode.resolveUrl(quality, onCellular)
    }

    val exoPlayer = remember(context) {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(30_000)
            .setUserAgent("TadabborApp/1.3 (Android)")
        val dataSourceFactory = DefaultDataSource.Factory(context.applicationContext, httpFactory)
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 60_000, 1_500, 3_000)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        ExoPlayer.Builder(context)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(ProgressiveMediaSource.Factory(dataSourceFactory))
            .setAudioAttributes(attrs, true)
            .build()
    }

    val enhancerHolder = remember { arrayOfNulls<android.media.audiofx.LoudnessEnhancer>(1) }
    LaunchedEffect(masterVolume, exoPlayer) {
        exoPlayer.volume = AudioVolumeHelper.computePlayerGain(masterVolume)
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

    LaunchedEffect(activeUri, retryTick) {
        hasError = false
        isBuffering = true
        PlaybackSharedState.requestPauseForAdhan()
        val startPos = if (exoPlayer.currentPosition > 0L) exoPlayer.currentPosition else initialPositionMs
        exoPlayer.setMediaItem(MediaItem.fromUri(Uri.parse(activeUri)), startPos.coerceAtLeast(0L))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Periodically save resume position every 3 seconds
    LaunchedEffect(episode.id, exoPlayer) {
        while (true) {
            delay(3_000L)
            val pos = exoPlayer.currentPosition
            if (pos > 3_000L) {
                onSavePosition(episode.id, episode.titleAr, pos)
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    hasError = false
                    val extraMb = AudioVolumeHelper.computeExtraGainMb(AudioVolumeHelper.currentVolume())
                    if (extraMb > 0 && enhancerHolder[0] == null) {
                        enhancerHolder[0] = AudioVolumeHelper.createEnhancer(exoPlayer.audioSessionId, extraMb)
                    }
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                VideoPlaybackTracker.isPlaying = isPlaying
                if (isPlaying) PlaybackSharedState.requestPauseForAdhan()
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                hasError = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            val finalPos = exoPlayer.currentPosition
            if (finalPos > 3_000L) {
                onSavePosition(episode.id, episode.titleAr, finalPos)
            }
            VideoPlaybackTracker.isPlaying = false
            exoPlayer.removeListener(listener)
            AudioVolumeHelper.releaseEnhancer(enhancerHolder[0])
            enhancerHolder[0] = null
            exoPlayer.release()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("prophet_video_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = episode.titleAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${episode.prophetNameAr} • ${episode.speakerAr}" +
                            if (offlineFile != null) " • يعمل بدون نت" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (offlineFile != null) Color(0xFF1F9D68) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Video Player Surface
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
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
                            }
                        },
                        update = { view -> if (view.player !== exoPlayer) view.player = exoPlayer },
                        modifier = Modifier.fillMaxSize()
                    )

                    if (isBuffering && !hasError) {
                        CircularProgressIndicator(
                            color = GoldBright,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    if (hasError) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.8f))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("تعذر تشغيل الفيديو الآن", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { retryTick += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = EmeraldDeep)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Quality Selector
            if (offlineFile == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                    VideoQualityOption.entries.forEach { opt ->
                        FilterChip(
                            selected = quality == opt,
                            onClick = { quality = opt },
                            label = { Text(opt.labelAr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldDeep,
                                selectedLabelColor = GoldBright
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            // Offline Download Action Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val dlUrl = episode.resolveUrl(quality, onCellular)
                    when (task.status) {
                        DownloadStatus.COMPLETED -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = Color(0xFF1F9D68))
                                    Text("محمّل للمشاهدة بدون إنترنت", fontWeight = FontWeight.Bold, color = Color(0xFF1F9D68))
                                }
                                OutlinedButton(
                                    onClick = { OfflineMediaManager.delete(context, dlKey, "mp4") },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("حذف")
                                }
                            }
                        }
                        DownloadStatus.DOWNLOADING -> {
                            Text(
                                text = "جاري التحميل للاستخدام بدون نت… ${ArabicNormalizer.toArabicDigits(task.progressPercent)}٪",
                                fontWeight = FontWeight.Bold,
                                color = GoldPrimary
                            )
                            LinearProgressIndicator(
                                progress = { task.progress },
                                color = GoldPrimary,
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                            )
                            OutlinedButton(
                                onClick = { OfflineMediaManager.cancel(context, dlKey, "mp4") },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("إيقاف مؤقت (يمكن الاستكمال لاحقًا)")
                            }
                        }
                        else -> {
                            Button(
                                onClick = { OfflineMediaManager.startOrResume(context, dlKey, dlUrl, "mp4") },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = EmeraldDeep),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (task.downloadedBytes > 0L) "استكمال التحميل بدون إنترنت"
                                    else "تحميل للاستخدام بدون إنترنت (${ArabicNormalizer.toArabicDigits(episode.resolveSizeMb(quality, onCellular))} م.ب)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
