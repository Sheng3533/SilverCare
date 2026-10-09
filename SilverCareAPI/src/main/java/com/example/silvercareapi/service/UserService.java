package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.*;
import com.example.silvercareapi.entity.ElderProfile;
import com.example.silvercareapi.entity.User;
import com.example.silvercareapi.repository.ElderProfileRepository;
import com.example.silvercareapi.repository.UserRepository;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ElderProfileRepository elderProfileRepository;

    public UserService(UserRepository userRepository, ElderProfileRepository elderProfileRepository) {
        this.userRepository = userRepository;
        this.elderProfileRepository = elderProfileRepository;
    }

    @Transactional
    public UserDto register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("手机号已注册");
        }
        User user = new User();
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());
        user.setName(request.getName());
        user.setRole(User.Role.valueOf(request.getRole().toUpperCase()));
        userRepository.save(user);

        // 老人用户注册时同时创建健康档案
        if (user.getRole() == User.Role.ELDER) {
            ElderProfile profile = new ElderProfile();
            profile.setUserId(user.getId());
            profile.setGender(request.getGender());
            profile.setAge(request.getAge());
            profile.setHeight(request.getHeight());
            profile.setWeight(request.getWeight());
            profile.setBloodType(request.getBloodType());
            profile.setMedicalHistory(request.getMedicalHistory());
            profile.setCurrentMedications(request.getCurrentMedications());
            profile.setAllergies(request.getAllergies());
            profile.setEmergencyContactName(request.getEmergencyContactName());
            profile.setEmergencyContactPhone(request.getEmergencyContactPhone());
            elderProfileRepository.save(profile);
        }

        return toDto(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!user.getPassword().equals(request.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setPhone(user.getPhone());
        response.setName(user.getName());
        response.setRole(user.getRole().name());
        response.setToken(UUID.randomUUID().toString());
        return response;
    }

    public UserDto getCurrentUser() {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        return getUserById(userId);
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return toDto(user);
    }

    @Transactional
    public UserDto updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        userRepository.save(user);
        return toDto(user);
    }

    public ElderProfileDto getElderProfile(Long userId) {
        ElderProfile profile = elderProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    ElderProfile empty = new ElderProfile();
                    empty.setUserId(userId);
                    return empty;
                });
        return toElderProfileDto(profile);
    }

    @Transactional
    public ElderProfileDto updateElderProfile(Long userId, ElderProfileRequest request) {
        ElderProfile profile = elderProfileRepository.findByUserId(userId)
                .orElseGet(() -> {
                    ElderProfile newProfile = new ElderProfile();
                    newProfile.setUserId(userId);
                    return newProfile;
                });
        if (request.getAge() != null) profile.setAge(request.getAge());
        if (request.getGender() != null) profile.setGender(request.getGender());
        if (request.getHeight() != null) profile.setHeight(request.getHeight());
        if (request.getWeight() != null) profile.setWeight(request.getWeight());
        if (request.getBloodType() != null) profile.setBloodType(request.getBloodType());
        if (request.getAddress() != null) profile.setAddress(request.getAddress());
        if (request.getEmergencyContactName() != null) profile.setEmergencyContactName(request.getEmergencyContactName());
        if (request.getEmergencyContactPhone() != null) profile.setEmergencyContactPhone(request.getEmergencyContactPhone());
        if (request.getMedicalHistory() != null) profile.setMedicalHistory(request.getMedicalHistory());
        if (request.getCurrentMedications() != null) profile.setCurrentMedications(request.getCurrentMedications());
        if (request.getAllergies() != null) profile.setAllergies(request.getAllergies());
        ElderProfile saved = elderProfileRepository.save(profile);
        return toElderProfileDto(saved);
    }

    private ElderProfileDto toElderProfileDto(ElderProfile profile) {
        ElderProfileDto dto = new ElderProfileDto();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUserId());
        dto.setAge(profile.getAge());
        dto.setGender(profile.getGender());
        dto.setHeight(profile.getHeight());
        dto.setWeight(profile.getWeight());
        dto.setBloodType(profile.getBloodType());
        dto.setAddress(profile.getAddress());
        dto.setEmergencyContactName(profile.getEmergencyContactName());
        dto.setEmergencyContactPhone(profile.getEmergencyContactPhone());
        dto.setMedicalHistory(profile.getMedicalHistory());
        dto.setCurrentMedications(profile.getCurrentMedications());
        dto.setAllergies(profile.getAllergies());
        return dto;
    }

    public Optional<User> findByPhone(String phone) {
        return userRepository.findByPhone(phone);
    }

    private UserDto toDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUserId(user.getId());
        dto.setPhone(user.getPhone());
        dto.setName(user.getName());
        dto.setRole(user.getRole());
        dto.setAvatar(user.getAvatar());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
