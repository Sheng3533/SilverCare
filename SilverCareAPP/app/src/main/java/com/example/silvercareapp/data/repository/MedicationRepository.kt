package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.AdherenceStats
import com.example.silvercareapp.data.model.Medication
import com.example.silvercareapp.data.model.MedicationLog
import com.example.silvercareapp.data.model.MedicationLogRequest
import com.example.silvercareapp.data.model.MedicationRequest

class MedicationRepository {

    suspend fun updateMedication(id: Long, request: MedicationRequest): Result<Medication> {
        return try {
            val response = RetrofitClient.api.updateMedication(id, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    suspend fun getMedications(userId: Long?): Result<List<Medication>> {
        return try {
            val response = RetrofitClient.api.getMedications(userId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addMedication(request: MedicationRequest): Result<Medication> {
        return try {
            val response = RetrofitClient.api.addMedication(request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMedication(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.deleteMedication(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logDose(medicationId: Long, status: String, scheduledDate: String? = null): Result<MedicationLog> {
        return try {
            val response = RetrofitClient.api.logMedicationDose(
                medicationId,
                MedicationLogRequest(status = status, scheduledDate = scheduledDate)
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

    suspend fun getTodayLogs(userId: Long?): Result<List<MedicationLog>> {
        return try {
            val response = RetrofitClient.api.getTodayMedicationLogs(userId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdherence(userId: Long?, days: Int = 7): Result<AdherenceStats> {
        return try {
            val response = RetrofitClient.api.getAdherence(userId, days)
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
