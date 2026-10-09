package com.example.silvercareapp.data.model

data class WeeklyReport(
    val weekStart: String?,
    val weekEnd: String?,
    val hasData: Boolean?,
    val recordDays: Int?,
    val totalRecords: Int?,
    val avgHeartRate: Int?,
    val maxHeartRate: Int?,
    val minHeartRate: Int?,
    val anomalyCount: Int?,
    val totalSteps: Long?,
    val avgSteps: Int?,
    val avgBloodOxygen: Int?,
    val avgSleepHours: Double?,
    val avgBloodPressureHigh: Int?,
    val avgBloodPressureLow: Int?,
    val avgBloodGlucose: Double?,
)

data class TimelineItem(
    val type: String?,
    val title: String?,
    val detail: String?,
    val time: String?,
    val level: String?,
)
