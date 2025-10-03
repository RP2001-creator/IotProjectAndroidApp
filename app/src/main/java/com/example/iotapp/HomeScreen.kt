package com.example.iotapp

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModel,
    home: () -> Unit,
    geofencing: () -> Unit,
    schedule: () -> Unit,
    power: () -> Unit,
) {
    val limeGreen = Color(0xFFDC7030)

    val relayStatus by remember { derivedStateOf { viewModel.relayStatus } }
    val isLoading by remember { derivedStateOf { viewModel.isLoading } }

    // Bottom navigation items (Geo last)
    data class NavItem(val icon: @Composable () -> Unit, val action: () -> Unit)
    val navItems = listOf(
        NavItem({ Icon(Icons.Filled.Lightbulb, "Home") }, home),
        NavItem({ Icon(Icons.Filled.Alarm, "Alarm") }, schedule),
        NavItem({ Icon(Icons.Filled.Bolt, "Power") }, power),
        NavItem({ Icon(Icons.Filled.LocationOn, "Geo") }, geofencing)
    )

    var selectedItem by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = limeGreen
            ) {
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
                .background(Color.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Smart Plug",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = limeGreen
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator(color = limeGreen)
            } else {
                Text(
                    text = if (relayStatus.equals("ON", true)) "ON" else "OFF",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = limeGreen
                )
            }

            Spacer(modifier = Modifier.height(100.dp))

            // Circular ON/OFF button
            val isOn = relayStatus.equals("ON", true)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(220.dp)
                    .border(width = 4.dp, color = limeGreen, shape = CircleShape)
                    .background(Color.Transparent, shape = CircleShape)
                    .clickable {
                        if (isOn) viewModel.turnOff() else viewModel.turnOn()
                    }
            ) {
                Text(
                    text = if (isOn) "OFF" else "ON",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = limeGreen
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
