package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.Message
import com.example.silvercareapp.data.model.MessageRequest

class MessageRepository {

    suspend fun getMessages(): Result<List<Message>> {
        return try {
            val response = RetrofitClient.api.getMessages()
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(toUserId: Long, content: String): Result<Message> {
        return try {
            val request = MessageRequest(toUserId = toUserId, content = content)
            val response = RetrofitClient.api.sendMessage(request)
            if (response.code == 200 && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markMessageRead(messageId: Long): Result<Unit> {
        return try {
            val response = RetrofitClient.api.markMessageRead(messageId)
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
