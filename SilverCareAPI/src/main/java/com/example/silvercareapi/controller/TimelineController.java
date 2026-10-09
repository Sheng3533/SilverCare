package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.TimelineItemResponse;
import com.example.silvercareapi.service.TimelineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/timeline")
public class TimelineController {

    private final TimelineService timelineService;

    public TimelineController(TimelineService timelineService) {
        this.timelineService = timelineService;
    }

    /** 家人动态时间线：告警 + 健康异常 + 服药打卡 + 设备事件，按时间倒序 */
    @GetMapping
    public ApiResponse<List<TimelineItemResponse>> getTimeline(
            @RequestParam Long elderId,
            @RequestParam(required = false) Integer limit) {
        return ApiResponse.success(timelineService.getTimeline(elderId, limit));
    }
}
