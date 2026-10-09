package com.example.silvercareapi.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "elder_profiles")
@Data
public class ElderProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private Integer age;

    private String gender;

    private Integer height;

    private Integer weight;

    private String bloodType;

    private String address;

    private String emergencyContactName;

    private String emergencyContactPhone;

    @Column(length = 2000)
    private String medicalHistory;

    @Column(length = 2000)
    private String currentMedications;

    @Column(length = 2000)
    private String allergies;
}
