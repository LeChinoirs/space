package com.spatialcontacts.ui.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Haptic feedback utilities for Android.
 * Provides different vibration patterns for different interaction types.
 */
object Haptics {
    private var vibrator: Vibrator? = null
    private var context: Context? = null

    fun initialize(appContext: Context) {
        context = appContext
        vibrator = appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator?
    }

    /**
     * Light tap feedback - for button presses, list item taps
     */
    suspend fun light() = withContext(Dispatchers.IO) {
        vibrate(VibrationEffect.createOneShot(8, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    /**
     * Medium feedback - for toggle switches, selection changes
     */
    suspend fun medium() = withContext(Dispatchers.IO) {
        vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    /**
     * Heavy feedback - for long press, destructive actions, link creation
     */
    suspend fun heavy() = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
        } else {
            vibrate(VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    /**
     * Success feedback - for completed actions
     */
    suspend fun success() = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            vibrate(VibrationEffect.createWaveform(longArrayOf(0, 10, 20, 10), -1))
        }
    }

    /**
     * Error/warning feedback
     */
    suspend fun error() = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_CLICK))
        } else {
            vibrate(VibrationEffect.createWaveform(longArrayOf(0, 30, 40, 30, 40, 30), -1))
        }
    }

    /**
     * Link creation feedback - distinctive pattern
     */
    suspend fun linkCreated() = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            kotlin.time.delay(50)
            vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else {
            vibrate(VibrationEffect.createWaveform(longArrayOf(0, 10, 30, 10, 30, 10), -1))
        }
    }

    /**
     * Link deleted feedback
     */
    suspend fun linkDeleted() = withContext(Dispatchers.IO) {
        vibrate(VibrationEffect.createWaveform(longArrayOf(0, 20, 30, 20), -1))
    }

    /**
     * Node drag start
     */
    suspend fun dragStart() = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
        } else {
            vibrate(VibrationEffect.createOneShot(20, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    /**
     * Node drag end / drop
     */
    suspend fun dragEnd() = withContext(Dispatchers.IO) {
        vibrate(VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun vibrate(effect: VibrationEffect) {
        vibrator?.vibrate(effect)
    }

    /**
     * Check if device has vibrator
     */
    fun hasVibrator(): Boolean {
        return vibrator?.hasVibrator() == true
    }
}

/**
 * Composable helper to access haptics
 */
@Composable
fun rememberHaptics(): Haptics.type = Haptics