package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.Reciter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
    private var mediaPlayer: MediaPlayer? = null
    private var onTrackCompleted: ((Int, Int) -> Unit)? = null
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

        releasePlayer()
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

        val player = MediaPlayer()
        mediaPlayer = player
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setDataSource(reciter.audioUrl(globalNumber))
            player.setOnPreparedListener { mp ->
                mp.start()
                _state.value = _state.value.copy(isPlaying = true, isLoading = false, errorMessage = null)
            }
            player.setOnCompletionListener { mp ->
                val st = _state.value
                val nextDone = st.repeatCompleted + 1
                val shouldRepeat = currentRepeatTarget == 0 || nextDone < currentRepeatTarget
                if (shouldRepeat) {
                    _state.value = st.copy(repeatCompleted = nextDone, isPlaying = true)
                    try {
                        mp.seekTo(0)
                        mp.start()
                    } catch (_: Exception) {
                        _state.value = st.copy(isPlaying = false, isLoading = false)
                    }
                } else {
                    _state.value = st.copy(isPlaying = false, isLoading = false, repeatCompleted = 0)
                    onTrackCompleted?.invoke(surahId, ayahNumber)
                }
            }
            player.setOnErrorListener { _, _, _ ->
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isLoading = false,
                    errorMessage = "تعذّر تشغيل التلاوة. تأكد من اتصالك بالإنترنت ثم حاول مرة أخرى."
                )
                releasePlayer()
                true
            }
            player.prepareAsync()
        } catch (_: Exception) {
            _state.value = _state.value.copy(
                isPlaying = false,
                isLoading = false,
                errorMessage = "تعذّر تحميل الملف الصوتي. تحقق من الاتصال بالإنترنت."
            )
            releasePlayer()
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) it.pause()
            }
            _state.value = _state.value.copy(isPlaying = false)
        } catch (_: Exception) {
            // Safe ignore
        }
    }

    fun resume() {
        try {
            mediaPlayer?.start()
            _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
        } catch (_: Exception) {
            stop()
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun stop() {
        releasePlayer()
        _state.value = AudioPlaybackState(
            reciter = _state.value.reciter,
            repeatTarget = currentRepeatTarget
        )
    }

    private fun releasePlayer() {
        try {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        } catch (_: Exception) {
            // Safe ignore
        }
        mediaPlayer = null
    }
}
