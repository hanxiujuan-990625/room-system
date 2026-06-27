package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * インポートフィールドマッピングエンティティ
 */
@Data
public class ImportMapping {
    private Long id;
    private String importType;
    private String sourceColumn;
    private String targetField;
    private Integer isRequired;
    private String defaultValue;
    private LocalDateTime createdAt;
}
