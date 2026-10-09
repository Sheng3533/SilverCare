package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日平安打卡：老人每天点一次「报平安」，子女端据此判断老人今日是否有活动迹象。
 * 同一用户同一天只保留一条记录（重复打卡为幂等更新，不会产生多条）。
 */
@Entity
@Table(name = "daily_check_ins")
@Data
public class DailyCheckIn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    /** 打卡归属日期（按自然日归集） */
    @Column(nullable = false)
    private LocalDate checkInDate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime checkInAt;

    /** 老人可选留言，例如「今天挺好的」 */
    @Column(length = 200)
    private String note;

    @PrePersist
    protected void onCreate() {
        if (checkInAt == null) {
            checkInAt = LocalDateTime.now();
        }
        if (checkInDate == null) {
            checkInDate = LocalDate.now();
        }
    }
}
