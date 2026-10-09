package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "角色不能为空")
    private String role;

    // 个人信息
    private String gender;
    private Integer age;
    private Integer height;
    private Integer weight;
    private String bloodType;

    // 健康档案
    private String medicalHistory;
    private String currentMedications;
    private String allergies;
    private String emergencyContactName;
    private String emergencyContactPhone;
}
