package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 就医 / 复诊记录：老人每次就诊后由家属或本人登记，便于子女端掌握就诊历史与复诊时间。
 */
@Entity
@Table(name = "medical_records")
@Data
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long elderUserId;

    /** 就诊医院 */
    @Column(nullable = false)
    private String hospital;

    /** 就诊科室 */
    private String department;

    /** 接诊医生 */
    private String doctor;

    /** 诊断结论 */
    @Column(length = 1000)
    private String diagnosis;

    /** 就诊日期（yyyy-MM-dd） */
    @Column(nullable = false)
    private LocalDate visitDate;

    /** 复诊日期（yyyy-MM-dd），可空 */
    private LocalDate nextVisitDate;

    /** 用药 / 医嘱备注 */
    @Column(length = 1000)
    private String note;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
