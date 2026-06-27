package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * 部屋情報エンティティ
 */
@Data
public class Room {
    private Long id;
    private Long dormitoryId;
    private String name;
    private Integer floor;
    private BigDecimal area;
    private Integer capacity;
    private String status;
    private String roomType;
    private Integer hasAircon;
    private BigDecimal rent;
    private Integer isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
