package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.HealthDataRequest;
import com.example.silvercareapi.dto.WeeklyReportResponse;
import com.example.silvercareapi.entity.Device;
import com.example.silvercareapi.entity.HealthData;
import com.example.silvercareapi.repository.DeviceRepository;
import com.example.silvercareapi.service.HealthDataService;
import com.example.silvercareapi.utils.CurrentUserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final HealthDataService healthDataService;
    private final DeviceRepository deviceRepository;

    public HealthController(HealthDataService healthDataService, DeviceRepository deviceRepository) {
        this.healthDataService = healthDataService;
        this.deviceRepository = deviceRepository;
    }

    @GetMapping("/latest")
    public ApiResponse<HealthData> getLatest(@RequestParam Long elderId) {
        return ApiResponse.success(healthDataService.getLatestHealthData(elderId));
    }

    @GetMapping("/history")
    public ApiResponse<List<HealthData>> getHistory(@RequestParam Long elderId) {
        return ApiResponse.success(healthDataService.getHealthHistory(elderId));
    }

    /**
     * 手动记录健康数据。归属老人解析优先级：
     * query 参数 elderId → 请求体 elderUserId → 当前登录用户（X-User-Id）。
     * 原先 elderId 为必填 query 参数，而 App 端只在 body 里带 elderUserId，导致老人端「记录健康数据」一直 500。
     */
    @PostMapping
    public ApiResponse<HealthData> recordHealth(@RequestParam(required = false) Long elderId,
                                                @Valid @RequestBody HealthDataRequest request) {
        Long resolvedElderId = elderId != null ? elderId
                : (request.getElderUserId() != null ? request.getElderUserId() : CurrentUserContext.getUserId());
        if (resolvedElderId == null) {
            throw new RuntimeException("缺少归属老人：请传入 elderId 或先登录");
        }
        return ApiResponse.success(healthDataService.recordHealthData(resolvedElderId, request));
    }

    /** 手环网关自动上报：设备 ID -> 解析绑定老人 -> 记录健康数据（含阈值告警），无需人工录入 */
    @PostMapping("/device-report")
    public ApiResponse<HealthData> deviceReport(@RequestParam Long deviceId, @Valid @RequestBody HealthDataRequest request) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new RuntimeException("设备不存在"));
        Long elderId = device.getElderUserId();
        if (elderId == null) {
            throw new RuntimeException("设备未绑定老人");
        }
        return ApiResponse.success(healthDataService.recordHealthData(elderId, request));
    }

    /** 健康周报：按自然周聚合统计 */
    @GetMapping("/weekly")
    public ApiResponse<WeeklyReportResponse> getWeeklyReport(@RequestParam Long elderId) {
        return ApiResponse.success(healthDataService.getWeeklyReport(elderId));
    }
}
