package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * トークンリフレッシュDTO
 */
@Data
public class RefreshTokenDTO {
    @NotBlank(message = "リフレッシュトークンは必須です")
    private String refreshToken;
}
