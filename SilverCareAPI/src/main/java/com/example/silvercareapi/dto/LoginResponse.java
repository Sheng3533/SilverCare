package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private Long userId;
    private String phone;
    private String name;
    private String role;
    private String token;
}
