package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入退寮履歴エンティティ
 */
@Data
public class OccupancyHistory {
    private Long id;
    private Long residentId;
    private Long roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private LocalDate firstDormitoryDate;
    private String checkOutReason;
    private String status;
    private Long approvedBy;
    private LocalDateTime approvedAt;
    private Integer isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
