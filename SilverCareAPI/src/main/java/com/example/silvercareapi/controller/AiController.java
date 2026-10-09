package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.AiInterpretRequest;
import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.service.AiService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    /**
     * 健康异常 AI 解读（本地 ollama 模型，免费）。
     * 入参：{ "type": "HEALTH|ALERT", "content": "已组装的中文健康数据文本" }
     * 出参：ApiResponse<String> data 为解读文本；服务不可用时 code!=200 并返回友好提示。
     */
    @PostMapping("/interpret")
    public ApiResponse<String> interpret(@RequestBody AiInterpretRequest request) {
        if (request == null || request.getContent() == null || request.getContent().isBlank()) {
            return ApiResponse.error("解读内容不能为空");
        }
        try {
            String interpretation = aiService.interpret(request.getType(), request.getContent());
            return ApiResponse.success(interpretation);
        } catch (Exception e) {
            return ApiResponse.error("AI 解读服务暂不可用：" + e.getMessage());
        }
    }
}
