package com.example.silvercareapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 安全区域（电子围栏），圆形围栏：圆心 (latitude, longitude) + 半径 radiusMeters。
 * 由设备上报位置后，后端用 Haversine 计算是否越界并生成 GEOFENCE 告警。
 */
data class SafeZone(
    @SerializedName("id") val id: Long,
    @SerializedName("elderUserId") val elderUserId: Long,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double?,
    @SerializedName("longitude") val longitude: Double?,
    @SerializedName("radiusMeters") val radiusMeters: Int? = 500,
    @SerializedName("address") val address: String?,
    @SerializedName("enabled") val enabled: Boolean? = true,
    @SerializedName("createdAt") val createdAt: String?
)
