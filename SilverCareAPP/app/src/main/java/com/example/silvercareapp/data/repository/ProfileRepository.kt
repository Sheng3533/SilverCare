package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.ElderProfile
import com.example.silvercareapp.data.model.ElderProfileRequest

class ProfileRepository {

    suspend fun getElderProfile(userId: Long): Result<ElderProfile> {
        return try {
            val response = RetrofitClient.api.getElderProfile(userId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateElderProfile(userId: Long, request: ElderProfileRequest): Result<ElderProfile> {
        return try {
            val response = RetrofitClient.api.updateElderProfile(userId, request)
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
