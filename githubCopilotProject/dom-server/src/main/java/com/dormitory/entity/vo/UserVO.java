package com.dormitory.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * ユーザーVO
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String displayName;
    private String email;
    private Long roleId;
    private String roleName;
    private Integer isActive;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
}
