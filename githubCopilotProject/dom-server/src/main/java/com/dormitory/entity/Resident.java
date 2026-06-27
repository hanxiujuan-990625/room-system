package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 入居者情報エンティティ
 */
@Data
public class Resident {
    private Long id;
    private String employeeId;
    private String name;
    private String nameEn;
    private String gender;
    private String department;
    private String employeeType;
    private Long roomId;
    private String phone;
    private String email;
    private Integer isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // 部屋情報（JOIN用、DBカラムなし）
    private String roomName;
    private String roomType;
}
