package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "family_relations")
@Data
public class FamilyRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long childUserId;

    @Column(nullable = false)
    private Long elderUserId;

    @Column(nullable = false)
    private String relationName;

    // 子女端针对该老人的告警订阅开关
    private Boolean alertHeartRate = true;
    private Boolean alertFall = true;
    private Boolean alertOffline = true;
    private Boolean alertLowBattery = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
