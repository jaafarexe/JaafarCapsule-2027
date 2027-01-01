package com.jaafar.capsule2027.core.designsystem.motion

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI

/**
 * Apple Design fluid spring specifications:
 * - Standard UI uses critically damped springs (dampingRatio = 1.0f, zero unwanted overshoot)
 * - Momentum/physical interactions (sheets, seal, flicks) add subtle bounce (0.8f)
 */
object CapsuleMotion {
    fun <T> standardSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 420f
    )

    fun <T> momentumSpring() = spring<T>(
        dampingRatio = 0.8f,
        stiffness = 380f
    )

    fun <T> pressSpring() = spring<T>(
        dampingRatio = 0.68f,
        stiffness = 460f
    )

    fun <T> sealSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = 340f
    )

    const val PRESS_SCALE = 0.965f
    const val CHIP_SELECTED_SCALE = 1.04f
    const val SPECULAR_TILT_MAX_DEGREES = 18f
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        } catch (_: Throwable) {
            false
        }
    }
}

/**
 * Lazily samples Sensor.TYPE_GAME_ROTATION_VECTOR ONLY when screen is resumed
 * and device is NOT in battery-saver mode, shifting specular edge light ±18°.
 */
@Composable
fun rememberSpecularTiltDegrees(enabled: Boolean): State<Float> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val angleState = remember { mutableFloatStateOf(0f) }

    DisposableEffect(context, lifecycleOwner, enabled) {
        if (!enabled) {
            angleState.floatValue = 0f
            return@DisposableEffect onDispose { }
        }
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)

        if (rotationSensor == null || powerManager?.isPowerSaveMode == true) {
            angleState.floatValue = 0f
            return@DisposableEffect onDispose { }
        }

        val rotMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var registered = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                SensorManager.getOrientation(rotMatrix, orientation)
                val rollDeg = (orientation[2] * 180.0 / PI).toFloat()
                val clamped = (rollDeg * 0.45f).coerceIn(
                    -CapsuleMotion.SPECULAR_TILT_MAX_DEGREES,
                    CapsuleMotion.SPECULAR_TILT_MAX_DEGREES
                )
                // Low-pass filter for buttery 120fps motion with zero jitter
                angleState.floatValue = angleState.floatValue * 0.85f + clamped * 0.15f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (!registered && powerManager?.isPowerSaveMode != true) {
                        registered = sensorManager.registerListener(
                            listener,
                            rotationSensor,
                            SensorManager.SENSOR_DELAY_UI
                        )
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    if (registered) {
                        sensorManager.unregisterListener(listener)
                        registered = false
                    }
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (registered) sensorManager.unregisterListener(listener)
        }
    }

    return angleState
}
