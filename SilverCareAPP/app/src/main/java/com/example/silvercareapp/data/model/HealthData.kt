package com.example.silvercareapp.data.model

data class HealthData(
    val id: Long,
    val elderUserId: Long,
    val heartRate: Int?,
    val steps: Int?,
    val bloodOxygen: Int?,
    val sleepHours: Double?,
    val bloodPressureHigh: Int?,
    val bloodPressureLow: Int?,
    val bloodGlucose: Double?,
    val recordedAt: String
)
