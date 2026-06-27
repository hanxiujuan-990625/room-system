package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 費用規則作成DTO
 */
@Data
public class FeeRuleCreateDTO {
    @NotBlank(message = "規則名称は必須です")
    private String ruleName;

    private String roomType;

    @NotNull(message = "単価は必須です")
    private BigDecimal basePricePerSqm;

    private String dormitoryType;

    @NotNull(message = "有効開始日は必須です")
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo;
}
