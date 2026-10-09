package com.example.silvercareapp.data.model

data class DeviceStatusRequest(
    val batteryLevel: Int? = null,
    val isOnline: Boolean? = null,
    val firmwareVersion: String? = null,
)
