package com.example.silvercareapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FamilyMemberRequest {
    @NotBlank(message = "老人手机号不能为空")
    private String elderPhone;

    @NotBlank(message = "关系名称不能为空")
    private String relationName;
}
