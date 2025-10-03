package com.example.iotapp

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun powerScreen(
    viewModel: HomeScreenViewModel,
    home: () -> Unit,
    geofencing: () -> Unit,
    schedule: () -> Unit,
    power: () -> Unit,
) {
    val limeGreen = Color(0xFFDC7030)

    val relayStatus by remember { derivedStateOf { viewModel.relayStatus } }
    val isLoading by remember { derivedStateOf { viewModel.isLoading } }
    val usageData by remember { derivedStateOf { viewModel.usageData } }

    LaunchedEffect(Unit) {
        viewModel.getUsage()
    }

    // Bottom navigation items
    data class NavItem(val icon: @Composable () -> Unit, val action: () -> Unit)
    val navItems = listOf(
        NavItem({ Icon(Icons.Filled.Lightbulb, "Home") }, home),
        NavItem({ Icon(Icons.Filled.Alarm, "Alarm") }, schedule),
        NavItem({ Icon(Icons.Filled.Bolt, "Power") }, power),
        NavItem({ Icon(Icons.Filled.LocationOn, "Geo") }, geofencing)
    )

    var selectedItem by remember { mutableStateOf(2) }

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

            Spacer(modifier = Modifier.height(32.dp))

            usageData?.let { data ->
                val totalSeconds = data.totalSeconds.toInt()
                val hours = totalSeconds / 3600
                val minutes = (totalSeconds % 3600) / 60
                val seconds = totalSeconds % 60

                UsageCard(label = "KWh", value = data.energyKWh.toString(), limeGreen)
                Spacer(modifier = Modifier.height(16.dp))
                UsageCard(label = "Cost", value = "₹${String.format("%.2f", data.cost.toDouble())}", limeGreen)
                Spacer(modifier = Modifier.height(16.dp))
                UsageCard(
                    label = "Time",
                    value = "${hours}h ${minutes}m ${seconds}s",
                    limeGreen
                )
            }


        }
    }
}

@Composable
fun UsageCard(label: String, value: String, limeGreen: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(80.dp)
            .shadow(
                elevation = 20.dp,
                spotColor = limeGreen,
                shape = RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = limeGreen
            )
            Text(
                text = value,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = limeGreen
            )
        }
    }
}
