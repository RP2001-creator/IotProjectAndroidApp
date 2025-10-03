package com.example.iotapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

// Your ViewModel
class HomeScreenViewModel : ViewModel() {

    // Relay status: "ON" or "OFF"
    var relayStatus by mutableStateOf("OFF")
        private set

    // Optional status message
    var message by mutableStateOf("")
        private set

    // Loading indicator
    var isLoading by mutableStateOf(false)
        private set

    // Usage data
    var usageData by mutableStateOf<usageResponse?>(null)
        private set

    // Turn relay ON
    fun turnOn() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.api.on()
                relayStatus = "ON"
                message = "Relay turned ON: ${response.status}"
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("HomeViewModel", "turnOn error", e)
            } finally {
                isLoading = false
            }
        }
    }

    // Turn relay OFF
    fun turnOff() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.api.off()
                relayStatus = "OFF"
                message = "Relay turned OFF: ${response.status}"
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("HomeViewModel", "turnOff error", e)
            } finally {
                isLoading = false
            }
        }
    }

    // Fetch current status
    fun getStatus() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.api.status()
                relayStatus = response.relay
                message = "Relay status: ${response.relay}"
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("HomeViewModel", "getStatus error", e)
            } finally {
                isLoading = false
            }
        }
    }

    // Fetch usage data from /usage
    fun getUsage() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.api.usage()
                usageData = response
                message = "Usage fetched: ${response.energyKWh} kWh, ${response.cost} cost"
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("HomeViewModel", "getUsage error", e)
            } finally {
                isLoading = false
            }
        }
    }

    fun resetMessage() {
        message = ""
    }
}
