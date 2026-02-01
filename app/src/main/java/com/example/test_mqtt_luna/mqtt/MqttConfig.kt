package com.example.test_mqtt_luna.mqtt

data class MqttConfig(
    val host: String,
    val port: Int,
    val clientId: String,
    val username: String,
    val password: String,
    val useTls: Boolean,
    val baseTopic: String
)
