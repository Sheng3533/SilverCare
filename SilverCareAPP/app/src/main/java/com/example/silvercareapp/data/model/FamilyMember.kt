package com.example.silvercareapp.data.model

data class FamilyMember(
    val id: Long,
    val childUserId: Long,
    val elderUserId: Long,
    val relationName: String,
    val elderName: String,
    val elderPhone: String?,
    val childName: String?,
    val childPhone: String?,
    val createdAt: String?,
    val alertHeartRate: Boolean? = null,
    val alertFall: Boolean? = null,
    val alertOffline: Boolean? = null,
    val alertLowBattery: Boolean? = null
)
