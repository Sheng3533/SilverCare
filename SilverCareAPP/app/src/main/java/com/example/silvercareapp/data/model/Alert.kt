package com.example.silvercareapp.data.model

data class Alert(
    val id: Long,
    val elderUserId: Long,
    val childUserId: Long?,
    val alertType: String,
    val title: String,
    val content: String?,
    val isRead: Boolean,
    val isHandled: Boolean,
    val createdAt: String
)
