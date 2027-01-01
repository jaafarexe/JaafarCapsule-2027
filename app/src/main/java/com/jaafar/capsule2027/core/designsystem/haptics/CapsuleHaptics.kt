package com.jaafar.capsule2027.core.designsystem.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Choreographed multimodal haptics (API 26+/30+) fired on the exact visual frame
 * for tactile Apple-grade feedback. All calls safely guarded so haptics never crash.
 */
object CapsuleHaptics {

    private fun vibrator(context: Context): Vibrator? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun subtleTick(view: View) {
        runCatching { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }

    fun selectionTick(context: Context) {
        runCatching {
            val v = vibrator(context) ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(10L, 80))
            }
        }
    }

    fun themeSwitchClick(context: Context) {
        runCatching {
            val v = vibrator(context) ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(16L, 140))
            }
        }
    }

    fun shutterStart(context: Context) {
        runCatching {
            val v = vibrator(context) ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                v.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            } else {
                v.vibrate(VibrationEffect.createOneShot(28L, 220))
            }
        }
    }

    fun halfSecondTick(context: Context) {
        runCatching {
            val v = vibrator(context) ?: return
            if (!v.hasVibrator()) return
            v.vibrate(VibrationEffect.createOneShot(8L, 55))
        }
    }

    fun autoStopDoublePulse(context: Context) {
        runCatching {
            val v = vibrator(context) ?: return
            if (!v.hasVibrator()) return
            v.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 18, 40, 28),
                    intArrayOf(0, 180, 0, 240),
                    -1
                )
            )
        }
    }

    fun magneticSealLock(context: Context) {
        runCatching {
            val v = vibrator(context) ?: return
            if (!v.hasVibrator()) return
            v.vibrate(
                VibrationEffect.createWaveform(
                    longArrayOf(0, 15, 55, 45),
                    intArrayOf(0, 90, 0, 255),
                    -1
                )
            )
        }
    }
}
