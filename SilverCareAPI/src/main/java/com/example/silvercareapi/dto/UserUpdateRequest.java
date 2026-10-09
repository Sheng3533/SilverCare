package com.example.silvercareapi.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String name;
    private String avatar;
    private String phone;
}
