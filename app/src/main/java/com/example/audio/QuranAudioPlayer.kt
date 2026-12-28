package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.Reciter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentSurahId: Int? = null,
    val currentAyahNumber: Int? = null,
    val currentGlobalNumber: Int? = null,
    val reciter: Reciter = Reciter.ALAFASY,
    val repeatTarget: Int = 1, // 1, 3, 5, or 0 for infinite
    val repeatCompleted: Int = 0,
    val errorMessage: String? = null
)

class QuranAudioPlayer {
    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "tadabbor-audio").apply { isDaemon = true }
    }
    private val generation = AtomicInteger(0)

    @Volatile
    private var mediaPlayer: MediaPlayer? = null
    @Volatile
    private var onTrackCompleted: ((Int, Int) -> Unit)? = null
    @Volatile
    private var currentRepeatTarget: Int = 1

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun setOnTrackCompletedListener(listener: (surahId: Int, ayahNumber: Int) -> Unit) {
        onTrackCompleted = listener
    }

    fun setRepeatTarget(target: Int) {
        currentRepeatTarget = target
        _state.value = _state.value.copy(repeatTarget = target, repeatCompleted = 0)
    }

    fun playAyah(
        surahId: Int,
        ayahNumber: Int,
        globalNumber: Int,
        reciter: Reciter,
        repeatTarget: Int = currentRepeatTarget
    ) {
        currentRepeatTarget = repeatTarget
        val current = _state.value
        if (current.currentGlobalNumber == globalNumber && current.reciter == reciter && mediaPlayer != null) {
            if (current.isPlaying) {
                pause()
                return
            } else if (!current.isLoading) {
                resume()
                return
            }
        }

        // Update UI state synchronously for instant visual feedback on tap
        val myGen = generation.incrementAndGet()
        _state.value = AudioPlaybackState(
            isPlaying = false,
            isLoading = true,
            currentSurahId = surahId,
            currentAyahNumber = ayahNumber,
            currentGlobalNumber = globalNumber,
            reciter = reciter,
            repeatTarget = repeatTarget,
            repeatCompleted = 0,
            errorMessage = null
        )

        // All MediaPlayer creation, release, setDataSource, and prepareAsync run off the UI thread
        val url = reciter.audioUrl(globalNumber)
        audioExecutor.execute {
            if (generation.get() != myGen) return@execute
            releasePlayerInternal()
            if (generation.get() != myGen) return@execute

            val player = MediaPlayer()
            mediaPlayer = player
            try {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                player.setDataSource(url)
                player.setOnPreparedListener { mp ->
                    audioExecutor.execute {
                        if (generation.get() != myGen) {
                            releaseSpecific(mp)
                            return@execute
                        }
                        try {
                            mp.start()
                            _state.value = _state.value.copy(
                                isPlaying = true,
                                isLoading = false,
                                errorMessage = null
                            )
                        } catch (_: Exception) {
                            _state.value = _state.value.copy(isPlaying = false, isLoading = false)
                        }
                    }
                }
                player.setOnCompletionListener { mp ->
                    if (generation.get() != myGen) return@setOnCompletionListener
                    val st = _state.value
                    val nextDone = st.repeatCompleted + 1
                    val shouldRepeat = currentRepeatTarget == 0 || nextDone < currentRepeatTarget
                    if (shouldRepeat) {
                        _state.value = st.copy(repeatCompleted = nextDone, isPlaying = true)
                        audioExecutor.execute {
                            if (generation.get() != myGen) return@execute
                            try {
                                mp.seekTo(0)
                                mp.start()
                            } catch (_: Exception) {
                                _state.value = st.copy(isPlaying = false, isLoading = false)
                            }
                        }
                    } else {
                        _state.value = st.copy(isPlaying = false, isLoading = false, repeatCompleted = 0)
                        onTrackCompleted?.invoke(surahId, ayahNumber)
                    }
                }
                player.setOnErrorListener { _, _, _ ->
                    if (generation.get() == myGen) {
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            isLoading = false,
                            errorMessage = "تعذّر تشغيل التلاوة. تأكد من اتصالك بالإنترنت ثم حاول مرة أخرى."
                        )
                        audioExecutor.execute {
                            if (generation.get() == myGen) releasePlayerInternal()
                        }
                    }
                    true
                }
                player.prepareAsync()
            } catch (_: Exception) {
                if (generation.get() == myGen) {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        isLoading = false,
                        errorMessage = "تعذّر تحميل الملف الصوتي. تحقق من الاتصال بالإنترنت."
                    )
                    releasePlayerInternal()
                }
            }
        }
    }

    fun pause() {
        _state.value = _state.value.copy(isPlaying = false)
        val myGen = generation.get()
        audioExecutor.execute {
            if (generation.get() != myGen) return@execute
            try {
                mediaPlayer?.let { if (it.isPlaying) it.pause() }
            } catch (_: Exception) {
                // Safe ignore
            }
        }
    }

    fun resume() {
        _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
        val myGen = generation.get()
        audioExecutor.execute {
            if (generation.get() != myGen) return@execute
            try {
                mediaPlayer?.start()
            } catch (_: Exception) {
                stop()
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun stop() {
        generation.incrementAndGet()
        _state.value = AudioPlaybackState(
            reciter = _state.value.reciter,
            repeatTarget = currentRepeatTarget
        )
        audioExecutor.execute {
            releasePlayerInternal()
        }
    }

    private fun releasePlayerInternal() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) releaseSpecific(mp)
    }

    private fun releaseSpecific(mp: MediaPlayer) {
        try {
            mp.reset()
            mp.release()
        } catch (_: Exception) {
            // Safe ignore
        }
    }
}
