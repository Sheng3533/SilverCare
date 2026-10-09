package com.example.silvercareapi.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FamilyOverviewItem {
    private Long elderUserId;
    private String elderName;
    private String relationName;
    private Integer heartRate;
    private Integer bloodOxygen;
    private Integer steps;
    private Boolean deviceOnline;
    private Integer unhandledAlerts;
    private LocalDateTime lastHealthAt;
    private Boolean hasAbnormal;

    /** 老人今日是否已平安打卡（子女端首页展示「已报平安 / 今日未打卡」） */
    private Boolean checkInToday;

    /** 老人连续打卡天数 */
    private Integer checkInStreak;
}
