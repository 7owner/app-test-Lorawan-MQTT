package com.example.test_mqtt_luna.mqtt

import android.content.Context

object MqttPreferences {
    private const val PREFS_NAME = "mqtt_config"
    private const val KEY_HOST = "host"
    private const val KEY_PORT = "port"
    private const val KEY_CLIENT_ID = "client_id"
    private const val KEY_USERNAME = "username"
    private const val KEY_PASSWORD = "password"
    private const val KEY_TLS = "use_tls"
    private const val KEY_BASE_TOPIC = "base_topic"

    fun load(context: Context): MqttConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return MqttConfig(
            host = prefs.getString(KEY_HOST, "192.168.230.235") ?: "192.168.230.235",
            port = prefs.getInt(KEY_PORT, 1883),
            clientId = prefs.getString(KEY_CLIENT_ID, "ANDROID_LUNA") ?: "ANDROID_LUNA",
            username = prefs.getString(KEY_USERNAME, "Digital") ?: "Digital",
            password = prefs.getString(KEY_PASSWORD, "Fauche06!") ?: "Fauche06!",
            useTls = prefs.getBoolean(KEY_TLS, false),
            baseTopic = prefs.getString(KEY_BASE_TOPIC, "maison/luna/salon")
                ?: "maison/luna/salon"
        )
    }

    fun save(context: Context, config: MqttConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_HOST, config.host)
            .putInt(KEY_PORT, config.port)
            .putString(KEY_CLIENT_ID, config.clientId)
            .putString(KEY_USERNAME, config.username)
            .putString(KEY_PASSWORD, config.password)
            .putBoolean(KEY_TLS, config.useTls)
            .putString(KEY_BASE_TOPIC, config.baseTopic)
            .apply()
    }
}
