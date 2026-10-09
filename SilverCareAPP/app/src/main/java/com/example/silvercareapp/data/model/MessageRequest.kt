package com.example.silvercareapp.data.model

data class MessageRequest(
    val toUserId: Long,
    val content: String,
    val type: String = "TEXT"
)
