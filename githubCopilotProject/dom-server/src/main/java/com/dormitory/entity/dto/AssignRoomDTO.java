package com.dormitory.entity.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 部屋割当DTO
 */
@Data
public class AssignRoomDTO {
    @NotNull(message = "入居者IDは必須です")
    private Long residentId;

    @NotNull(message = "部屋IDは必須です")
    private Long roomId;

    @NotNull(message = "入居日は必須です")
    private LocalDate checkInDate;

    /** 初回入居日（初めて寮を使用する日、NULLの場合はcheckInDateと同じ） */
    private LocalDate firstDormitoryDate;
}
