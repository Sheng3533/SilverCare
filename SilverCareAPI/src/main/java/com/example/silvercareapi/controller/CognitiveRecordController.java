package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.CognitiveRecordRequest;
import com.example.silvercareapi.dto.CognitiveSummaryResponse;
import com.example.silvercareapi.entity.CognitiveRecord;
import com.example.silvercareapi.service.CognitiveRecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 认知训练记录接口。注意：不要在此加 @CrossOrigin，复用全局 WebConfig 的 CORS 配置。
 */
@RestController
@RequestMapping("/api/cognitive-records")
public class CognitiveRecordController {

    private final CognitiveRecordService service;

    public CognitiveRecordController(CognitiveRecordService service) {
        this.service = service;
    }

    /** 记录一局训练（elderUserId 可空，缺省取当前登录用户） */
    @PostMapping
    public ApiResponse<CognitiveRecord> create(@Valid @RequestBody CognitiveRecordRequest request) {
        return ApiResponse.success(service.record(request));
    }

    /** 训练历史（elderId 可空，缺省取当前登录用户） */
    @GetMapping
    public ApiResponse<List<CognitiveRecord>> list(
            @RequestParam(required = false) Long elderId,
            @RequestParam(required = false, defaultValue = "50") Integer limit
    ) {
        return ApiResponse.success(service.getRecords(elderId, limit == null ? 50 : limit));
    }

    /** 训练汇总：总局数 / 今日局数 / 各游戏最佳成绩 */
    @GetMapping("/summary")
    public ApiResponse<CognitiveSummaryResponse> summary(@RequestParam(required = false) Long elderId) {
        return ApiResponse.success(service.summary(elderId));
    }
}
