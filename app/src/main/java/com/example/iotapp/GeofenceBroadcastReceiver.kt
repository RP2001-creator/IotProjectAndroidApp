package com.example.iotapp

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val geofencingEvent = GeofencingEvent.fromIntent(intent) ?: return
        val transition = geofencingEvent.geofenceTransition

        // Only handle ENTER or EXIT (optional: add DWELL if needed)
        if (transition != Geofence.GEOFENCE_TRANSITION_ENTER &&
            transition != Geofence.GEOFENCE_TRANSITION_EXIT
        ) return

        val triggeringIds = geofencingEvent.triggeringGeofences?.map { it.requestId } ?: emptyList()

        CoroutineScope(Dispatchers.IO).launch {
            triggeringIds.forEach { id ->
                try {
                    when (transition) {
                        Geofence.GEOFENCE_TRANSITION_ENTER -> RetrofitClient.api.on()
                        Geofence.GEOFENCE_TRANSITION_EXIT -> RetrofitClient.api.off()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    companion object {
        fun getPendingIntent(context: Context) =
            PendingIntent.getBroadcast(
                context,
                0,
                Intent(context, GeofenceBroadcastReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
    }
}
