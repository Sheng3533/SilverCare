package com.example.silvercareapp.data.model

data class HealthDataRequest(
    val elderUserId: Long,
    val heartRate: Int?,
    val steps: Int?,
    val bloodOxygen: Int?,
    val sleepHours: Double?,
    val bloodPressureHigh: Int? = null,
    val bloodPressureLow: Int? = null,
    val bloodGlucose: Double? = null
)
