package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.SafeZone
import com.example.silvercareapp.data.model.SafeZoneRequest

class SafeZoneRepository {

    suspend fun getSafeZones(elderId: Long? = null): Result<List<SafeZone>> {
        return try {
            val response = RetrofitClient.api.getSafeZones(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addSafeZone(request: SafeZoneRequest): Result<SafeZone> {
        return try {
            val response = RetrofitClient.api.addSafeZone(request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSafeZone(id: Long, request: SafeZoneRequest): Result<SafeZone> {
        return try {
            val response = RetrofitClient.api.updateSafeZone(id, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteSafeZone(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.deleteSafeZone(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
