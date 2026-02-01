package com.example.test_mqtt_luna.mqtt

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import org.eclipse.paho.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.json.JSONObject

object MqttManager {
    private val _connectionState = MutableLiveData("Déconnecté")
    val connectionState: LiveData<String> = _connectionState

    private val _temperature = MutableLiveData("--")
    val temperature: LiveData<String> = _temperature

    private val _humidity = MutableLiveData("--")
    val humidity: LiveData<String> = _humidity

    private val _pm1 = MutableLiveData("--")
    val pm1: LiveData<String> = _pm1

    private val _pm25 = MutableLiveData("--")
    val pm25: LiveData<String> = _pm25

    private val _pm10 = MutableLiveData("--")
    val pm10: LiveData<String> = _pm10

    private val _espStatus = MutableLiveData("Offline")
    val espStatus: LiveData<String> = _espStatus

    private val _lastUpdate = MutableLiveData("--")
    val lastUpdate: LiveData<String> = _lastUpdate

    private val _airQuality = MutableLiveData("--")
    val airQuality: LiveData<String> = _airQuality

    private var client: MqttAndroidClient? = null
    private var activeConfig: MqttConfig? = null

    fun connect(context: Context) {
        val config = MqttPreferences.load(context)
        if (config.host.isBlank()) {
            _connectionState.postValue("Configurer le broker")
            return
        }

        if (client?.isConnected == true && activeConfig == config) {
            return
        }

        disconnect()

        val scheme = if (config.useTls) "ssl" else "tcp"
        val serverUri = "$scheme://${config.host}:${config.port}"

        activeConfig = config
        client = MqttAndroidClient(context.applicationContext, serverUri, config.clientId)
        client?.setCallback(object : MqttCallbackExtended {
            override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                _connectionState.postValue(if (reconnect) "Reconnecté" else "Connecté")
            }

            override fun connectionLost(cause: Throwable?) {
                _connectionState.postValue("Connexion perdue")
            }

            override fun messageArrived(topic: String?, message: MqttMessage?) {
                val payload = message?.toString() ?: return
                when (topic) {
                    "${config.baseTopic}/temperature" -> _temperature.postValue(payload)
                    "${config.baseTopic}/humidity" -> _humidity.postValue(payload)
                    "${config.baseTopic}/pm1" -> _pm1.postValue(payload)
                    "${config.baseTopic}/pm25" -> {
                        _pm25.postValue(payload)
                        updateAirQuality(payload)
                    }
                    "${config.baseTopic}/pm10" -> _pm10.postValue(payload)
                    "${config.baseTopic}/sensors" -> updateFromJson(payload)
                    "${config.baseTopic}/status" -> _espStatus.postValue("Online")
                }
                updateLastUpdate()
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) = Unit
        })

        val options = MqttConnectOptions().apply {
            isAutomaticReconnect = true
            isCleanSession = true
            if (config.username.isNotBlank()) {
                userName = config.username
            }
            if (config.password.isNotBlank()) {
                password = config.password.toCharArray()
            }
            if (config.useTls) {
                socketFactory = MqttTlsHelper.createSocketFactory(context)
            }
        }

        _connectionState.postValue("Connexion...")
        client?.connect(options, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                _connectionState.postValue("Connecté")
                _espStatus.postValue("Online")
                subscribeToTopics(config)
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                _connectionState.postValue("Erreur connexion")
                _espStatus.postValue("Offline")
            }
        })
    }

    fun disconnect() {
        try {
            client?.unregisterResources()
            client?.close()
        } catch (_: Exception) {
        }
        _connectionState.postValue("Déconnecté")
        _espStatus.postValue("Offline")
        client = null
    }

    private fun subscribeToTopics(config: MqttConfig) {
        val topics = arrayOf(
            "${config.baseTopic}/temperature",
            "${config.baseTopic}/humidity",
            "${config.baseTopic}/pm1",
            "${config.baseTopic}/pm25",
            "${config.baseTopic}/pm10",
            "${config.baseTopic}/sensors",
            "${config.baseTopic}/status"
        )
        val qos = intArrayOf(0, 0, 0, 0, 0, 0, 0)
        client?.subscribe(topics, qos, null, object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                _connectionState.postValue("Souscrit aux mesures")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                _connectionState.postValue("Erreur abonnements")
            }
        })
    }

    private fun updateLastUpdate() {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        _lastUpdate.postValue(LocalDateTime.now().format(formatter))
    }

    private fun updateAirQuality(pm25Value: String) {
        val pm25 = pm25Value.toFloatOrNull() ?: return
        val quality = when {
            pm25 <= 12f -> "Bonne"
            pm25 <= 35f -> "Moyenne"
            else -> "Mauvaise"
        }
        _airQuality.postValue(quality)
    }

    private fun updateFromJson(payload: String) {
        val json = runCatching { JSONObject(payload) }.getOrNull() ?: return
        if (json.has("temperature")) {
            _temperature.postValue(json.optDouble("temperature").toString())
        }
        if (json.has("humidity")) {
            _humidity.postValue(json.optDouble("humidity").toString())
        }
        if (json.has("pm1")) {
            _pm1.postValue(json.optInt("pm1").toString())
        }
        if (json.has("pm25")) {
            val pm25 = json.optDouble("pm25").toString()
            _pm25.postValue(pm25)
            updateAirQuality(pm25)
        }
        if (json.has("pm10")) {
            _pm10.postValue(json.optInt("pm10").toString())
        }
    }
}
