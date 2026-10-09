package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.AlertRequest;
import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.service.AlertService;
import com.example.silvercareapi.utils.CurrentUserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping
    public ApiResponse<List<Alert>> getAlerts(@RequestParam(required = false) Long elderId,
                                               @RequestParam(required = false) Long childId) {
        // 未显式指定则按当前登录用户收口：老人看到自己作为老人的告警，
        // 子女看到与自己关联的告警，避免跨家庭数据串台。
        if (elderId == null && childId == null) {
            return ApiResponse.success(alertService.getAlertsForUser(CurrentUserContext.getUserId()));
        }
        return ApiResponse.success(alertService.getAlerts(elderId, childId));
    }

    @GetMapping("/{id}")
    public ApiResponse<Alert> getAlert(@PathVariable Long id) {
        return ApiResponse.success(alertService.getAlert(id));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Alert> markAsRead(@PathVariable Long id) {
        return ApiResponse.success(alertService.markAsRead(id));
    }

    @PutMapping("/{id}/handle")
    public ApiResponse<Alert> markAsHandled(@PathVariable Long id) {
        return ApiResponse.success(alertService.markAsHandled(id));
    }

    /**
     * 创建告警。归属老人的解析优先级：
     * query 参数 elderId → 请求体 elderUserId → 当前登录用户（X-User-Id）。
     * 这样 App 端仅提交 body 也能正常创建（原先强制 query 参数导致 SOS 一直 500）。
     */
    @PostMapping
    public ApiResponse<Alert> createAlert(@RequestParam(required = false) Long elderId,
                                          @RequestParam(required = false) Long childId,
                                          @Valid @RequestBody AlertRequest request) {
        Long resolvedElderId = elderId != null ? elderId
                : (request.getElderUserId() != null ? request.getElderUserId() : CurrentUserContext.getUserId());
        Long resolvedChildId = childId != null ? childId : request.getChildUserId();
        if (resolvedElderId == null) {
            throw new RuntimeException("缺少归属老人：请传入 elderId 或先登录");
        }
        return ApiResponse.success(alertService.createAlert(resolvedElderId, resolvedChildId, request));
    }
}
