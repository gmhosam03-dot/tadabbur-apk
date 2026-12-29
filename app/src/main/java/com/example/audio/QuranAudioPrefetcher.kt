package com.example.audio

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.CacheWriter
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Parallel cancelable sliding-window prefetcher that downloads the next upcoming ayahs
 * (or full surahs) into [QuranAudioCache] while playback is active.
 *
 * Key guarantees to eliminate stuttering:
 * 1. Runs 2 parallel daemon workers so short ayahs never starve behind one slow request.
 * 2. Cancels stale in-flight [CacheWriter]s immediately on surah/reciter switch.
 * 3. Never prefetches [excludeUrl] (the currently playing track), avoiding SimpleCache lock contention.
 * 4. Skips already-fully-cached files with ZERO network requests.
 */
@OptIn(UnstableApi::class)
object QuranAudioPrefetcher {
    private const val WORKER_COUNT = 2
    private val workerCounter = AtomicInteger(0)
    private val executor = Executors.newFixedThreadPool(WORKER_COUNT) { runnable ->
        Thread(runnable, "tadabbor-prefetch-${workerCounter.incrementAndGet()}").apply {
            isDaemon = true
            priority = Thread.NORM_PRIORITY - 1
        }
    }

    private data class PrefetchJob(val url: String, val generation: Int)

    private val queue = ConcurrentLinkedQueue<PrefetchJob>()
    private val activeWriters = ConcurrentHashMap<String, CacheWriter>()
    private val inFlightUrls = ConcurrentHashMap.newKeySet<String>()
    private val activeWorkers = AtomicInteger(0)
    private val windowGeneration = AtomicInteger(0)

    /**
     * Replaces the pending prefetch window with [urls], canceling stale downloads from
     * earlier playlists and skipping [excludeUrl] so ExoPlayer never waits on a write lock.
     */
    fun prefetchWindow(context: Context, urls: List<String>, excludeUrl: String? = null) {
        val appContext = context.applicationContext
        val myGen = windowGeneration.incrementAndGet()
        cancelStaleWriters()
        queue.clear()

        val seen = HashSet<String>(urls.size)
        for (u in urls) {
            if (u.isBlank() || u == excludeUrl || !seen.add(u)) continue
            queue.offer(PrefetchJob(url = u, generation = myGen))
        }

        ensureWorkersRunning(appContext)
    }

    fun cancelAll() {
        windowGeneration.incrementAndGet()
        queue.clear()
        cancelStaleWriters()
    }

    private fun cancelStaleWriters() {
        val snapshot = activeWriters.values.toList()
        activeWriters.clear()
        snapshot.forEach { writer ->
            try {
                writer.cancel()
            } catch (_: Exception) {
                // Safe ignore
            }
        }
        inFlightUrls.clear()
    }

    private fun ensureWorkersRunning(appContext: Context) {
        while (activeWorkers.get() < WORKER_COUNT && queue.isNotEmpty()) {
            val current = activeWorkers.get()
            if (current >= WORKER_COUNT) return
            if (activeWorkers.compareAndSet(current, current + 1)) {
                executor.execute { drainLoop(appContext) }
            }
        }
    }

    private fun drainLoop(appContext: Context) {
        try {
            while (true) {
                val job = queue.poll() ?: break
                if (job.generation != windowGeneration.get()) continue
                if (!inFlightUrls.add(job.url)) continue
                try {
                    // Zero network traffic if this file is already completely stored on disk
                    if (QuranAudioCache.isUrlFullyCached(appContext, job.url)) continue
                    if (job.generation != windowGeneration.get()) continue

                    val dataSource = QuranAudioCache.buildDataSourceFactory(appContext).createDataSource()
                    val dataSpec = DataSpec.Builder()
                        .setUri(Uri.parse(job.url))
                        .setKey(job.url)
                        .build()
                    val writer = CacheWriter(dataSource, dataSpec, null, null)
                    activeWriters[job.url] = writer
                    try {
                        writer.cache()
                    } finally {
                        activeWriters.remove(job.url, writer)
                    }
                } catch (_: Exception) {
                    // Non-fatal: move on to the next upcoming item
                } finally {
                    inFlightUrls.remove(job.url)
                }
            }
        } finally {
            activeWorkers.decrementAndGet()
            if (queue.isNotEmpty()) {
                ensureWorkersRunning(appContext)
            }
        }
    }
}
