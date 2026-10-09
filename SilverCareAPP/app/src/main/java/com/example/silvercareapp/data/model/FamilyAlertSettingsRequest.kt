package com.example.silvercareapp.data.model

data class FamilyAlertSettingsRequest(
    val alertHeartRate: Boolean? = null,
    val alertFall: Boolean? = null,
    val alertOffline: Boolean? = null,
    val alertLowBattery: Boolean? = null
)
