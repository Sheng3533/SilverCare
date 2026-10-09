package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.FeedbackRequest;
import com.example.silvercareapi.entity.Feedback;
import com.example.silvercareapi.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedbacks")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    /** 我的反馈列表 */
    @GetMapping
    public ApiResponse<List<Feedback>> getMyFeedbacks() {
        return ApiResponse.success(feedbackService.getMyFeedbacks());
    }

    /** 提交意见反馈 */
    @PostMapping
    public ApiResponse<Feedback> submit(@Valid @RequestBody FeedbackRequest request) {
        return ApiResponse.success(feedbackService.submit(request));
    }
}
