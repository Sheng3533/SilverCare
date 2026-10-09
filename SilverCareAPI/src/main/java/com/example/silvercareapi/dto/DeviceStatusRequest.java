package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class DeviceStatusRequest {
    private Integer batteryLevel;
    private Boolean isOnline;
    private String firmwareVersion;
}
