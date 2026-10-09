package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.CognitiveRecord
import com.example.silvercareapp.data.model.CognitiveRecordRequest
import com.example.silvercareapp.data.model.CognitiveSummary

class CognitiveRepository {

    suspend fun getRecords(elderId: Long?): Result<List<CognitiveRecord>> {
        return try {
            val response = RetrofitClient.api.getCognitiveRecords(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSummary(elderId: Long?): Result<CognitiveSummary> {
        return try {
            val response = RetrofitClient.api.getCognitiveSummary(elderId)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun record(request: CognitiveRecordRequest): Result<CognitiveRecord> {
        return try {
            val response = RetrofitClient.api.createCognitiveRecord(request)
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
