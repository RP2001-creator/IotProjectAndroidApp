package com.example.iotapp

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object RelayController {
    var relayStatus: String = "OFF"
    var message: String = ""

    // Coroutine scope for background execution
    private val scope = CoroutineScope(Dispatchers.IO)

    fun turnOffRelay() {
        scope.launch {
            try {
                val response = RetrofitClient.api.on()
                relayStatus = "ON"
                message = "Relay turned ON: ${response.status}"
                Log.d("RelayController", message)
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("RelayController", "Error turning off relay", e)
            }
        }
    }
}
