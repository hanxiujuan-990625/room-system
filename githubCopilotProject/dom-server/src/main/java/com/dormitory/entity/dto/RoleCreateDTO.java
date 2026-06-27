package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * ロール作成DTO
 */
@Data
public class RoleCreateDTO {
    @NotBlank(message = "ロール名は必須です")
    private String name;

    private String description;
}
