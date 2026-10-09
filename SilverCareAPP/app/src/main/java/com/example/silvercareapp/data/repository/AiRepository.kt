package com.example.silvercareapp.data.repository

import com.example.silvercareapp.data.api.RetrofitClient
import com.example.silvercareapp.data.model.AiInterpretRequest

/**
 * 健康异常 AI 解读仓库。
 * 调用后端 /api/ai/interpret，后端转发到本地 ollama 模型（免费）。
 */
class AiRepository {

    suspend fun interpret(type: String?, content: String): Result<String> {
        return try {
            val response = RetrofitClient.api.interpret(AiInterpretRequest(type, content))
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
