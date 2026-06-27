package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 智能推荐空室DTO
 */
@Data
public class RecommendRoomDTO {
    @NotNull(message = "入居者IDは必須です")
    private Long residentId;

    private String preferredDormitoryType;

    private Integer preferredFloor;
}
