package com.example.silvercareapp.data.model

data class ElderProfile(
    val id: Long? = null,
    val userId: Long? = null,
    val age: Int? = null,
    val gender: String? = null,
    val height: Int? = null,
    val weight: Int? = null,
    val bloodType: String? = null,
    val address: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val medicalHistory: String? = null,
    val currentMedications: String? = null,
    val allergies: String? = null,
)
