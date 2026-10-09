package com.example.silvercareapp.data.model

data class DeviceRequest(
    val elderUserId: Long,
    val deviceName: String,
    val deviceSn: String,
    val deviceType: String = "手环",
    val batteryLevel: Int? = null,
    val isOnline: Boolean? = null,
    val firmwareVersion: String? = null
)
