package com.dormitory.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 寮情報エンティティ
 */
@Data
public class Dormitory {
    private Long id;
    private String name;
    private String address;
    private String layout;

    @JsonProperty("dormitory_type")
    private String dormitoryType;

    @JsonProperty("total_rooms")
    private Integer totalRooms;

    private String remark;
    private Integer isDeleted;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;
}
