package com.example.silvercareapp.data.model

data class Message(
    val id: Long,
    val fromUserId: Long,
    val toUserId: Long,
    val content: String,
    val type: String?,
    val isRead: Boolean,
    val createdAt: String
)
