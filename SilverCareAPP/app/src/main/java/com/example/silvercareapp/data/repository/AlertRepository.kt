package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.Alert
import com.example.silvercareapp.data.model.AlertRequest

class AlertRepository {

    suspend fun getAlerts(): Result<List<Alert>> {
        return try {
            val response = RetrofitClient.api.getAlerts()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAlertRead(id: Long): Result<Alert> {
        return try {
            val response = RetrofitClient.api.markAlertRead(id)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markAlertHandled(id: Long): Result<Alert> {
        return try {
            val response = RetrofitClient.api.markAlertHandled(id)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createAlert(
        elderUserId: Long,
        childUserId: Long?,
        alertType: String,
        title: String,
        content: String?
    ): Result<Alert> {
        return try {
            val response = RetrofitClient.api.createAlert(
                AlertRequest(elderUserId, childUserId, alertType, title, content)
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
