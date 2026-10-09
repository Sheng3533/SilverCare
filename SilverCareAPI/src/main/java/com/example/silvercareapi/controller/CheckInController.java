package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.CheckInRequest;
import com.example.silvercareapi.dto.CheckInResponse;
import com.example.silvercareapi.entity.DailyCheckIn;
import com.example.silvercareapi.service.CheckInService;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/check-ins")
public class CheckInController {

    private final CheckInService checkInService;

    public CheckInController(CheckInService checkInService) {
        this.checkInService = checkInService;
    }

    /** 平安打卡（当前登录用户，当天幂等；请求体可为空） */
    @PostMapping
    public ApiResponse<CheckInResponse> checkIn(@RequestBody(required = false) CheckInRequest request) {
        return ApiResponse.success(checkInService.checkIn(request == null ? null : request.getNote()));
    }

    /** 当前登录用户今日打卡状态 */
    @GetMapping("/today")
    public ApiResponse<CheckInResponse> getMyTodayStatus() {
        return ApiResponse.success(checkInService.getTodayStatus(CurrentUserContext.getUserId()));
    }

    /** 指定老人今日打卡状态（子女端使用） */
    @GetMapping("/{userId}/today")
    public ApiResponse<CheckInResponse> getUserTodayStatus(@PathVariable Long userId) {
        return ApiResponse.success(checkInService.getTodayStatus(userId));
    }

    /** 指定老人打卡历史（按日期倒序） */
    @GetMapping("/{userId}/history")
    public ApiResponse<List<DailyCheckIn>> getHistory(@PathVariable Long userId) {
        return ApiResponse.success(checkInService.getHistory(userId));
    }

    /** 手动触发漏打卡巡检：超过 deadlineHour 点仍未打卡的老人生成 MISSING_CHECKIN 告警 */
    @PostMapping("/missed/check")
    public ApiResponse<Integer> checkMissingCheckIns(@RequestParam(defaultValue = "21") int deadlineHour) {
        return ApiResponse.success(checkInService.checkMissingCheckIns(deadlineHour));
    }
}
