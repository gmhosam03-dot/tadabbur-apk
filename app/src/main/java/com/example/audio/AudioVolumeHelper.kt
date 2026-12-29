package com.example.audio

import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import com.example.TadabborApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlin.math.roundToInt

/**
 * Centralized volume & loudness controller shared by ALL audio in Tadabbor:
 *   - Full Adhan (Fajr & regular)
 *   - Post-Adhan Dua
 *   - Real human Salawat reminder
 *   - Education videos
 *
 * Defaults to 1.0f (maximum loud & crystal-clear out of the box), with optional
 * hardware-accelerated [LoudnessEnhancer] gain up to +20 dB at max slider position
 * so every sound cuts cleanly through noisy rooms and locked screens.
 */
object AudioVolumeHelper {
    const val DEFAULT_VOLUME = 1.0f
    const val MAX_EXTRA_GAIN_MB = 2000 // +20 dB hardware boost at slider 100%

    private val _volume = MutableStateFlow(DEFAULT_VOLUME)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    fun currentVolume(): Float = _volume.value

    fun setCachedVolume(level: Float) {
        _volume.value = level.coerceIn(0f, 1f)
    }

    /** Loads the persisted master volume when a background service cold-starts. */
    suspend fun loadSavedVolume(app: TadabborApp): Float {
        val saved = runCatching {
            app.container.preferencesRepository.preferencesFlow.first().masterVolume
        }.getOrDefault(DEFAULT_VOLUME).coerceIn(0f, 1f)
        _volume.value = saved
        return saved
    }

    /**
     * Converts slider position [0.0..1.0] into extra loudness gain (milliBels) above 0.50:
     *   - 0.00..0.50 -> 0 mB (attenuated purely by player volume)
     *   - 0.75       -> +1000 mB (+10 dB boost)
     *   - 1.00       -> +2000 mB (+20 dB maximum loud boost)
     */
    fun computeExtraGainMb(level: Float): Int {
        val v = level.coerceIn(0f, 1f)
        if (v <= 0.5f) return 0
        return (((v - 0.5f) / 0.5f) * MAX_EXTRA_GAIN_MB).roundToInt().coerceIn(0, MAX_EXTRA_GAIN_MB)
    }

    /**
     * Linear player gain sent to MediaPlayer / ExoPlayer:
     * Smoothly ramps 0.0..1.0 from slider 0.0..0.65, then stays at full 1.0 while
     * [LoudnessEnhancer] pushes extra clean headroom up to +20 dB!
     */
    fun computePlayerGain(level: Float): Float {
        val v = level.coerceIn(0f, 1f)
        if (v <= 0f) return 0f
        if (v >= 0.65f) return 1.0f
        return (v / 0.65f).coerceIn(0f, 1f)
    }

    /** Applies volume + optional LoudnessEnhancer to a prepared [MediaPlayer]. */
    fun applyToMediaPlayer(player: MediaPlayer, level: Float = currentVolume()): LoudnessEnhancer? {
        val gain = computePlayerGain(level)
        runCatching { player.setVolume(gain, gain) }
        val extraMb = computeExtraGainMb(level)
        if (extraMb <= 0) return null
        return createEnhancer(player.audioSessionId, extraMb)
    }

    fun updateEnhancer(enhancer: LoudnessEnhancer?, level: Float) {
        if (enhancer == null) return
        val extraMb = computeExtraGainMb(level)
        runCatching {
            enhancer.setTargetGain(extraMb)
            enhancer.enabled = extraMb > 0
        }
    }

    fun createEnhancer(audioSessionId: Int, targetGainMb: Int): LoudnessEnhancer? {
        if (audioSessionId <= 0 || targetGainMb <= 0) return null
        return runCatching {
            LoudnessEnhancer(audioSessionId).apply {
                setTargetGain(targetGainMb)
                enabled = true
            }
        }.getOrNull()
    }

    fun releaseEnhancer(enhancer: LoudnessEnhancer?) {
        if (enhancer == null) return
        runCatching {
            enhancer.enabled = false
            enhancer.release()
        }
    }
}
