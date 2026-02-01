package com.example.test_mqtt_luna

import android.app.Application
import com.google.android.material.color.DynamicColors

class TestMqttLunaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
