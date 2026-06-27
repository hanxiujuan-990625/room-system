package com.dormitory.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 費用規則VO
 */
@Data
public class FeeRuleVO {
    private Long id;
    private String ruleName;
    private String roomType;
    private BigDecimal basePricePerSqm;
    private String dormitoryType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Integer isActive;
    private LocalDateTime createdAt;
}
