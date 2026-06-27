package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * パスワード変更DTO
 */
@Data
public class ChangePasswordDTO {
    @NotBlank(message = "現在のパスワードは必須です")
    private String oldPassword;

    @NotBlank(message = "新しいパスワードは必須です")
    private String newPassword;
}
