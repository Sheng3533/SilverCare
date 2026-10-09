package com.example.silvercareapi.controller;

import com.example.silvercareapi.service.SseService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;

@RestController
@RequestMapping("/api/alerts")
public class SseController {

    private final SseService sseService;

    public SseController(SseService sseService) {
        this.sseService = sseService;
    }

    /**
     * SSE 长连接：前端按当前登录用户订阅。
     * EventSource 无法自定义请求头，故用 query 参数传 userId（与 X-User-Id 同源）。
     * 事件：alert（新告警）、alert-update（状态变更：已读/已处理）。
     */
    @GetMapping("/stream")
    public SseEmitter stream(@RequestParam Long userId) {
        SseEmitter emitter = sseService.subscribe(userId);
        // 订阅后立刻发一个注释帧：促使响应头马上 flush。
        // 否则 SseEmitter 在首次 send 之前不输出响应头，客户端（HttpURLConnection）
        // 会一直阻塞在连接阶段，无法确认连接是否建立，也易被中间层按空闲连接回收。
        try {
            emitter.send(SseEmitter.event().comment("connected"));
        } catch (IOException e) {
            // 发送失败无需特殊处理，客户端会自动重连
        }
        return emitter;
    }
}
