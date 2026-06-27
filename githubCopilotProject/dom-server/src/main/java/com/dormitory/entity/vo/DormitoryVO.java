package com.dormitory.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 寮情報VO
 */
@Data
public class DormitoryVO {
    private Long id;
    private String name;
    private String address;
    private String layout;

    @JsonProperty("dormitory_type")
    private String dormitoryType;

    @JsonProperty("total_rooms")
    private Integer totalRooms;

    private String remark;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
