package com.example.silvercareapp.data.model

/**
 * 位置上报请求（手环 GPS 上报，自动触发电子围栏越界检测）。
 */
data class LocationRequest(
    val latitude: Double,
    val longitude: Double,
)
