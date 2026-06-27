package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入居申請エンティティ
 */
@Data
public class MoveInApplication {
    private Long id;
    private Long residentId;
    private String applicationType;
    private String preferredDormitoryType;
    private Long preferredRoomId;
    private LocalDate expectedDate;
    private LocalDate expectedCheckOutDate;
    private String reason;
    private String status;
    private String reviewerComment;
    private Long reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
