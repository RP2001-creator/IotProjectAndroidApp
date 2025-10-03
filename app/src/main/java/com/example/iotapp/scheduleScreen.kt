package com.example.iotapp

import android.widget.NumberPicker
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: HomeScreenViewModel,
    home: () -> Unit,
    geofencing: () -> Unit,
    schedule: () -> Unit,
    power: () -> Unit
) {
    val limeGreen = Color(0xFFDC7030)
    val context = LocalContext.current
    val prefs = remember { SchedulePreferences(context) }
    val coroutineScope = rememberCoroutineScope()

    var schedules by remember { mutableStateOf(listOf<Schedule>()) }

    // Load saved schedules
    LaunchedEffect(Unit) {
        prefs.getSchedules().collect { saved ->
            schedules = saved
        }
    }

    var selectedHour by remember { mutableStateOf(6) }
    var selectedMinute by remember { mutableStateOf(0) }
    var isAm by remember { mutableStateOf(true) }
    var repeatDays by remember { mutableStateOf(setOf<Int>()) }

    // Bottom navigation items
    data class NavItem(val icon: @Composable () -> Unit, val action: () -> Unit)
    val navItems = listOf(
        NavItem({ Icon(Icons.Filled.Lightbulb, "Home") }, home),
        NavItem({ Icon(Icons.Filled.Alarm, "Alarm") }, schedule),
        NavItem({ Icon(Icons.Filled.Bolt, "Power") }, power),
        NavItem({ Icon(Icons.Filled.LocationOn, "Geo") }, geofencing)
    )
    var selectedItem by remember { mutableStateOf(1) }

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
                .background(Color.White),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                text = "Smart Plug",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = limeGreen
            )

            Spacer(Modifier.height(24.dp))

            // Time Pickers
            Row(verticalAlignment = Alignment.CenterVertically) {
                AndroidView(factory = { context ->
                    NumberPicker(context).apply {
                        minValue = 1
                        maxValue = 12
                        value = selectedHour
                        setOnValueChangedListener { _, _, newVal -> selectedHour = newVal }
                    }
                })
                Spacer(Modifier.width(8.dp))
                Text(":", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                AndroidView(factory = { context ->
                    NumberPicker(context).apply {
                        minValue = 0
                        maxValue = 59
                        value = selectedMinute
                        setFormatter { i -> String.format("%02d", i) }
                        setOnValueChangedListener { _, _, newVal -> selectedMinute = newVal }
                    }
                })
                Spacer(Modifier.width(8.dp))
                AndroidView(factory = { context ->
                    NumberPicker(context).apply {
                        displayedValues = arrayOf("AM", "PM")
                        minValue = 0
                        maxValue = 1
                        value = if (isAm) 0 else 1
                        setOnValueChangedListener { _, _, newVal -> isAm = newVal == 0 }
                    }
                })
            }

            Spacer(Modifier.height(20.dp))

            // Repeat Days
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            ) {
                val days = listOf("S", "M", "T", "W", "T", "F", "S")
                days.forEachIndexed { index, label ->
                    val dayIndex = index + 1
                    val selected = repeatDays.contains(dayIndex)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (selected) limeGreen else Color(0xFFEEB08C),
                                CircleShape
                            )
                            .toggleable(
                                value = selected,
                                onValueChange = {
                                    repeatDays =
                                        if (selected) repeatDays - dayIndex else repeatDays + dayIndex
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Add Button
            Button(
                onClick = {
                    coroutineScope.launch {
                        val newSchedule = Schedule(
                            hour = selectedHour,
                            minute = selectedMinute,
                            isAm = isAm,
                            repeatDays = repeatDays
                        )
                        prefs.addSchedule(newSchedule)
                        scheduleRelayOff(context, newSchedule)
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 32.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = limeGreen)
            ) {
                Text("Add schedule", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(24.dp))

            // Schedule list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                schedules.forEach { schedule ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, shape = MaterialTheme.shapes.medium),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                val formattedTime = String.format(
                                    "%02d:%02d %s",
                                    schedule.hour,
                                    schedule.minute,
                                    if (schedule.isAm) "AM" else "PM"
                                )
                                Text(formattedTime, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = limeGreen)

                                val daysText = if (schedule.repeatDays.isEmpty())
                                    "One-time"
                                else
                                    schedule.repeatDays.joinToString(" ") { dayIndexToLabel(it) }

                                Text(daysText, fontSize = 14.sp, color = Color.Gray)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = schedule.enabled,
                                    onCheckedChange = { isChecked ->
                                        coroutineScope.launch {
                                            val updated = schedule.copy(enabled = isChecked)
                                            prefs.updateSchedule(updated)
                                            if (isChecked) {
                                                scheduleRelayOff(context, updated)
                                            } else {
                                                cancelRelaySchedule(context, updated)
                                            }
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = limeGreen,
                                        checkedTrackColor = limeGreen.copy(alpha = 0.5f)
                                    )
                                )

                                IconButton(onClick = {
                                    coroutineScope.launch {
                                        cancelRelaySchedule(context, schedule)
                                        prefs.deleteSchedule(schedule.id)
                                    }
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun dayIndexToLabel(index: Int): String {
    return when (index) {
        1 -> "S"
        2 -> "M"
        3 -> "T"
        4 -> "W"
        5 -> "T"
        6 -> "F"
        7 -> "S"
        else -> ""
    }
}
