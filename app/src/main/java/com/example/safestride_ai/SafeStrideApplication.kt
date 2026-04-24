package com.example.safestride_ai

import android.app.Application
import com.example.safestride_ai.util.NotificationHelper

class SafeStrideApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        NotificationHelper.createServiceChannel(this)
    }
}

