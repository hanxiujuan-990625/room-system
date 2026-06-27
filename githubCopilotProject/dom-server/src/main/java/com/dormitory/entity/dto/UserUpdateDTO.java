package com.dormitory.entity.dto;

import lombok.Data;

/**
 * ユーザー更新DTO
 */
@Data
public class UserUpdateDTO {
    private String displayName;
    private String email;
    private Long roleId;
}
