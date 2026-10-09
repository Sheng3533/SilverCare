package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.Feedback
import com.example.silvercareapp.data.model.FeedbackRequest

class FeedbackRepository {

    suspend fun getMyFeedbacks(): Result<List<Feedback>> {
        return try {
            val response = RetrofitClient.api.getMyFeedbacks()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitFeedback(content: String, contact: String? = null): Result<Feedback> {
        return try {
            val response = RetrofitClient.api.submitFeedback(
                FeedbackRequest(content = content, contact = contact)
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
