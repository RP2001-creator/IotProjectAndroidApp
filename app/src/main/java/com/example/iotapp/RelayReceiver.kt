package com.example.iotapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class RelayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("RelayReceiver", "Alarm triggered! Turning off relay...")
        RelayController.turnOffRelay()
    }
}
