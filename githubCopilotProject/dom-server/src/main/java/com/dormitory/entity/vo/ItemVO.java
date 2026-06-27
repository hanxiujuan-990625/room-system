package com.dormitory.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 備品VO
 */
@Data
public class ItemVO {
    private Long id;
    private String name;
    private String category;
    private String unit;
    private Integer totalQuantity;
    private Integer availableQuantity;
    private String remark;
    private Integer isDeleted;
    private LocalDateTime createdAt;
}
