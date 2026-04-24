package com.example.safestride_ai.sensor

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

class ShakeDetector(private val onShake: () -> Unit) : SensorEventListener {

    private var lastAcceleration = 0f
    private var acceleration = 0f
    private var shakeTimestamp: Long = 0
    private var readingCount = 0

    companion object {
        private const val SHAKE_THRESHOLD_GRAVITY = 2.7f
        private const val SHAKE_SLOP_TIME_MS = 500
        private const val MIN_READINGS = 5
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        if (readingCount < MIN_READINGS) {
            readingCount++
            return
        }

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        lastAcceleration = acceleration
        acceleration = sqrt(x * x + y * y + z * z)
        val delta = acceleration - lastAcceleration

        if (delta > SHAKE_THRESHOLD_GRAVITY) {
            val now = System.currentTimeMillis()
            if (now - shakeTimestamp < SHAKE_SLOP_TIME_MS) {
                return
            }
            shakeTimestamp = now
            onShake()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }

}
