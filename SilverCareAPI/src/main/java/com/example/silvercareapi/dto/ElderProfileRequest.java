package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class ElderProfileRequest {

    private Integer age;
    private String gender;
    private Integer height;
    private Integer weight;
    private String bloodType;
    private String address;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String medicalHistory;
    private String currentMedications;
    private String allergies;
}
