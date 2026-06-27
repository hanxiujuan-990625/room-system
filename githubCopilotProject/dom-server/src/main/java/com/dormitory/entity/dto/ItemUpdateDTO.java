package com.dormitory.entity.dto;

import lombok.Data;

/**
 * 備品更新DTO
 */
@Data
public class ItemUpdateDTO {
    private String name;
    private String category;
    private String unit;
    private Integer totalQuantity;
    private String remark;
}
