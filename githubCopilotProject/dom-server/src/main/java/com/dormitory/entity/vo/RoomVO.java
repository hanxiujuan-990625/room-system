package com.dormitory.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 部屋情報VO
 */
@Data
public class RoomVO {
    private Long id;
    private Long dormitoryId;
    @JsonProperty("dormitory_name")
    private String dormitoryName;
    private String name;
    private Integer floor;
    private BigDecimal area;
    private Integer capacity;
    private Integer currentOccupants;
    private String status;
    @JsonProperty("room_type")
    private String roomType;
    @JsonProperty("has_aircon")
    private Integer hasAircon;
    private BigDecimal rent;
    private LocalDateTime createdAt;
}
