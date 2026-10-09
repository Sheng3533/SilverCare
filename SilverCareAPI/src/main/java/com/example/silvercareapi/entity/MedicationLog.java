package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "medication_logs",
    uniqueConstraints = @UniqueConstraint(columnNames = {"medication_id", "scheduled_date"})
)
@Data
public class MedicationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medication_id", nullable = false)
    private Long medicationId;

    @Column(nullable = false)
    private Long userId;

    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DoseStatus status;

    private LocalDateTime takenAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (scheduledDate == null) {
            scheduledDate = LocalDate.now();
        }
        if (status == DoseStatus.TAKEN && takenAt == null) {
            takenAt = LocalDateTime.now();
        }
    }

    public enum DoseStatus {
        TAKEN, MISSED
    }
}
