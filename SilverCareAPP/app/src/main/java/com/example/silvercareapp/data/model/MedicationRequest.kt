package com.example.silvercareapp.data.model

data class MedicationRequest(
    val userId: Long,
    val name: String,
    val dose: String? = null,
    val frequency: String? = null,
    val indication: String? = null,
    val reminderTime: String? = null,
    val isEnabled: Boolean? = true,
    val remainingDays: Int? = null,
    val remainingDoses: Int? = null,
    val lowStockThreshold: Int? = null
)
