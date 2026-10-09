package com.example.silvercareapi.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 轻量 SSE 推送注册表（基于现有 spring-webmvc，零新增依赖）。
 * 每个用户在订阅 /api/alerts/stream 时注册一个 SseEmitter；
 * 告警生成或状态变更时，向该用户的所有 emitter 主动推送。
 */
@Service
public class SseService {

    private final Map<Long, CopyOnWriteArrayList<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long userId) {
        SseEmitter emitter = new SseEmitter(0L); // 0 = 不超时，由 onCompletion/Error 自行清理
        emitters.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(emitter);
        emitter.onCompletion(() -> remove(userId, emitter));
        emitter.onTimeout(() -> remove(userId, emitter));
        emitter.onError(e -> remove(userId, emitter));
        return emitter;
    }

    public void pushToUser(Long userId, String event, Object data) {
        if (userId == null) return;
        List<SseEmitter> list = emitters.get(userId);
        if (list == null) return;
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event().name(event).data(data));
            } catch (Exception e) {
                remove(userId, emitter);
            }
        }
    }

    public void pushToUsers(List<Long> userIds, String event, Object data) {
        if (userIds == null) return;
        for (Long id : userIds) {
            if (id != null) pushToUser(id, event, data);
        }
    }

    private void remove(Long userId, SseEmitter emitter) {
        List<SseEmitter> list = emitters.get(userId);
        if (list != null) {
            list.remove(emitter);
            if (list.isEmpty()) emitters.remove(userId, list);
        }
    }
}
