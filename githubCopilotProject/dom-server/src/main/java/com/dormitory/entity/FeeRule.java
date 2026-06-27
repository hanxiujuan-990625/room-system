package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 費用計算規則エンティティ
 */
@Data
public class FeeRule {
    private Long id;
    private String ruleName;
    private String roomType;
    private BigDecimal basePricePerSqm;
    private String dormitoryType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Integer isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
