package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 入庫DTO
 */
@Data
public class StockInDTO {
    @NotNull(message = "数量は必須です")
    private Integer quantity;

    private String remark;
}
