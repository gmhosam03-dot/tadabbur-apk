package com.example.audio

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

enum class DownloadStatus {
    IDLE, DOWNLOADING, COMPLETED, FAILED, CANCELLED
}

data class DownloadTaskState(
    val key: String,
    val status: DownloadStatus = DownloadStatus.IDLE,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = -1L,
    val errorMessage: String? = null
) {
    val progress: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100f).toInt().coerceIn(0, 100)
}

/**
 * Resumable offline downloader stored strictly inside app-private storage
 * (`filesDir/offline_media/`) — zero storage permissions needed (Play Store compliant).
 * Supports HTTP `Range` resume, partial `.part` preservation, live progress counter,
 * automatic retry on transient network drops, cancel, and delete.
 */
object OfflineMediaManager {
    private const val DIR_NAME = "offline_media"
    private const val MAX_RETRIES = 3
    private const val BUFFER_BYTES = 16 * 1024

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val jobs = ConcurrentHashMap<String, Job>()

    private val _tasks = MutableStateFlow<Map<String, DownloadTaskState>>(emptyMap())
    val tasks: StateFlow<Map<String, DownloadTaskState>> = _tasks.asStateFlow()

    fun sanitizeKey(rawKey: String): String {
        val cleaned = rawKey.lowercase().replace(Regex("[^a-z0-9._-]"), "_").trim('_')
        val prefix = cleaned.take(48).ifBlank { "media" }
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(rawKey.toByteArray(Charsets.UTF_8))
        val hashHex = digest.take(6).joinToString("") { "%02x".format(it) }
        return "${prefix}_$hashHex"
    }

    private fun baseDir(context: Context): File =
        File(context.applicationContext.filesDir, DIR_NAME).apply { mkdirs() }

    fun targetFile(context: Context, key: String, extension: String = "mp3"): File {
        val ext = extension.trimStart('.').ifBlank { "bin" }
        return File(baseDir(context), "${sanitizeKey(key)}.$ext")
    }

    private fun partFile(context: Context, key: String, extension: String = "mp3"): File {
        val ext = extension.trimStart('.').ifBlank { "bin" }
        return File(baseDir(context), "${sanitizeKey(key)}.$ext.part")
    }

    fun localFileIfReady(context: Context, key: String, extension: String = "mp3"): File? {
        val f = targetFile(context, key, extension)
        return if (f.exists() && f.length() > 1024L) f else null
    }

    fun isDownloaded(context: Context, key: String, extension: String = "mp3"): Boolean =
        localFileIfReady(context, key, extension) != null

    fun taskState(context: Context, key: String, extension: String = "mp3"): DownloadTaskState {
        _tasks.value[key]?.let { return it }
        val ready = localFileIfReady(context, key, extension)
        return if (ready != null) {
            DownloadTaskState(
                key = key,
                status = DownloadStatus.COMPLETED,
                downloadedBytes = ready.length(),
                totalBytes = ready.length()
            )
        } else {
            val part = partFile(context, key, extension)
            DownloadTaskState(
                key = key,
                status = DownloadStatus.IDLE,
                downloadedBytes = if (part.exists()) part.length() else 0L
            )
        }
    }

