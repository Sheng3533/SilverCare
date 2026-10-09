package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MessageRequest {
    @NotNull(message = "接收者ID不能为空")
    private Long toUserId;

    @NotBlank(message = "内容不能为空")
    private String content;

    @NotBlank(message = "消息类型不能为空")
    private String type;
}
