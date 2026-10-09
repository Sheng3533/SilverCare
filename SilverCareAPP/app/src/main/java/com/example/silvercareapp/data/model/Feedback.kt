package com.example.silvercareapp.data.model

data class Feedback(
    val id: Long,
    val userId: Long,
    val content: String,
    val contact: String?,
    val status: String?,
    val createdAt: String,
)
