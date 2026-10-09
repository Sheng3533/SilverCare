package com.example.silvercareapp.data.model

data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?,
    val timestamp: String? = null
)
