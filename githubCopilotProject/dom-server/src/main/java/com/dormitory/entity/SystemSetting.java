package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * システム設定エンティティ
 */
@Data
public class SystemSetting {
    private Long id;
    private String configKey;
    private String configValue;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
