package com.example.audio

import com.example.data.model.KidsReciter
import com.example.data.model.Reciter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false,
    val currentSurahId: Int? = null,
    val currentSurahName: String = "",
    val currentAyahNumber: Int? = null,
    val currentGlobalNumber: Int? = null,
    val currentPage: Int? = null,
    val reciter: Reciter = Reciter.ALAFASY,
    val currentReciterName: String = Reciter.ALAFASY.displayName,
    val currentStyleLabel: String = Reciter.ALAFASY.style.shortLabelAr,
    val isKidsMode: Boolean = false,
    val activeKidsReciterId: String? = null,
    val isFullSurahMode: Boolean = false,
    val isPlayingFromCache: Boolean = false,
    val repeatTarget: Int = 1, // 1, 3, 5, or 0 for infinite
    val repeatCompleted: Int = 0,
    val errorMessage: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

/**
 * Same-process bridge between [QuranPlaybackService] and [QuranAudioPlayer] / UI.
 * Allows background transitions, repeat counters, and next-surah chaining to stay
 * 100% synchronized even when the app UI is closed or the screen is locked.
 */
object PlaybackSharedState {
    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    @Volatile
    var repeatTarget: Int = 1

    @Volatile
    var repeatCompleted: Int = 0

    @Volatile
    var onSurahEndedCallback: ((surahId: Int, isKidsMode: Boolean, kidsReciterId: String?) -> Unit)? = null

    @Volatile
    var onPauseForAdhanCallback: (() -> Unit)? = null

    fun requestPauseForAdhan() {
        onPauseForAdhanCallback?.invoke()
    }

    fun update(transform: (AudioPlaybackState) -> AudioPlaybackState) {
        _state.value = transform(_state.value)
    }

    fun set(newState: AudioPlaybackState) {
        _state.value = newState
    }

    fun current(): AudioPlaybackState = _state.value

    fun activeKidsReciter(): KidsReciter? {
        val id = _state.value.activeKidsReciterId ?: return null
        return com.example.data.model.KidsRecitersData.all.firstOrNull { it.id == id }
    }
}
