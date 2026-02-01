package com.example.test_mqtt_luna.ui.config

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.test_mqtt_luna.databinding.FragmentConfigBinding
import com.example.test_mqtt_luna.mqtt.MqttConfig
import com.example.test_mqtt_luna.mqtt.MqttManager
import com.example.test_mqtt_luna.mqtt.MqttPreferences

class ConfigFragment : Fragment() {

    private var _binding: FragmentConfigBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConfigBinding.inflate(inflater, container, false)
        val config = MqttPreferences.load(requireContext())

        binding.inputHost.setText(config.host)
        binding.inputPort.setText(config.port.toString())
        binding.inputClientId.setText(config.clientId)
        binding.inputUsername.setText(config.username)
        binding.inputPassword.setText(config.password)
        binding.inputBaseTopic.setText(config.baseTopic)
        binding.switchTls.isChecked = config.useTls

        binding.buttonSave.setOnClickListener {
            val useTls = binding.switchTls.isChecked
            val fallbackPort = if (useTls) 8883 else 1883
            val port = binding.inputPort.text?.toString()?.toIntOrNull() ?: fallbackPort
            val clientId = binding.inputClientId.text?.toString()?.trim().orEmpty()
            val baseTopic = binding.inputBaseTopic.text?.toString()?.trim().orEmpty()
            val updatedConfig = MqttConfig(
                host = binding.inputHost.text?.toString()?.trim().orEmpty(),
                port = port,
                clientId = if (clientId.isBlank()) "ANDROID_LUNA" else clientId,
                username = binding.inputUsername.text?.toString()?.trim().orEmpty(),
                password = binding.inputPassword.text?.toString().orEmpty(),
                useTls = useTls,
                baseTopic = if (baseTopic.isBlank()) "maison/luna/salon" else baseTopic
            )

            MqttPreferences.save(requireContext(), updatedConfig)
            MqttManager.disconnect()
            Toast.makeText(requireContext(), "Configuration sauvegardée", Toast.LENGTH_SHORT).show()
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
