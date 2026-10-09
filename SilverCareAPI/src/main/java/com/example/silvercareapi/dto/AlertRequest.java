package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AlertRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    @NotBlank(message = "告警类型不能为空")
    private String alertType;

    /** 归属老人；为空时由后端回落到当前登录用户 */
    private Long elderUserId;

    /** 指定接收家属；为空且为紧急类型时广播给全部家属 */
    private Long childUserId;
}
