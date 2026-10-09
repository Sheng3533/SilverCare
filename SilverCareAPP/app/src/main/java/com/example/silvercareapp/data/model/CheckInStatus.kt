package com.example.silvercareapp.data.model

/**
 * 每日平安打卡状态（对应后端 CheckInResponse）。
 * checkedInToday 决定老人端显示「一键报平安」还是「今日已报平安」。
 */
data class CheckInStatus(
    val checkedInToday: Boolean? = null,
    val checkInAt: String? = null,
    val note: String? = null,
    val lastCheckInDate: String? = null,
    val streakDays: Int? = null,
)
