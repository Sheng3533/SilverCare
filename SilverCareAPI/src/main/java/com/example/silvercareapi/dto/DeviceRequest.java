package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeviceRequest {
    @NotNull(message = "老人用户ID不能为空")
    private Long elderUserId;

    @NotBlank(message = "设备名称不能为空")
    private String deviceName;

    @NotBlank(message = "设备序列号不能为空")
    private String deviceSn;

    private String deviceType;
    private Integer batteryLevel;
    private Boolean isOnline;
    private String firmwareVersion;
}
