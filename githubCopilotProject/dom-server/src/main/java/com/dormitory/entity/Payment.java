package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 支払い記録エンティティ
 */
@Data
public class Payment {
    private Long id;
    private Long billId;
    private BigDecimal paidAmount;
    private LocalDate paidAt;
    private String paymentMethod;
    private String remark;
    private LocalDateTime createdAt;
}
