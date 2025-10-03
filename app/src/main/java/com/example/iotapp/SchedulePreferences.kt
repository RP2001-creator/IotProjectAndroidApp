package com.example.iotapp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

val Context.scheduleDataStore by preferencesDataStore("schedule_prefs")

class SchedulePreferences(private val context: Context) {
    companion object {
        private val SCHEDULES_JSON = stringPreferencesKey("schedules_json")
    }

    private val gson = Gson()

    suspend fun saveSchedules(schedules: List<Schedule>) {
        context.scheduleDataStore.edit {
            it[SCHEDULES_JSON] = gson.toJson(schedules)
        }
    }

    fun getSchedules(): Flow<List<Schedule>> =
        context.scheduleDataStore.data.map { prefs ->
            prefs[SCHEDULES_JSON]?.let {
                gson.fromJson(it, Array<Schedule>::class.java).toList()
            } ?: emptyList()
        }

    suspend fun addSchedule(schedule: Schedule) {
        val current = getSchedulesOnce()
        val nextId = (current.maxOfOrNull { it.id } ?: 0) + 1
        saveSchedules(current + schedule.copy(id = nextId))
    }

    suspend fun updateSchedule(schedule: Schedule) {
        val current = getSchedulesOnce().map {
            if (it.id == schedule.id) schedule else it
        }
        saveSchedules(current)
    }

    suspend fun deleteSchedule(id: Int) {
        val current = getSchedulesOnce().filter { it.id != id }
        saveSchedules(current)
    }

    private suspend fun getSchedulesOnce(): List<Schedule> =
        getSchedules().firstOrNull() ?: emptyList()
}
