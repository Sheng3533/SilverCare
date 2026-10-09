package com.example.silvercareapp.data.model

data class RegisterRequest(
    val phone: String,
    val password: String,
    val name: String,
    val role: String,
    // 个人信息
    val gender: String? = null,
    val age: Int? = null,
    val height: Int? = null,
    val weight: Int? = null,
    val bloodType: String? = null,
    // 健康档案
    val medicalHistory: String? = null,
    val currentMedications: String? = null,
    val allergies: String? = null,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
)
