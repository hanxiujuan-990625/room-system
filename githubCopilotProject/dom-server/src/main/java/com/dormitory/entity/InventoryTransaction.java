package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 備品入出庫記録エンティティ
 */
@Data
public class InventoryTransaction {
    private Long id;
    private Long itemId;
    private String transactionType;
    private Integer quantity;
    private Long relatedOccupancyId;
    private Long relatedRoomId;
    private Long handler;
    private String remark;
    private LocalDateTime createdAt;
}
