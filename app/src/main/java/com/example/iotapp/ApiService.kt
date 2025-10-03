package com.example.iotapp


import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class buttonResponse(
    val status: String
)
data class statusResponse(
    val relay: String
)

data class usageResponse(
    val energyKWh: String,
    val cost: String,
    val totalSeconds: String, )

interface ApiService {
    @POST("/on")  // replace with your backend route
    suspend fun on(): buttonResponse

    @POST("/off")  // replace with your backend route
    suspend fun off(): buttonResponse

    @GET("/status")  // replace with your backend route
    suspend fun status(): statusResponse

    @GET("/usage")  // replace with your backend route
    suspend fun usage(): usageResponse

}