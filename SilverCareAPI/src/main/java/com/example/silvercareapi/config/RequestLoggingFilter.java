package com.example.silvercareapi.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    /**
     * SSE 长连接必须跳过本过滤器。
     * ContentCachingResponseWrapper 会把响应体缓冲到内存，并在 finally 中一次性提交；
     * 而 SSE 是异步流式响应，doFilter 会立即返回，此时包装器会用空响应体提前提交响应，
     * 导致后续 SseEmitter.send() 的内容永远到不了客户端。
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri != null && uri.contains("/alerts/stream");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 跳过 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request, 1024 * 1024);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            // 请求日志
            String requestUri = wrappedRequest.getMethod() + " " + wrappedRequest.getRequestURI();
            String queryString = wrappedRequest.getQueryString();
            if (queryString != null) {
                requestUri += "?" + queryString;
            }

            String requestBody = getBody(wrappedRequest.getContentAsByteArray());
            log.info("--> {} {}", requestUri, requestBody.isEmpty() ? "" : "\n  Body: " + requestBody);

            // 响应日志
            String responseBody = getBody(wrappedResponse.getContentAsByteArray());
            log.info("<-- {} ({}ms){}", wrappedResponse.getStatus(), duration,
                    responseBody.isEmpty() ? "" : "\n  Body: " + responseBody);

            // 必须调用，否则响应体不会写回客户端
            wrappedResponse.copyBodyToResponse();
        }
    }

    private String getBody(byte[] buf) {
        if (buf == null || buf.length == 0) {
            return "";
        }
        return new String(buf, StandardCharsets.UTF_8);
    }
}
