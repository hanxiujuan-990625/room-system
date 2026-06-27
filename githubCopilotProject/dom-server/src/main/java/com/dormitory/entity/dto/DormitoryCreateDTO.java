package com.dormitory.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 寮作成DTO
 */
@Data
public class DormitoryCreateDTO {
    @NotBlank(message = "寮名称は必須です")
    private String name;

    @NotBlank(message = "住所は必須です")
    private String address;

    private String layout;

    @NotBlank(message = "寮種別は必須です")
    @JsonProperty("dormitory_type")
    private String dormitoryType;

    private String remark;
}
