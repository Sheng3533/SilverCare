package com.example.silvercareapp.data.model

data class AlertRequest(
    val elderUserId: Long,
    val childUserId: Long?,
    val alertType: String,
    val title: String,
    val content: String?
)
