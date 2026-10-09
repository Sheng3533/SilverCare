package com.example.silvercareapi.dto;

import com.example.silvercareapi.entity.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;
    private Long userId;
    private String phone;
    private String name;
    private User.Role role;
    private String avatar;
    private LocalDateTime createdAt;
}
