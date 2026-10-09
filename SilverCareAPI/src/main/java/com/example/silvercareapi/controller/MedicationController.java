package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.AdherenceResponse;
import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.MedicationLogRequest;
import com.example.silvercareapi.dto.MedicationRequest;
import com.example.silvercareapi.entity.Medication;
import com.example.silvercareapi.entity.MedicationLog;
import com.example.silvercareapi.service.MedicationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/medications")
public class MedicationController {

    private final MedicationService medicationService;

    public MedicationController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @GetMapping
    public ApiResponse<List<Medication>> getMedications(@RequestParam(required = false) Long userId) {
        return ApiResponse.success(medicationService.getMedications(userId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Medication> getMedication(@PathVariable Long id) {
        return ApiResponse.success(medicationService.getMedication(id));
    }

    @PostMapping
    public ApiResponse<Medication> addMedication(@Valid @RequestBody MedicationRequest request) {
        return ApiResponse.success(medicationService.addMedication(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Medication> updateMedication(@PathVariable Long id, @RequestBody MedicationRequest request) {
        return ApiResponse.success(medicationService.updateMedication(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteMedication(@PathVariable Long id) {
        medicationService.deleteMedication(id);
        return ApiResponse.success();
    }

    /** 服药打卡（同一药品同一天覆盖） */
    @PostMapping("/{id}/logs")
    public ApiResponse<MedicationLog> logDose(@PathVariable Long id, @RequestBody MedicationLogRequest request) {
        return ApiResponse.success(medicationService.logDose(id, request));
    }

    /** 今日服药记录 */
    @GetMapping("/logs/today")
    public ApiResponse<List<MedicationLog>> getTodayLogs(@RequestParam(required = false) Long userId) {
        Long resolved = userId != null ? userId : com.example.silvercareapi.utils.CurrentUserContext.getUserId();
        if (resolved == null) {
            throw new RuntimeException("未指定 userId");
        }
        return ApiResponse.success(medicationService.getTodayLogs(resolved));
    }

    /** 用药依从率统计，默认近 7 天 */
    @GetMapping("/adherence")
    public ApiResponse<AdherenceResponse> getAdherence(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer days) {
        Long resolved = userId != null ? userId : com.example.silvercareapi.utils.CurrentUserContext.getUserId();
        if (resolved == null) {
            throw new RuntimeException("未指定 userId");
        }
        return ApiResponse.success(medicationService.getAdherence(resolved, days));
    }
}
