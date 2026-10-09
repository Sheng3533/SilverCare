package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "health_data")
@Data
public class HealthData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long elderUserId;

    private Integer heartRate;

    private Integer steps;

    private Integer bloodOxygen;

    private Double sleepHours;

    /** 收缩压（高压）mmHg */
    private Integer bloodPressureHigh;

    /** 舒张压（低压）mmHg */
    private Integer bloodPressureLow;

    /** 血糖 mmol/L */
    private Double bloodGlucose;

    @Column(nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        recordedAt = LocalDateTime.now();
    }
}
