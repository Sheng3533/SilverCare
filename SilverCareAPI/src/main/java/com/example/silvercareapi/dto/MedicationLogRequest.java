package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class MedicationLogRequest {
    /** TAKEN 已服 / MISSED 漏服 */
    private String status;

    /** 计划服药日期，格式 yyyy-MM-dd，为空则默认今天 */
    private String scheduledDate;
}
