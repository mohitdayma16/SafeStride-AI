package com.example.safestride_ai.sensor

import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.IBinder
import com.example.safestride_ai.ui.emergency.EmergencyActivity
import com.example.safestride_ai.util.NotificationHelper

class SensorService : Service() {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var shakeDetector: ShakeDetector

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        shakeDetector = ShakeDetector {
            val intent = Intent(this, EmergencyActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            NotificationHelper.showEmergencyNotification(this, "Shake Detected!", "Emergency SOS has been triggered by a shake gesture.")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            val notification = NotificationHelper.createServiceNotification(this)
            startForeground(SERVICE_NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        accelerometer?.also {
            sensorManager.registerListener(shakeDetector, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(shakeDetector)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    companion object {
        private const val SERVICE_NOTIFICATION_ID = 1001
    }
}
