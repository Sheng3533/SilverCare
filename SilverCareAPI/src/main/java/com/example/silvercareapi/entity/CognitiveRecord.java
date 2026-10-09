package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认知训练记录：老人完成一局认知小游戏（记忆配对 / 算数达人 / 数字记忆）后落库一条。
 * 用于老人端展示训练历史与最佳成绩，也让子女端了解老人认知训练参与度（家庭协作）。
 */
@Entity
@Table(name = "cognitive_records")
@Data
public class CognitiveRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 参与训练的老人用户 ID */
    @Column(nullable = false)
    private Long elderUserId;

    /** 游戏类型：MEMORY（记忆配对）/ ARITHMETIC（算数达人）/ DIGIT（数字记忆） */
    @Column(nullable = false, length = 32)
    private String gameType;

    /** 本局得分 */
    @Column(nullable = false)
    private Integer score;

    /** 本局满分 */
    @Column(nullable = false)
    private Integer maxScore;

    /** 本局用时（秒） */
    private Integer durationSeconds;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (score == null) {
            score = 0;
        }
        if (maxScore == null) {
            maxScore = 0;
        }
        if (durationSeconds == null) {
            durationSeconds = 0;
        }
    }
}
