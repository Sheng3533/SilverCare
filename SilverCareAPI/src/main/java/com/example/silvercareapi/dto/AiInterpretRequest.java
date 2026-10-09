package com.example.silvercareapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 解读请求。
 * type：解读场景，例如 HEALTH / ALERT，用于区分提示词；可为空。
 * content：已组装好的中文原始数据描述，交给本地 ollama 模型解读。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiInterpretRequest {
    private String type;
    private String content;
}
