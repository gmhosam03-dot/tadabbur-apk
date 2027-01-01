package com.example.audio

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheKeyFactory
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * Shared persistent disk cache (500 MB LRU) for Quran audio recitations.
 * Keeps listened and prefetched ayahs/surahs on disk so playback is instantaneous,
 * gapless, and makes ZERO network requests for already-cached audio.
 */
@OptIn(UnstableApi::class)
object QuranAudioCache {
    private const val MAX_CACHE_BYTES = 500L * 1024L * 1024L
    private const val CACHE_DIR_NAME = "quran_audio_cache"

    @Volatile
    private var simpleCache: SimpleCache? = null

    fun getCache(context: Context): SimpleCache {
        return simpleCache ?: synchronized(this) {
            simpleCache ?: run {
                val appContext = context.applicationContext
                val cacheDir = File(appContext.cacheDir, CACHE_DIR_NAME)
                val evictor = LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES)
                val dbProvider = StandaloneDatabaseProvider(appContext)
                SimpleCache(cacheDir, evictor, dbProvider).also { simpleCache = it }
            }
        }
    }

    fun buildDataSourceFactory(context: Context): CacheDataSource.Factory {
        val cache = getCache(context)
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("TadabborApp/1.2 (Android)")
            .setConnectTimeoutMs(12_000)
            .setReadTimeoutMs(20_000)
            .setAllowCrossProtocolRedirects(true)

        val appContext = context.applicationContext
        val upstreamFactory = DefaultDataSource.Factory(appContext, httpFactory)

        val sinkFactory = CacheDataSink.Factory()
            .setCache(cache)
            .setFragmentSize(CacheDataSink.DEFAULT_FRAGMENT_SIZE)

        return CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setCacheWriteDataSinkFactory(sinkFactory)
            .setCacheKeyFactory(CacheKeyFactory.DEFAULT)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    fun isUrlCached(context: Context, url: String): Boolean {
        return try {
            val cache = getCache(context)
            cache.getCachedSpans(url).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Returns true ONLY when the entire file length is known and completely stored in SimpleCache,
     * so we avoid issuing unnecessary network requests for finished ayahs while still finishing partial ones.
     */
    fun isUrlFullyCached(context: Context, url: String): Boolean {
        return try {
            val cache = getCache(context)
            val contentLength = ContentMetadata.getContentLength(cache.getContentMetadata(url))
            if (contentLength <= 0L) return false
            val cachedBytes = cache.getCachedBytes(url, 0L, contentLength)
            cachedBytes >= contentLength
        } catch (_: Exception) {
            false
        }
    }

    fun isUrlPartiallyCached(context: Context, url: String): Boolean {
        return try {
            val cache = getCache(context)
            cache.getCachedBytes(url, 0L, C.LENGTH_UNSET.toLong()) > 0L
        } catch (_: Exception) {
            false
        }
    }
}
