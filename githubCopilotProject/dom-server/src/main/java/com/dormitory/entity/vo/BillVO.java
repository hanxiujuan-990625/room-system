package com.dormitory.entity.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 請求書VO
 */
@Data
public class BillVO {
    private Long id;
    private Long residentId;
    private String residentName;
    private String residentEmployeeId;
    private String dormitoryName;
    private String roomName;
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
    private String confirmedByName;
    private LocalDateTime confirmedAt;
    private String remark;
    private LocalDateTime createdAt;
}
