package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.TimelineItem

class TimelineRepository {

    suspend fun getTimeline(elderId: Long, limit: Int = 20): Result<List<TimelineItem>> {
        return try {
            val response = RetrofitClient.api.getTimeline(elderId, limit)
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
