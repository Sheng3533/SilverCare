package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class DeviceSettingsRequest {
    private Boolean heartRateMonitor;
    private Boolean fallDetection;
    private Boolean sleepMonitor;
    private Boolean gpsLocation;
    private Boolean sosCall;
    private Boolean callAlert;
    private Boolean medicationVibration;
    private Boolean raiseToWake;
    private Integer fallSensitivity;
}
