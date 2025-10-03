package com.example.iotapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GeofenceViewModel(
    private val geofencePreferences: GeofencePreferences
) : ViewModel() {

    val geofences = mutableStateListOf<GeofenceData>()

    // Relay status
    var relayStatus by mutableStateOf("OFF")
        private set

    // Optional status message
    var message by mutableStateOf("")
        private set

    // Loading indicator
    var isLoading by mutableStateOf(false)
        private set

    // Turn relay ON
    fun turnOn() {
        viewModelScope.launch {
            isLoading = true
            try {
                val response = RetrofitClient.api.on()
                relayStatus = "ON"
                message = "Relay turned ON: ${response.status}"
                Log.d("GeofenceViewModel", "turnOn success: ${response.status}")
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("GeofenceViewModel", "turnOn error", e)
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
                Log.d("GeofenceViewModel", "turnOff success: ${response.status}")
            } catch (e: Exception) {
                message = e.localizedMessage ?: "Unknown error"
                Log.e("GeofenceViewModel", "turnOff error", e)
            } finally {
                isLoading = false
            }
        }
    }

    init {
        viewModelScope.launch {
            geofences.addAll(geofencePreferences.getGeofences().first())
        }
    }

    fun addGeofence(geo: GeofenceData, context: Context) {
        viewModelScope.launch {
            geofencePreferences.addGeofence(geo)
            geofences.clear()
            geofences.add(geo)
            registerGeofenceSafe(geo, context)
        }
    }

    fun deleteGeofence(geo: GeofenceData, context: Context) {
        viewModelScope.launch {
            geofencePreferences.deleteGeofence(geo.id)
            geofences.removeIf { it.id == geo.id }
        }
    }

    private fun registerGeofenceSafe(geo: GeofenceData, context: Context) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            registerGeofence(geo, context)
        }
    }

    @RequiresPermission(Manifest.permission.ACCESS_FINE_LOCATION)
    private fun registerGeofence(geo: GeofenceData, context: Context) {
        val g = Geofence.Builder()
            .setRequestId(geo.id.toString())
            .setCircularRegion(geo.latitude, geo.longitude, geo.radius)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(
                Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT
            )
            .build()

        val request = GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(g)
            .build()

        LocationServices.getGeofencingClient(context)
            .addGeofences(request, GeofenceBroadcastReceiver.getPendingIntent(context))
    }
}
