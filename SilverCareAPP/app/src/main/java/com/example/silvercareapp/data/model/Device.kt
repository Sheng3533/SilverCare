package com.example.silvercareapp.data.model

data class Device(
    val id: Long,
    val elderUserId: Long,
    val deviceName: String,
    val deviceSn: String,
    val deviceType: String,
    val batteryLevel: Int?,
    val isOnline: Boolean,
    val firmwareVersion: String?,
    val boundAt: String?,
    // 设备功能开关
    val heartRateMonitor: Boolean? = null,
    val fallDetection: Boolean? = null,
    val sleepMonitor: Boolean? = null,
    val gpsLocation: Boolean? = null,
    val sosCall: Boolean? = null,
    val callAlert: Boolean? = null,
    val medicationVibration: Boolean? = null,
    val raiseToWake: Boolean? = null,
    val fallSensitivity: Int? = null,
    // 最新上报位置（由设备 GPS 上报，用于电子围栏检测）
    val latitude: Double? = null,
    val longitude: Double? = null,
    val lastLocationAt: String? = null,
    // 设备最近一次心跳/状态上报时间（用于离线判定与展示）
    val lastSeen: String? = null
)
