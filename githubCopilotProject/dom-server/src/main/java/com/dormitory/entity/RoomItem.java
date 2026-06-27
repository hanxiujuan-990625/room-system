package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 部屋備品関連エンティティ
 */
@Data
public class RoomItem {
    private Long id;
    private Long roomId;
    private Long itemId;
    private Integer quantity;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
