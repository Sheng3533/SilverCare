package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 认知训练记录请求。elderUserId 可选：老人端本人玩时无需传，由后端按登录用户兜底。
 */
@Data
public class CognitiveRecordRequest {

    /** 归属老人 ID（子女端代老人记录时传；老人端可省略） */
    private Long elderUserId;

    /** 游戏类型：MEMORY / ARITHMETIC / DIGIT */
    @NotBlank(message = "游戏类型不能为空")
    private String gameType;

    private Integer score;

    private Integer maxScore;

    private Integer durationSeconds;
}
