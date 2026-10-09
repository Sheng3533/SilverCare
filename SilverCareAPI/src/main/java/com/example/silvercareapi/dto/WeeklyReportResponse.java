package com.example.silvercareapi.dto;

import lombok.Data;

/**
 * 健康周报：按自然周（周一~周日）聚合健康数据。
 * 无数据时各指标为 null，由前端显示「—」，不返回假的 0。
 */
@Data
public class WeeklyReportResponse {

    private String weekStart;
    private String weekEnd;
    private Boolean hasData;
    /** 本周有记录的天数 */
    private Integer recordDays;
    private Integer totalRecords;
    private Integer avgHeartRate;
    private Integer maxHeartRate;
    private Integer minHeartRate;
    private Integer anomalyCount;
    private Long totalSteps;
    private Integer avgSteps;
    private Integer avgBloodOxygen;
    private Double avgSleepHours;
    private Integer avgBloodPressureHigh;
    private Integer avgBloodPressureLow;
    private Double avgBloodGlucose;
}
