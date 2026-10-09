package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class MedicationRequest {
    private Long userId;
    private String name;
    private String dose;
    private String frequency;
    private String indication;
    private String reminderTime;
    private Boolean isEnabled;
    private Integer remainingDays;
    private Integer remainingDoses;
    private Integer lowStockThreshold;
}
