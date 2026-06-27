package com.dormitory.entity.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 費用規則更新DTO
 */
@Data
public class FeeRuleUpdateDTO {
    private String ruleName;
    private String roomType;
    private BigDecimal basePricePerSqm;
    private String dormitoryType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
}
