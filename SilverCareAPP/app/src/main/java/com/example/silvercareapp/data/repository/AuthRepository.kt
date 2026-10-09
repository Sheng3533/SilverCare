package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.LoginRequest
import com.example.silvercareapp.data.model.RegisterRequest
import com.example.silvercareapp.data.model.User
import com.example.silvercareapp.data.model.UserUpdateRequest

class AuthRepository {

    suspend fun login(phone: String, password: String): Result<User> {
        return try {
            val response = RetrofitClient.api.login(LoginRequest(phone, password))
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message ?: "Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(
        phone: String,
        password: String,
        name: String,
        role: String,
        gender: String = "",
        age: String = "",
        height: String = "",
        weight: String = "",
        bloodType: String = "",
        medicalHistory: String = "",
        currentMedications: String = "",
        allergies: String = "",
        emergencyContactName: String = "",
        emergencyContactPhone: String = "",
    ): Result<User> {
        return try {
            val request = RegisterRequest(
                phone = phone,
                password = password,
                name = name,
                role = role,
                gender = gender.ifEmpty { null },
                age = age.toIntOrNull(),
                height = height.toIntOrNull(),
                weight = weight.toIntOrNull(),
                bloodType = bloodType.ifEmpty { null },
                medicalHistory = medicalHistory.ifEmpty { null },
                currentMedications = currentMedications.ifEmpty { null },
                allergies = allergies.ifEmpty { null },
                emergencyContactName = emergencyContactName.ifEmpty { null },
                emergencyContactPhone = emergencyContactPhone.ifEmpty { null },
            )
            val response = RetrofitClient.api.register(request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(): Result<User> {
        return try {
            val response = RetrofitClient.api.getMe()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(userId: Long, name: String, phone: String? = null): Result<User> {
        return try {
            val response = RetrofitClient.api.updateUser(userId, UserUpdateRequest(name = name, phone = phone?.ifEmpty { null }))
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
