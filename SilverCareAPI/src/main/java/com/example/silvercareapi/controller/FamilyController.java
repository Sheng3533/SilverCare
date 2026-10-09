package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.FamilyAlertSettingsRequest;
import com.example.silvercareapi.dto.FamilyMemberDto;
import com.example.silvercareapi.dto.FamilyMemberRequest;
import com.example.silvercareapi.dto.FamilyOverviewItem;
import com.example.silvercareapi.service.FamilyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/family")
public class FamilyController {

    private final FamilyService familyService;

    public FamilyController(FamilyService familyService) {
        this.familyService = familyService;
    }

    @GetMapping
    public ApiResponse<List<FamilyMemberDto>> getFamily() {
        return ApiResponse.success(familyService.getMyFamilyMembers());
    }

    @PostMapping
    public ApiResponse<FamilyMemberDto> addFamily(@Valid @RequestBody FamilyMemberRequest request) {
        return ApiResponse.success(familyService.addFamilyMember(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<FamilyMemberDto> getFamilyRelation(@PathVariable Long id) {
        return ApiResponse.success(familyService.getFamilyRelation(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> removeFamily(@PathVariable Long id) {
        familyService.removeFamilyRelation(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/alert-settings")
    public ApiResponse<FamilyMemberDto> updateAlertSettings(@PathVariable Long id, @RequestBody FamilyAlertSettingsRequest request) {
        return ApiResponse.success(familyService.updateAlertSettings(id, request));
    }

    /** 多老人健康总览（子女端首页聚合） */
    @GetMapping("/overview")
    public ApiResponse<List<FamilyOverviewItem>> getOverview() {
        return ApiResponse.success(familyService.getOverview());
    }
}
