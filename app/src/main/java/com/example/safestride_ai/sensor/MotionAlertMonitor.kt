package com.example.safestride_ai.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class MotionAlertMonitor(
    context: Context,
    private val onShakeDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastUpdateTime = 0L
    private var lastShakeTime = 0L
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val now = System.currentTimeMillis()
        if (lastUpdateTime == 0L) {
            lastUpdateTime = now
            lastX = event.values[0]
            lastY = event.values[1]
            lastZ = event.values[2]
            return
        }

        val timeDelta = now - lastUpdateTime
        if (timeDelta < 120) return

        val deltaX = event.values[0] - lastX
        val deltaY = event.values[1] - lastY
        val deltaZ = event.values[2] - lastZ

        lastX = event.values[0]
        lastY = event.values[1]
        lastZ = event.values[2]
        lastUpdateTime = now

        val speed = (kotlin.math.abs(deltaX) + kotlin.math.abs(deltaY) + kotlin.math.abs(deltaZ)) / timeDelta * 1000
        val coolDownPassed = now - lastShakeTime > 2500

        if (speed > 18 && coolDownPassed) {
            lastShakeTime = now
            onShakeDetected()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}

