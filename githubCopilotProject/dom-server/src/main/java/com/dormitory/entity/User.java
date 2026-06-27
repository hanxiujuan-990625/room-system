package com.dormitory.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * ユーザーエンティティ
 */
@Data
public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private String displayName;
    private String email;
    private Long roleId;
    private Integer isActive;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
