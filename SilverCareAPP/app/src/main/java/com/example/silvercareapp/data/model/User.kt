package com.example.silvercareapp.data.model

data class User(
    val id: Long = 0,
    val userId: Long,
    val phone: String,
    val name: String,
    val role: String,
    val avatar: String?,
    val createdAt: String = "",
    val token: String?
)
