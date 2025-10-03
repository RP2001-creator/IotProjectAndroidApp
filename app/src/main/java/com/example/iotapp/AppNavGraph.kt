package com.example.iotapp



import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavGraph(
homeScreenViewModel: HomeScreenViewModel,
geofenceViewModel: GeofenceViewModel
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            val context = LocalContext.current
            HomeScreen(
                viewModel = homeScreenViewModel,
                home = {},
                geofencing = {navController.navigate("geofence") },
                schedule = {navController.navigate("schedule")},
                power = {navController.navigate("power")}
            )
        }

        composable("geofence"){
            val context = LocalContext.current
            GeoFenceScreen(
                viewModel = geofenceViewModel,
                home = {navController.navigate("home")},
                geofencing = {navController.navigate("geofence") },
                schedule = {navController.navigate("schedule")},
                power = {navController.navigate("power")}
            )
        }

        composable("schedule")
        {
            val context = LocalContext.current
            ScheduleScreen (
                viewModel = homeScreenViewModel,

                home = {navController.navigate("home")},
                geofencing = {navController.navigate("geofence") },
                schedule = {navController.navigate("schedule")},
                power = {navController.navigate("power")}
            )
        }

        composable("power")
        {
            val context = LocalContext.current
            powerScreen(
                viewModel = homeScreenViewModel,
                home = {navController.navigate("home")},
                geofencing = {navController.navigate("geofence") },
                schedule = {navController.navigate("schedule")},
                power = {navController.navigate("power")}
            )
        }
    }
}
