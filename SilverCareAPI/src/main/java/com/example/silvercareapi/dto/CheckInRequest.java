package com.example.silvercareapi.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 平安打卡请求。note 为可选留言（如「今天挺好的」），允许整个请求体为空。
 */
@Data
public class CheckInRequest {

    @Size(max = 200, message = "留言不能超过 200 字")
    private String note;
}
