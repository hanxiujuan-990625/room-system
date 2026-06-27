package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 備品作成DTO
 */
@Data
public class ItemCreateDTO {
    @NotBlank(message = "備品名称は必須です")
    private String name;

    @NotBlank(message = "分類は必須です")
    private String category;

    @NotBlank(message = "単位は必須です")
    private String unit;

    @NotNull(message = "総数量は必須です")
    private Integer totalQuantity;

    private String remark;
}
