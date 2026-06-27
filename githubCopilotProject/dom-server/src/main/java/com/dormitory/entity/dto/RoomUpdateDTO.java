package com.dormitory.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 部屋更新DTO
 */
@Data
public class RoomUpdateDTO {
    private String name;
    private Integer floor;
    private BigDecimal area;
    private Integer capacity;
    private String status;
    private BigDecimal rent;

    @JsonProperty("dormitory_id")
    private Long dormitoryId;

    @JsonProperty("room_type")
    private String roomType;

    @JsonProperty("has_aircon")
    private Integer hasAircon;
}
