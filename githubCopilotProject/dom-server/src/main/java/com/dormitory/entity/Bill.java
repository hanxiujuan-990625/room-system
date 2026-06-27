package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 費用請求書エンティティ
 */
@Data
public class Bill {
    private Long id;
    private Long residentId;
    private Long occupancyId;
    private Integer billingYear;
    private Integer billingMonth;
    private BigDecimal amount;
    private Integer daysCount;
    private BigDecimal roomArea;
    private BigDecimal unitPrice;
    private String calculationDetail;
    private String status;
    private Long confirmedBy;
    private LocalDateTime confirmedAt;
    private String remark;
    private Integer isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
