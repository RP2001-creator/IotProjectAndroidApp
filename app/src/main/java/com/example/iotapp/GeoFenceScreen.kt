package com.example.iotapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeoFenceScreen(
    viewModel: GeofenceViewModel,
    home: () -> Unit,
    geofencing: () -> Unit,
    schedule: () -> Unit,
    power: () -> Unit
) {
    val context = LocalContext.current
    val geofences = remember { viewModel.geofences }
    val limeGreen = Color(0xFFDC7030)

    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }
    var selectedRadius by remember { mutableStateOf(50f) }
    var geofenceName by remember { mutableStateOf("") }
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(20.0, 72.8), 15f)
    }
    val scope = rememberCoroutineScope()
    var insideGeofence by remember { mutableStateOf(false) }

    // Permission Handling
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasPermission = granted
            if (granted) startLocationUpdates(fusedLocationClient, scope, cameraPositionState) { latLng ->
                currentLocation = latLng
                insideGeofence = handleGeofenceCheck(viewModel, geofences.firstOrNull(), latLng, insideGeofence)
            }
            else Toast.makeText(context, "Location permission required", Toast.LENGTH_SHORT).show()
        }
    )

    LaunchedEffect(Unit) {
        if (!hasPermission) locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        else startLocationUpdates(fusedLocationClient, scope, cameraPositionState) { latLng ->
            currentLocation = latLng
            insideGeofence = handleGeofenceCheck(viewModel, geofences.firstOrNull(), latLng, insideGeofence)
        }
    }

    // Bottom navigation items
    data class NavItem(val icon: @Composable () -> Unit, val action: () -> Unit)
    val navItems = listOf(
        NavItem({ Icon(Icons.Filled.Home, "Home") }, home),
        NavItem({ Icon(Icons.Filled.Alarm, "Schedule") }, schedule),
        NavItem({ Icon(Icons.Filled.Power, "Power") }, power),
        NavItem({ Icon(Icons.Filled.LocationOn, "Geo") }, geofencing),
    )
    var selectedItem by remember { mutableStateOf(3) } // default to Geo

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = limeGreen) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            item.action()
                        },
                        icon = { item.icon.invoke() },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.Black,
                            unselectedIconColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        ),
                        alwaysShowLabel = false
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)

        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Smart Plug",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = limeGreen,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (hasPermission) {
                GoogleMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true),
                    onMapClick = { selectedLatLng = it }
                ) {
                    selectedLatLng?.let {
                        Circle(
                            center = it,
                            radius = selectedRadius.toDouble(),
                            fillColor = Color(0x55BDE66B),
                            strokeColor = limeGreen,
                            strokeWidth = 2f
                        )
                    }
                    geofences.firstOrNull()?.let {
                        Circle(
                            center = LatLng(it.latitude, it.longitude),
                            radius = it.radius.toDouble(),
                            fillColor = Color(0x33BDE66B),
                            strokeColor = limeGreen,
                            strokeWidth = 2f
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Location permission required")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = geofenceName,
                onValueChange = { geofenceName = it },
                label = { Text("Geofence Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Radius: ${selectedRadius.roundToInt()} meters")
            Slider(
                value = selectedRadius,
                onValueChange = { selectedRadius = it },
                valueRange = 2f..200f,
                steps = 49,
                colors = SliderDefaults.colors(
                    thumbColor = limeGreen,
                    activeTrackColor = limeGreen.copy(alpha = 0.7f)
                )
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val latLng = selectedLatLng
                    if (latLng != null && geofenceName.isNotBlank()) {
                        geofences.firstOrNull()?.let { viewModel.deleteGeofence(it, context) }
                        val geo = GeofenceData(
                            name = geofenceName,
                            latitude = latLng.latitude,
                            longitude = latLng.longitude,
                            radius = selectedRadius
                        )
                        viewModel.addGeofence(geo, context)
                        geofenceName = ""
                        selectedLatLng = null
                        Toast.makeText(context, "Geofence saved!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Select location & enter name", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = limeGreen)
            ) { Text("Save Geofence", color = Color.White) }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Current Geofence", style = MaterialTheme.typography.titleMedium)

            geofences.firstOrNull()?.let { geo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEB08C))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(geo.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Lat: ${geo.latitude}, Lng: ${geo.longitude}, Radius: ${geo.radius.roundToInt()}m",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = { viewModel.deleteGeofence(geo, context) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }
}

// Geofence entry/exit handling
private fun handleGeofenceCheck(
    viewModel: GeofenceViewModel,
    geofence: GeofenceData?,
    location: LatLng,
    wasInside: Boolean
): Boolean {
    if (geofence == null) return wasInside
    val distance = FloatArray(1)
    android.location.Location.distanceBetween(
        location.latitude,
        location.longitude,
        geofence.latitude,
        geofence.longitude,
        distance
    )
    val inside = distance[0] <= geofence.radius
    return when {
        inside && !wasInside -> {
            viewModel.turnOn()
            true
        }
        !inside && wasInside -> {
            viewModel.turnOff()
            false
        }
        else -> wasInside
    }
}

// Location updates
@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
private fun startLocationUpdates(
    fusedLocationClient: FusedLocationProviderClient,
    scope: CoroutineScope,
    cameraState: CameraPositionState,
    onUpdate: (LatLng) -> Unit
) {
    val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L).build()
    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let {
                val latLng = LatLng(it.latitude, it.longitude)
                onUpdate(latLng)
                scope.launch { cameraState.animate(CameraUpdateFactory.newLatLngZoom(latLng, 17f)) }
            }
        }
    }
    fusedLocationClient.requestLocationUpdates(
        locationRequest,
        locationCallback,
        Looper.getMainLooper()
    )
}
