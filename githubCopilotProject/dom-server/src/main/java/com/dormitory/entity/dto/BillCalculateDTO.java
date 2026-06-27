package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 請求書計算DTO
 */
@Data
public class BillCalculateDTO {
    @NotNull(message = "年は必須です")
    private Integer year;

    @NotNull(message = "月は必須です")
    private Integer month;

    private List<Long> residentIds;
}
