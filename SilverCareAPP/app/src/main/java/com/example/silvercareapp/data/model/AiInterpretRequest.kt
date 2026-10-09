package com.example.silvercareapp.data.model

/**
 * 健康异常 AI 解读请求。
 * type  解读场景（如 HEALTH / ALERT），后端据此定制提示词；
 * content 需要解读的原始数据文本（前端组装好的中文描述）。
 */
data class AiInterpretRequest(
    val type: String? = null,
    val content: String
)
