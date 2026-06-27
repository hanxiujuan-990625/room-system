package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * ユーザー作成DTO
 */
@Data
public class UserCreateDTO {
    @NotBlank(message = "ユーザー名は必須です")
    private String username;

    @NotBlank(message = "パスワードは必須です")
    private String password;

    @NotBlank(message = "表示名は必須です")
    private String displayName;

    private String email;

    private Long roleId;
}
