package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "medications")
@Data
public class Medication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String name;

    private String dose;

    private String frequency;

    private String indication;

    private LocalTime reminderTime;

    private Boolean isEnabled = true;

    private Integer remainingDays;

    /** 剩余剂量（片/袋数），每次服药打卡递减；null 表示不追踪 */
    private Integer remainingDoses;

    /** 低药量阈值，剩余 <= 该值时提醒家属续方 */
    private Integer lowStockThreshold = 3;

    /** 最近操作人 ID（多家属协同审计用） */
    private Long operatorId;

    /** 最近操作人姓名（冗余存储，便于前端直接展示「由 XX 修改」） */
    private String lastModifiedByName;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
