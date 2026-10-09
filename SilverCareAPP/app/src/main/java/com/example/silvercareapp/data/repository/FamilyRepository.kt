package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.FamilyAlertSettingsRequest
import com.example.silvercareapp.data.model.FamilyMember
import com.example.silvercareapp.data.model.FamilyMemberRequest
import com.example.silvercareapp.data.model.FamilyOverviewItem

class FamilyRepository {

    suspend fun getFamilyMembers(): Result<List<FamilyMember>> {
        return try {
            val response = RetrofitClient.api.getFamilyMembers()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOverview(): Result<List<FamilyOverviewItem>> {
        return try {
            val response = RetrofitClient.api.getOverview()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addFamilyMember(elderPhone: String, relationName: String): Result<FamilyMember> {
        return try {
            val response = RetrofitClient.api.addFamilyMember(FamilyMemberRequest(elderPhone, relationName))
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFamilyMember(id: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.removeFamilyMember(id)
            if (response.code == 200) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAlertSettings(id: Long, request: FamilyAlertSettingsRequest): Result<FamilyMember> {
        return try {
            val response = RetrofitClient.api.updateAlertSettings(id, request)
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
