package com.example.silvercareapi.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 家人动态时间线条目。
 * type: ALERT 告警 / HEALTH 健康异常 / MEDICATION 服药 / DEVICE 设备
 * level: DANGER 危险 / WARNING 提醒 / INFO 常规
 */
@Data
public class TimelineItemResponse {

    private String type;
    private String title;
    private String detail;
    private LocalDateTime time;
    private String level;

    public TimelineItemResponse() {}

    public TimelineItemResponse(String type, String title, String detail, LocalDateTime time, String level) {
        this.type = type;
        this.title = title;
        this.detail = detail;
        this.time = time;
        this.level = level;
    }
}
