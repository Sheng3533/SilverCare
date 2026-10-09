package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.HealthData
import com.example.silvercareapp.data.model.HealthDataRequest
import com.example.silvercareapp.data.model.WeeklyReport

class HealthRepository {

    suspend fun getLatestHealth(elderId: Long): Result<HealthData> {
        return try {
            val response = RetrofitClient.api.getLatestHealth(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getHealthHistory(elderId: Long): Result<List<HealthData>> {
        return try {
            val response = RetrofitClient.api.getHealthHistory(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeeklyReport(elderId: Long): Result<WeeklyReport> {
        return try {
            val response = RetrofitClient.api.getWeeklyReport(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordHealth(
        elderUserId: Long,
        heartRate: Int?,
        steps: Int?,
        bloodOxygen: Int?,
        sleepHours: Double?,
        bloodPressureHigh: Int? = null,
        bloodPressureLow: Int? = null,
        bloodGlucose: Double? = null
    ): Result<HealthData> {
        return try {
            val response = RetrofitClient.api.recordHealth(
                HealthDataRequest(
                    elderUserId = elderUserId,
                    heartRate = heartRate,
                    steps = steps,
                    bloodOxygen = bloodOxygen,
                    sleepHours = sleepHours,
                    bloodPressureHigh = bloodPressureHigh,
                    bloodPressureLow = bloodPressureLow,
                    bloodGlucose = bloodGlucose
                )
            )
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
