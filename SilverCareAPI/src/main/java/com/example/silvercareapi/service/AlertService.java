package com.example.silvercareapi.service;

import com.example.silvercareapi.dto.AlertRequest;
import com.example.silvercareapi.entity.Alert;
import com.example.silvercareapi.entity.FamilyRelation;
import com.example.silvercareapi.repository.AlertRepository;
import com.example.silvercareapi.repository.FamilyRelationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final FamilyRelationRepository familyRelationRepository;
    private final SseService sseService;

    public AlertService(AlertRepository alertRepository, FamilyRelationRepository familyRelationRepository, SseService sseService) {
        this.alertRepository = alertRepository;
        this.familyRelationRepository = familyRelationRepository;
        this.sseService = sseService;
    }

    public List<Alert> getAlerts(Long elderUserId, Long childUserId) {
        if (elderUserId != null) {
            return alertRepository.findByElderUserIdOrderByCreatedAtDesc(elderUserId);
        }
        if (childUserId != null) {
            return alertRepository.findByChildUserIdOrderByCreatedAtDesc(childUserId);
        }
        return alertRepository.findAll();
    }

    /**
     * 当前登录用户可见的告警：既作为老人本人、也作为家属关联的告警。
     * 用于 /api/alerts 未显式传 elderId/childId 时按 X-User-Id 自动收口，
     * 避免子女端看到其他老人家庭的告警。
     */
    public List<Alert> getAlertsForUser(Long userId) {
        if (userId == null) return alertRepository.findAll();
        return alertRepository.findByElderUserIdOrChildUserIdOrderByCreatedAtDesc(userId, userId);
    }

    public Alert getAlert(Long id) {
        return alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("告警不存在"));
    }

    @Transactional
    public Alert createAlert(Long elderUserId, Long childUserId, AlertRequest request) {
        Alert.AlertType type = Alert.AlertType.valueOf(request.getAlertType().toUpperCase());
        // 紧急类型（SOS / 跌倒）且未指定接收人时，广播给老人本人 + 全部家属，
        // 保证子女端能实时收到紧急求助（返回老人本人那条）。
        if (childUserId == null && (type == Alert.AlertType.SOS || type == Alert.AlertType.FALL)) {
            List<Alert> all = createAlertsForElder(elderUserId, type, request.getTitle(), request.getContent());
            for (Alert a : all) {
                if (a.getChildUserId() == null) return a;
            }
            return all.isEmpty() ? null : all.get(0);
        }
        Alert alert = new Alert();
        alert.setElderUserId(elderUserId);
        alert.setChildUserId(childUserId);
        alert.setAlertType(type);
        alert.setTitle(request.getTitle());
        alert.setContent(request.getContent());
        Alert saved = alertRepository.save(alert);
        // 单条创建同样实时推送，避免子女端需手动刷新
        Long target = saved.getChildUserId() != null ? saved.getChildUserId() : saved.getElderUserId();
        sseService.pushToUser(target, "alert", saved);
        return saved;
    }

    @Transactional
    public Alert markAsRead(Long id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("告警不存在"));
        alert.setIsRead(true);
        Alert saved = alertRepository.save(alert);
        pushStatusUpdate(saved);
        return saved;
    }

    @Transactional
    public Alert markAsHandled(Long id) {
        Alert alert = alertRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("告警不存在"));
        alert.setIsHandled(true);
        Alert saved = alertRepository.save(alert);
        pushStatusUpdate(saved);
        return saved;
    }

    /** 状态变更（已读/已处理）经 SSE 推给老人与家属，实现双向闭环 */
    private void pushStatusUpdate(Alert alert) {
        sseService.pushToUser(alert.getElderUserId(), "alert-update", alert);
        sseService.pushToUser(alert.getChildUserId(), "alert-update", alert);
    }

    /** 是否存在指定老人、指定类型、指定时间之后仍未处理的告警（用于防重复推送） */
    public boolean hasUnhandledAlertSince(Long elderUserId, Alert.AlertType type, LocalDateTime since) {
        return !alertRepository
                .findByElderUserIdAndAlertTypeAndIsHandledFalseAndCreatedAtAfter(elderUserId, type, since)
                .isEmpty();
    }

    /** 为老人的全部家属（及老人本人）生成同一条告警，便于多方接收 */
    @Transactional
    public List<Alert> createAlertsForElder(Long elderUserId, Alert.AlertType type, String title, String content) {
        List<FamilyRelation> relations = familyRelationRepository.findByElderUserId(elderUserId);
        List<Alert> result = new ArrayList<>();
        for (FamilyRelation r : relations) {
            Alert childAlert = new Alert();
            childAlert.setElderUserId(elderUserId);
            childAlert.setChildUserId(r.getChildUserId());
            childAlert.setAlertType(type);
            childAlert.setTitle(title);
            childAlert.setContent(content);
            result.add(alertRepository.save(childAlert));
        }
        Alert elderAlert = new Alert();
        elderAlert.setElderUserId(elderUserId);
        elderAlert.setAlertType(type);
        elderAlert.setTitle(title);
        elderAlert.setContent(content);
        result.add(alertRepository.save(elderAlert));

        // 实时推送：老人本人 + 每位家属各收到自己那条告警
        for (Alert a : result) {
            Long target = a.getChildUserId() != null ? a.getChildUserId() : a.getElderUserId();
            sseService.pushToUser(target, "alert", a);
        }
        return result;
    }
}
