package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * ログインDTO
 */
@Data
public class LoginDTO {
    @NotBlank(message = "ユーザー名は必須です")
    private String username;

    @NotBlank(message = "パスワードは必須です")
    private String password;
}
