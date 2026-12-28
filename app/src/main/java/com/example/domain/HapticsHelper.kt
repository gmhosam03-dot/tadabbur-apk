package com.example.domain

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors

object HapticsHelper {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "tadabbor-haptics").apply { isDaemon = true }
    }

    @Volatile
    private var cachedVibrator: Vibrator? = null
    @Volatile
    private var vibratorResolved: Boolean = false

    @Suppress("DEPRECATION")
    private fun getVibrator(context: Context): Vibrator? {
        if (vibratorResolved) return cachedVibrator
        val appCtx = context.applicationContext
        val vib = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appCtx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                appCtx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
        val usable = if (vib != null && runCatching { vib.hasVibrator() }.getOrDefault(false)) vib else null
        cachedVibrator = usable
        vibratorResolved = true
        return usable
    }

    @Suppress("DEPRECATION")
    fun vibrateTick(context: Context, durationMs: Long = 28L) {
        val appCtx = context.applicationContext
        executor.execute {
            try {
                val vibrator = getVibrator(appCtx) ?: return@execute
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    vibrator.vibrate(durationMs)
                }
            } catch (_: Exception) {
                // Ignore devices without vibration permission or hardware
            }
        }
    }

    fun vibrateCompletion(context: Context) {
        val appCtx = context.applicationContext
        executor.execute {
            try {
                val vibrator = getVibrator(appCtx) ?: return@execute
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 45, 70, 80), -1)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 45, 70, 80), -1)
                }
            } catch (_: Exception) {
                // Ignore safely
            }
        }
    }
}
