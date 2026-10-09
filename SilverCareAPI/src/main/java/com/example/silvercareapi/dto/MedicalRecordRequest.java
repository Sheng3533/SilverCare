package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 就医 / 复诊记录请求。日期以 yyyy-MM-dd 字符串传入，由服务层解析为 LocalDate，
 * 避免 Jackson 日期反序列化配置差异导致绑定失败。
 */
@Data
public class MedicalRecordRequest {

    @NotNull(message = "老人 ID 不能为空")
    private Long elderUserId;

    @NotBlank(message = "就诊医院不能为空")
    private String hospital;

    private String department;

    private String doctor;

    private String diagnosis;

    @NotBlank(message = "就诊日期不能为空")
    private String visitDate;

    private String nextVisitDate;

    private String note;
}
