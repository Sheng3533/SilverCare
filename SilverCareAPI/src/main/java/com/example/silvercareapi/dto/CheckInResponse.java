package com.example.silvercareapi.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 平安打卡状态。同时用于「打卡」返回值和「查询今日状态」返回值：
 * 前端据 checkedInToday 决定显示「已报平安」还是「一键报平安」按钮。
 */
@Data
public class CheckInResponse {

    /** 今天是否已打卡 */
    private Boolean checkedInToday;

    /** 今天打卡时间（未打卡为 null） */
    private LocalDateTime checkInAt;

    /** 今天打卡留言（未打卡为 null） */
    private String note;

    /** 最近一次打卡日期（从未打卡为 null） */
    private LocalDate lastCheckInDate;

    /** 连续打卡天数：今天已打卡则含今天；今天未打但从昨天起连续，也照实累计 */
    private Integer streakDays;
}
