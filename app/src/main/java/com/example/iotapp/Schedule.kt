package com.example.iotapp

data class Schedule(
    val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val isAm: Boolean,
    val repeatDays: Set<Int>,
    val enabled: Boolean = true
)