    fun startOrResume(
        context: Context,
        key: String,
        url: String,
        extension: String = "mp3"
    ) {
        val appCtx = context.applicationContext
        if (jobs[key]?.isActive == true) return

        val ready = localFileIfReady(appCtx, key, extension)
        if (ready != null) {
            updateTask(
                DownloadTaskState(
                    key = key,
                    status = DownloadStatus.COMPLETED,
                    downloadedBytes = ready.length(),
                    totalBytes = ready.length()
                )
            )
            return
        }

        val job = scope.launch {
            val finalFile = targetFile(appCtx, key, extension)
            val partial = partFile(appCtx, key, extension)
            var lastError: String? = null

            for (attempt in 1..MAX_RETRIES) {
                var conn: HttpURLConnection? = null
                try {
                    val existingBytes = if (partial.exists()) partial.length() else 0L
                    updateTask(
                        DownloadTaskState(
                            key = key,
                            status = DownloadStatus.DOWNLOADING,
                            downloadedBytes = existingBytes,
                            totalBytes = -1L
                        )
                    )

                    conn = openConnectionWithRedirects(url, existingBytes)
                    val code = conn.responseCode

                    if (code == 416) {
                        // Already completely downloaded on disk
                        if (partial.exists() && partial.length() > 1024L) {
                            partial.renameTo(finalFile)
                            updateTask(
                                DownloadTaskState(
                                    key = key,
                                    status = DownloadStatus.COMPLETED,
                                    downloadedBytes = finalFile.length(),
                                    totalBytes = finalFile.length()
                                )
                            )
                            return@launch
                        }
                    }

                    if (code !in 200..299 && code != 206) {
                        throw IllegalStateException("HTTP $code")
                    }

                    val append = code == 206 && existingBytes > 0L
                    val startOffset = if (append) existingBytes else 0L
                    val contentRangeTotal = parseContentRangeTotal(conn.getHeaderField("Content-Range"))
                    val contentLength = conn.contentLengthLong
                    val totalBytes = when {
                        contentRangeTotal > 0L -> contentRangeTotal
                        contentLength > 0L -> startOffset + contentLength
                        else -> -1L
                    }

                    var written = startOffset
                    var lastEmitTime = 0L

                    conn.inputStream.use { input ->
                        FileOutputStream(partial, append).use { output ->
                            val buffer = ByteArray(BUFFER_BYTES)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                written += read
                                val now = System.currentTimeMillis()
                                if (now - lastEmitTime >= 160L) {
                                    lastEmitTime = now
                                    updateTask(
                                        DownloadTaskState(
                                            key = key,
                                            status = DownloadStatus.DOWNLOADING,
                                            downloadedBytes = written,
                                            totalBytes = totalBytes
                                        )
                                    )
                                }
                            }
                            output.flush()
                        }
                    }

                    if (finalFile.exists()) finalFile.delete()
                    if (!partial.renameTo(finalFile)) {
                        partial.copyTo(finalFile, overwrite = true)
                        partial.delete()
                    }
                    updateTask(
                        DownloadTaskState(
                            key = key,
                            status = DownloadStatus.COMPLETED,
                            downloadedBytes = finalFile.length(),
                            totalBytes = finalFile.length()
                        )
                    )
                    return@launch
                } catch (ce: kotlinx.coroutines.CancellationException) {
                    updateTask(
                        DownloadTaskState(
                            key = key,
                            status = DownloadStatus.CANCELLED,
                            downloadedBytes = if (partial.exists()) partial.length() else 0L
                        )
                    )
                    throw ce
                } catch (e: Exception) {
                    lastError = e.message ?: "خطأ في الشبكة"
                    if (attempt < MAX_RETRIES) {
                        delay(1_200L * attempt)
                    }
                } finally {
                    conn?.disconnect()
                }
            }

            updateTask(
                DownloadTaskState(
                    key = key,
                    status = DownloadStatus.FAILED,
                    downloadedBytes = if (partial.exists()) partial.length() else 0L,
                    errorMessage = "تعذر التحميل ($lastError). اضغط للاستكمال."
                )
            )
        }

        jobs[key] = job
        job.invokeOnCompletion { jobs.remove(key, job) }
    }

    fun cancel(context: Context, key: String, extension: String = "mp3") {
        jobs.remove(key)?.cancel()
        val partial = partFile(context, key, extension)
        updateTask(
            DownloadTaskState(
                key = key,
                status = DownloadStatus.CANCELLED,
                downloadedBytes = if (partial.exists()) partial.length() else 0L
            )
        )
    }

    fun delete(context: Context, key: String, extension: String = "mp3") {
        jobs.remove(key)?.cancel()
        runCatching { targetFile(context, key, extension).delete() }
        runCatching { partFile(context, key, extension).delete() }
        _tasks.update { it - key }
    }

    fun totalOfflineBytes(context: Context): Long =
        runCatching {
            baseDir(context).listFiles()?.sumOf { if (it.isFile) it.length() else 0L } ?: 0L
        }.getOrDefault(0L)

    private fun updateTask(state: DownloadTaskState) {
        _tasks.update { it + (state.key to state) }
    }

    private fun openConnectionWithRedirects(initialUrl: String, rangeStart: Long): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "TadabborApp/1.3 (Android)")
                if (rangeStart > 0L) {
                    setRequestProperty("Range", "bytes=$rangeStart-")
                }
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw IllegalStateException("Redirect missing Location")
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects")
    }

    private fun parseContentRangeTotal(header: String?): Long {
        if (header.isNullOrBlank()) return -1L
        val slash = header.lastIndexOf('/')
        if (slash < 0 || slash == header.lastIndex) return -1L
        return header.substring(slash + 1).trim().toLongOrNull() ?: -1L
    }
}
