package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * ロールエンティティ
 */
@Data
public class Role {
    private Long id;
    private String name;
    private String description;
    private Integer isSystem;
    private LocalDateTime createdAt;
}
