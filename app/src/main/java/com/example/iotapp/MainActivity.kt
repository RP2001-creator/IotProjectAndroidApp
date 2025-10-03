package com.example.iotapp

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import com.example.iotapp.ui.theme.IoTAppTheme

class MainActivity : ComponentActivity() {


    private lateinit var homeScreenViewModel: HomeScreenViewModel



    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = GeofencePreferences(applicationContext)
        homeScreenViewModel = HomeScreenViewModel()
        val geofenceViewModel = GeofenceViewModel(prefs)

        setContent {
            IoTAppTheme {
                AppNavGraph(
                    homeScreenViewModel = homeScreenViewModel,
                    geofenceViewModel = geofenceViewModel
                )
            }
        }
    }



}
