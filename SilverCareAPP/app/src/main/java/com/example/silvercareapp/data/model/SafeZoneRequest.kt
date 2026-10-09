package com.example.silvercareapp.data.model

import com.google.gson.annotations.SerializedName

data class SafeZoneRequest(
    @SerializedName("elderUserId") val elderUserId: Long,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("radiusMeters") val radiusMeters: Int? = 500,
    @SerializedName("address") val address: String? = null,
    @SerializedName("enabled") val enabled: Boolean? = true
)
