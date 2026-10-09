package com.example.silvercareapp.data.model

/** 认知训练记录（记忆配对 / 算数达人 / 数字记忆） */
data class CognitiveRecord(
    val id: Long = 0,
    val elderUserId: Long? = null,
    val gameType: String = "",
    val score: Int = 0,
    val maxScore: Int = 0,
    val durationSeconds: Int = 0,
    val createdAt: String? = null,
)

/** 认知训练记录上报请求。elderUserId 可空：老人端本人训练时由后端按登录用户兜底。 */
data class CognitiveRecordRequest(
    val elderUserId: Long? = null,
    val gameType: String,
    val score: Int,
    val maxScore: Int,
    val durationSeconds: Int,
)

/** 认知训练汇总 */
data class CognitiveSummary(
    val totalSessions: Int = 0,
    val todaySessions: Int = 0,
    val lastPlayedAt: String? = null,
    val games: List<GameBest> = emptyList(),
) {
    data class GameBest(
        val gameType: String = "",
        val bestScore: Int? = null,
        val maxScore: Int? = null,
        val sessions: Int = 0,
    )
}
