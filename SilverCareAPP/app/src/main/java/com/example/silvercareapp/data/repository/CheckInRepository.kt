package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.CheckInRequest
import com.example.silvercareapp.data.model.CheckInStatus

class CheckInRepository {

    /** 平安打卡（当前登录用户，当天幂等） */
    suspend fun checkIn(note: String? = null): Result<CheckInStatus> {
        return try {
            val response = RetrofitClient.api.checkIn(CheckInRequest(note = note))
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 当前用户今日打卡状态 */
    suspend fun getMyToday(): Result<CheckInStatus> {
        return try {
            val response = RetrofitClient.api.getMyCheckInToday()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** 指定老人今日打卡状态（子女端） */
    suspend fun getToday(userId: Long): Result<CheckInStatus> {
        return try {
            val response = RetrofitClient.api.getCheckInToday(userId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
