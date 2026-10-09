package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class HealthDataRequest {
    /** 归属老人；为空时由后端回落到当前登录用户 */
    private Long elderUserId;

    private Integer heartRate;
    private Integer steps;
    private Integer bloodOxygen;
    private Double sleepHours;
    private Integer bloodPressureHigh;
    private Integer bloodPressureLow;
    private Double bloodGlucose;
}
