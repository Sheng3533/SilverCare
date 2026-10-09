package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.MedicalRecord
import com.example.silvercareapp.data.model.MedicalRecordRequest

class MedicalRecordRepository {

    suspend fun getRecords(elderId: Long): Result<List<MedicalRecord>> {
        return try {
            val response = RetrofitClient.api.getMedicalRecords(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createRecord(request: MedicalRecordRequest): Result<MedicalRecord> {
        return try {
            val response = RetrofitClient.api.createMedicalRecord(request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateRecord(id: Long, request: MedicalRecordRequest): Result<MedicalRecord> {
        return try {
            val response = RetrofitClient.api.updateMedicalRecord(id, request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.deleteMedicalRecord(id)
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
