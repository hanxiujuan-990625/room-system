package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 出庫DTO
 */
@Data
public class StockOutDTO {
    @NotNull(message = "数量は必須です")
    private Integer quantity;

    private Long occupancyId;

    private Long roomId;

    private String remark;
}
