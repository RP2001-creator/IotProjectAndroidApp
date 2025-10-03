package com.example.iotapp

data class GeofenceData(
    val id: Int = 0, // you can auto-generate later
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val radius: Float
)
