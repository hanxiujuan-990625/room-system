package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 備品エンティティ
 */
@Data
public class Item {
    private Long id;
    private String name;
    private String category;
    private String unit;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String remark;
    private Integer isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
