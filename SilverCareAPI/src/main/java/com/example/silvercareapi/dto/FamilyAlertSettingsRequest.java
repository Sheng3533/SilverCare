package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class FamilyAlertSettingsRequest {
    private Boolean alertHeartRate;
    private Boolean alertFall;
    private Boolean alertOffline;
    private Boolean alertLowBattery;
}
