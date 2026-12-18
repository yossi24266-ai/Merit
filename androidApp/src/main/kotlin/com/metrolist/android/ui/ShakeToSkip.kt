package com.metrolist.android.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

private const val SHAKE_THRESHOLD_G = 2.6f
private const val SHAKES_NEEDED = 2
private const val SHAKE_WINDOW_MS = 600L
private const val SHAKE_COOLDOWN_MS = 1_500L

/** While [enabled], two firm shakes of the phone within a moment call [onShake]. */
@Composable
fun ShakeDetector(
    enabled: Boolean,
    onShake: () -> Unit,
) {
    val context = LocalContext.current
    val currentOnShake by rememberUpdatedState(onShake)
    DisposableEffect(enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var firstShakeAt = 0L
        var shakes = 0
        var lastFired = 0L
        val listener =
            object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])
                    val g = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                    if (g < SHAKE_THRESHOLD_G) return
                    val now = SystemClock.elapsedRealtime()
                    if (now - lastFired < SHAKE_COOLDOWN_MS) return
                    if (now - firstShakeAt > SHAKE_WINDOW_MS) {
                        firstShakeAt = now
                        shakes = 0
                    }
                    if (++shakes >= SHAKES_NEEDED) {
                        lastFired = now
                        shakes = 0
                        currentOnShake()
                    }
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int,
                ) = Unit
            }
        if (accelerometer != null) sensors.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensors?.unregisterListener(listener) }
    }
}
