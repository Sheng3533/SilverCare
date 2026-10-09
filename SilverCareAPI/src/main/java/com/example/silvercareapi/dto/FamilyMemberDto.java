package com.example.silvercareapi.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FamilyMemberDto {
    private Long id;
    private Long childUserId;
    private Long elderUserId;
    private String elderName;
    private String elderPhone;
    private String childName;
    private String childPhone;
    private String relationName;
    private LocalDateTime createdAt;

    private Boolean alertHeartRate;
    private Boolean alertFall;
    private Boolean alertOffline;
    private Boolean alertLowBattery;
}
