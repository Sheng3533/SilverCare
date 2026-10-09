package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.FeedbackRequest;
import com.example.silvercareapi.entity.Feedback;
import com.example.silvercareapi.repository.FeedbackRepository;
import com.example.silvercareapi.utils.CurrentUserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    /** 当前登录用户的反馈列表 */
    public List<Feedback> getMyFeedbacks() {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        return feedbackRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Feedback submit(FeedbackRequest request) {
        Long userId = CurrentUserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }
        String content = request.getContent() == null ? "" : request.getContent().trim();
        if (content.isEmpty()) {
            throw new RuntimeException("反馈内容不能为空");
        }
        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setContent(content);
        feedback.setContact(request.getContact());
        feedback.setStatus(Feedback.FeedbackStatus.PENDING);
        return feedbackRepository.save(feedback);
    }
}
