package com.dormitory.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作ログVO
 */
@Data
public class AuditLogVO {
    private Long id;
    private Long userId;
    private String username;
    private String displayName;
    private String action;
    private String module;
    private String targetType;
    private Long targetId;
    private String detail;
    private String ipAddress;
    private LocalDateTime createdAt;
}
