package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Data
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long elderUserId;

    private Long childUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType alertType;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String content;

    private Boolean isRead;

    private Boolean isHandled;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        isRead = false;
        isHandled = false;
    }

    public enum AlertType {
        SOS, HEART_RATE, BLOOD_PRESSURE, BLOOD_OXYGEN, BLOOD_GLUCOSE, FALL, DEVICE_OFFLINE, LOW_BATTERY, WEEKLY_REPORT, GEOFENCE, LOW_MEDICATION, MISSING_CHECKIN
    }
}
