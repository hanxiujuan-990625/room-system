package com.dormitory.entity.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 空室情報VO
 */
@Data
public class VacantRoomVO {
    private Long id;
    private Long dormitoryId;
    private String dormitoryName;
    private String dormitoryType;
    private String name;
    private Integer floor;
    private BigDecimal area;
    private Integer capacity;
    private Integer currentOccupied;
    private Integer availableBeds;
    private Integer hasAircon;
    private BigDecimal estimatedMonthlyCost;
}
