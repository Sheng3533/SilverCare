package com.example.silvercareapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * 多老人健康总览项（子女端首页聚合）。
 * 由后端 FamilyService.getOverview() 按异常程度降序返回。
 */
data class FamilyOverviewItem(
    @SerializedName("elderUserId") val elderUserId: Long,
    @SerializedName("elderName") val elderName: String?,
    @SerializedName("relationName") val relationName: String?,
    @SerializedName("heartRate") val heartRate: Int?,
    @SerializedName("bloodOxygen") val bloodOxygen: Int?,
    @SerializedName("steps") val steps: Int?,
    @SerializedName("deviceOnline") val deviceOnline: Boolean?,
    @SerializedName("unhandledAlerts") val unhandledAlerts: Int?,
    @SerializedName("lastHealthAt") val lastHealthAt: String?,
    @SerializedName("hasAbnormal") val hasAbnormal: Boolean?,
    /** 今日是否已平安打卡（null 表示后端未返回） */
    @SerializedName("checkInToday") val checkInToday: Boolean? = null,
    /** 连续打卡天数 */
    @SerializedName("checkInStreak") val checkInStreak: Int? = null
)
