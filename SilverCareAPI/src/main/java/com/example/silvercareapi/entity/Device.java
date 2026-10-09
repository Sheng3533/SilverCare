package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "devices")
@Data
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long elderUserId;

    @Column(nullable = false)
    private String deviceName;

    @Column(unique = true, nullable = false)
    private String deviceSn;

    private String deviceType;

    private Integer batteryLevel;

    private Boolean isOnline;

    private String firmwareVersion;

    // 设备功能开关（下发至设备端生效）
    private Boolean heartRateMonitor = true;
    private Boolean fallDetection = true;
    private Boolean sleepMonitor = true;
    private Boolean gpsLocation = false;
    private Boolean sosCall = true;
    private Boolean callAlert = true;
    private Boolean medicationVibration = true;
    private Boolean raiseToWake = true;
    private Integer fallSensitivity = 1;

    /** 最近上报的 GPS 纬度 */
    private Double latitude;

    /** 最近上报的 GPS 经度 */
    private Double longitude;

    /** 最近位置上报时间 */
    private LocalDateTime lastLocationAt;

    /** 设备最近一次心跳/状态上报时间（用于离线判定） */
    private LocalDateTime lastSeen;

    @Column(nullable = false, updatable = false)
    private LocalDateTime boundAt;

    @PrePersist
    protected void onCreate() {
        boundAt = LocalDateTime.now();
    }
}
