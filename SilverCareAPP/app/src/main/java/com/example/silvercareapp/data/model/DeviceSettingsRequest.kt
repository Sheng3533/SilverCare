package com.example.silvercareapp.data.model

data class DeviceSettingsRequest(
    val heartRateMonitor: Boolean? = null,
    val fallDetection: Boolean? = null,
    val sleepMonitor: Boolean? = null,
    val gpsLocation: Boolean? = null,
    val sosCall: Boolean? = null,
    val callAlert: Boolean? = null,
    val medicationVibration: Boolean? = null,
    val raiseToWake: Boolean? = null,
    val fallSensitivity: Int? = null
)
