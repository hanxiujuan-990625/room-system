package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 部屋備品割当DTO
 */
@Data
public class RoomItemAssignDTO {
    @NotNull(message = "備品IDは必須です")
    private Long itemId;

    @NotNull(message = "数量は必須です")
    private Integer quantity;
}
