package com.dormitory.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 部屋作成DTO
 */
@Data
public class RoomCreateDTO {
    @NotNull(message = "所属寮IDは必須です")
    @JsonProperty("dormitory_id")
    private Long dormitoryId;

    @NotBlank(message = "部屋名称は必須です")
    private String name;

    private Integer floor;

    @NotNull(message = "面積は必須です")
    private BigDecimal area;

    @NotNull(message = "定員は必須です")
    private Integer capacity;

    private String status;

    private BigDecimal rent;

    @JsonProperty("room_type")
    private String roomType;

    @JsonProperty("has_aircon")
    private Integer hasAircon;
}
