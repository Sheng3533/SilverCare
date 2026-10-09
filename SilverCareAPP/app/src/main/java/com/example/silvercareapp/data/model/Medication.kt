package com.example.silvercareapp.data.model

data class Medication(
    val id: Long?,
    val userId: Long,
    val name: String,
    val dose: String?,
    val frequency: String?,
    val indication: String?,
    val reminderTime: String?,
    val isEnabled: Boolean?,
    val remainingDays: Int?,
    // 剩余药量（片/袋），由服药打卡递减；null 表示不追踪
    val remainingDoses: Int? = null,
    // 低药量阈值，剩余 <= 该值时提醒家属续方
    val lowStockThreshold: Int? = null,
    // 最近操作人（多家属协同审计）
    val operatorId: Long? = null,
    val lastModifiedByName: String? = null,
    val updatedAt: String? = null,
    val createdAt: String?
)
