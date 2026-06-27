package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作ログエンティティ
 */
@Data
public class AuditLog {
    private Long id;
    private Long userId;
    private String action;
    private String module;
    private String targetType;
    private Long targetId;
    private String detail;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
}
