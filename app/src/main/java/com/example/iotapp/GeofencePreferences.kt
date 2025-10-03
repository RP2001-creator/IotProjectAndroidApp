package com.example.iotapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("geofence_prefs")

class GeofencePreferences(private val context: Context) {

    companion object {
        private val GEOFENCES_JSON = stringPreferencesKey("geofences_json")
    }

    private val gson = Gson()

    suspend fun saveGeofences(geofences: List<GeofenceData>) {
        context.dataStore.edit {
            it[GEOFENCES_JSON] = gson.toJson(geofences)
        }
    }

    fun getGeofences(): Flow<List<GeofenceData>> =
        context.dataStore.data.map { prefs ->
            prefs[GEOFENCES_JSON]?.let { gson.fromJson(it, Array<GeofenceData>::class.java).toList() }
                ?: emptyList()
        }

    suspend fun addGeofence(geofence: GeofenceData) {
        val current = getGeofencesOnce()
        val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
        saveGeofences(current + geofence.copy(id = nextId))
    }

    suspend fun updateGeofence(geofence: GeofenceData) {
        val current = getGeofencesOnce().map { if (it.id == geofence.id) geofence else it }
        saveGeofences(current)
    }

    suspend fun deleteGeofence(id: Int) {
        val current = getGeofencesOnce().filter { it.id != id }
        saveGeofences(current)
    }

    private suspend fun getGeofencesOnce(): List<GeofenceData> =
        getGeofences().firstOrNull() ?: emptyList()
}
