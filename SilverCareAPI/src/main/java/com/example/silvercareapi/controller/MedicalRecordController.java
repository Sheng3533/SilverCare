package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.MedicalRecordRequest;
import com.example.silvercareapi.entity.MedicalRecord;
import com.example.silvercareapi.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @GetMapping
    public ApiResponse<List<MedicalRecord>> getRecords(@RequestParam Long elderId) {
        return ApiResponse.success(medicalRecordService.getRecords(elderId));
    }

    @GetMapping("/{id}")
    public ApiResponse<MedicalRecord> getRecord(@PathVariable Long id) {
        return ApiResponse.success(medicalRecordService.getRecord(id));
    }

    @PostMapping
    public ApiResponse<MedicalRecord> createRecord(@Valid @RequestBody MedicalRecordRequest request) {
        return ApiResponse.success(medicalRecordService.createRecord(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<MedicalRecord> updateRecord(@PathVariable Long id, @Valid @RequestBody MedicalRecordRequest request) {
        return ApiResponse.success(medicalRecordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteRecord(@PathVariable Long id) {
        medicalRecordService.deleteRecord(id);
        return ApiResponse.success();
    }
}
