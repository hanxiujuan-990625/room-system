package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 権限エンティティ
 */
@Data
public class Permission {
    private Long id;
    private String code;
    private String name;
    private String module;
    private String description;
    private LocalDateTime createdAt;
}
