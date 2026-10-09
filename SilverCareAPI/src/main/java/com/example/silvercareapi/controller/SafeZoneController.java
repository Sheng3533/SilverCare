package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.SafeZoneRequest;
import com.example.silvercareapi.entity.SafeZone;
import com.example.silvercareapi.service.SafeZoneService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/safe-zones")
public class SafeZoneController {

    private final SafeZoneService safeZoneService;

    public SafeZoneController(SafeZoneService safeZoneService) {
        this.safeZoneService = safeZoneService;
    }

    @GetMapping
    public ApiResponse<List<SafeZone>> getSafeZones(@RequestParam(required = false) Long elderId) {
        return ApiResponse.success(safeZoneService.getSafeZones(elderId));
    }

    @PostMapping
    public ApiResponse<SafeZone> addSafeZone(@Valid @RequestBody SafeZoneRequest request) {
        return ApiResponse.success(safeZoneService.addSafeZone(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<SafeZone> updateSafeZone(@PathVariable Long id, @RequestBody SafeZoneRequest request) {
        return ApiResponse.success(safeZoneService.updateSafeZone(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSafeZone(@PathVariable Long id) {
        safeZoneService.deleteSafeZone(id);
        return ApiResponse.success();
    }
}
