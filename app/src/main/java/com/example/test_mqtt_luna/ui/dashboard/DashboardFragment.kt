package com.example.test_mqtt_luna.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.core.content.ContextCompat
import com.example.test_mqtt_luna.databinding.FragmentDashboardBinding
import com.example.test_mqtt_luna.mqtt.MqttManager
import com.example.test_mqtt_luna.R

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        MqttManager.temperature.observe(viewLifecycleOwner) {
            binding.textTemperatureDash.text = "$it °C"
        }
        MqttManager.humidity.observe(viewLifecycleOwner) {
            binding.textHumidityDash.text = "$it %"
        }
        MqttManager.pm1.observe(viewLifecycleOwner) {
            binding.textPm1Dash.text = "$it µg/m³"
        }
        MqttManager.pm25.observe(viewLifecycleOwner) {
            binding.textPm25Dash.text = "$it µg/m³"
        }
        MqttManager.pm10.observe(viewLifecycleOwner) {
            binding.textPm10Dash.text = "$it µg/m³"
        }
        MqttManager.connectionState.observe(viewLifecycleOwner) {
            binding.textMqttStatus.text = "MQTT: $it"
        }
        MqttManager.espStatus.observe(viewLifecycleOwner) {
            binding.textEspStatus.text = it
            val icon = if (it == "Online") R.drawable.ic_check_circle_24 else R.drawable.ic_error_24
            binding.iconEspStatus.setImageResource(icon)
        }
        MqttManager.lastUpdate.observe(viewLifecycleOwner) {
            binding.textLastUpdate.text = "Dernière mise à jour: $it"
        }
        MqttManager.airQuality.observe(viewLifecycleOwner) { quality ->
            binding.chipAirQuality.text = "Qualité: $quality"
            val color = when (quality) {
                "Bonne" -> R.color.ha_badge_good
                "Moyenne" -> R.color.ha_badge_mid
                "Mauvaise" -> R.color.ha_badge_bad
                else -> R.color.ha_badge_mid
            }
            val colorValue = ContextCompat.getColor(requireContext(), color)
            binding.chipAirQuality.chipBackgroundColor = ContextCompat.getColorStateList(requireContext(), color)
            binding.chipAirQuality.setTextColor(colorValue)
        }
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
