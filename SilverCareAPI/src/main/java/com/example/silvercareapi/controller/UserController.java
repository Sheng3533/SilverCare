package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.ElderProfileDto;
import com.example.silvercareapi.dto.ElderProfileRequest;
import com.example.silvercareapi.dto.UserDto;
import com.example.silvercareapi.dto.UserUpdateRequest;
import com.example.silvercareapi.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDto> getUser(@PathVariable Long id) {
        return ApiResponse.success(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserDto> updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        return ApiResponse.success(userService.updateUser(id, request));
    }

    @GetMapping("/{id}/profile")
    public ApiResponse<ElderProfileDto> getElderProfile(@PathVariable Long id) {
        return ApiResponse.success(userService.getElderProfile(id));
    }

    @PutMapping("/{id}/profile")
    public ApiResponse<ElderProfileDto> updateElderProfile(@PathVariable Long id, @RequestBody ElderProfileRequest request) {
        return ApiResponse.success(userService.updateElderProfile(id, request));
    }
}
