package com.example.silvercareapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * 健康异常 AI 解读服务。
 * 通过本地 ollama 的 REST API（默认 http://localhost:11434/api/generate）调用开源大模型，
 * 完全本地推理，不产生任何第三方 API 费用。
 *
 * 仅依赖 JDK 标准库（java.net.http），不引入任何 JSON 解析第三方依赖。
 */
@Service
public class AiService {

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:llama3}")
    private String ollamaModel;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * 调用 ollama 对给定内容进行健康解读。
     *
     * @param type    解读场景（HEALTH / ALERT 等），用于定制提示词
     * @param content 需要解读的原始数据文本
     * @return 模型生成的中文解读文本
     */
    public String interpret(String type, String content) {
        String prompt = buildPrompt(type, content);
        String url = ollamaBaseUrl.replaceAll("/$", "") + "/api/generate";
        String body = "{\"model\":\"" + jsonEscape(ollamaModel)
                + "\",\"prompt\":\"" + jsonEscape(prompt)
                + "\",\"stream\":false}";

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(120))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("Ollama 返回状态码 " + response.statusCode());
            }
            String result = extractField(response.body(), "response");
            if (result.isBlank()) {
                throw new RuntimeException("Ollama 返回内容为空，请确认模型已拉取（ollama pull " + ollamaModel + "）");
            }
            return result.strip();
        } catch (Exception e) {
            throw new RuntimeException("AI 解读调用失败：" + e.getMessage(), e);
        }
    }

    private String buildPrompt(String type, String content) {
        String scene = (type == null || type.isBlank()) ? "健康" : type;
        return "你是一名贴心的中文健康管理助手，主要面向老年人及其家属。\n"
                + "下面是一段" + scene + "相关数据，请用通俗易懂的中文进行简明解读，并给出可操作的日常建议。"
                + "要求：语气温和、避免堆砌专业术语、不超过200字。\n\n"
                + "数据如下：\n" + content;
    }

    /** 极简 JSON 字符串字段提取，仅用于读取 ollama 返回的 response 字段，足以应对本项目场景。 */
    private String extractField(String json, String field) {
        String key = "\"" + field + "\":";
        int idx = json.indexOf(key);
        if (idx < 0) return "";
        int i = idx + key.length();
        while (i < json.length() && (json.charAt(i) == ' ' || json.charAt(i) == '\t')) i++;
        if (i >= json.length() || json.charAt(i) != '"') return "";
        i++; // 跳过开引号
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\') {
                char n = json.charAt(i + 1);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    default: sb.append(n);
                }
                i += 2;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private String jsonEscape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }
}
