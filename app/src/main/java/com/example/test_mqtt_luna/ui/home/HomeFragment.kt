package com.example.test_mqtt_luna.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.test_mqtt_luna.databinding.FragmentHomeBinding
import com.example.test_mqtt_luna.mqtt.MqttManager

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        MqttManager.connectionState.observe(viewLifecycleOwner) {
            binding.textStatus.text = it
        }
        MqttManager.temperature.observe(viewLifecycleOwner) {
            binding.textTemperature.text = "$it °C"
        }
        MqttManager.humidity.observe(viewLifecycleOwner) {
            binding.textHumidity.text = "$it %"
        }
        MqttManager.pm1.observe(viewLifecycleOwner) {
            binding.textPm1.text = "$it µg/m³"
        }
        MqttManager.pm25.observe(viewLifecycleOwner) {
            binding.textPm25.text = "$it µg/m³"
        }
        MqttManager.pm10.observe(viewLifecycleOwner) {
            binding.textPm10.text = "$it µg/m³"
        }
        return root
    }

    override fun onStart() {
        super.onStart()
        MqttManager.connect(requireContext())
    }

    override fun onStop() {
        super.onStop()
        MqttManager.disconnect()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
