package com.example.silvercareapp.data.model

data class MedicationLog(
    val id: Long,
    val medicationId: Long,
    val userId: Long,
    val scheduledDate: String?,
    val status: String?,
    val takenAt: String?,
)

data class MedicationLogRequest(
    val status: String,
    val scheduledDate: String? = null,
)

data class DailyAdherence(
    val date: String?,
    val taken: Int?,
    val missed: Int?,
)

data class AdherenceStats(
    val totalDoses: Int?,
    val takenDoses: Int?,
    val missedDoses: Int?,
    val adherenceRate: Double?,
    val daily: List<DailyAdherence>?,
)
