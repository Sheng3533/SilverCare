package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "safe_zones")
@Data
public class SafeZone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long elderUserId;

    @Column(nullable = false)
    private String name;

    /** 圆心纬度 */
    private Double latitude;

    /** 圆心经度 */
    private Double longitude;

    /** 半径（米） */
    private Integer radiusMeters = 500;

    /** 地址备注（如「家」「小区」） */
    private String address;

    private Boolean enabled = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (enabled == null) enabled = true;
        if (radiusMeters == null) radiusMeters = 500;
    }
}
