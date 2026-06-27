package com.dormitory.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 入居者情報VO
 */
@Data
public class ResidentVO {
    private Long id;

    @JsonProperty("employee_id")
    private String employeeId;

    private String name;

    @JsonProperty("name_en")
    private String nameEn;

    private String gender;
    private String department;

    @JsonProperty("employee_type")
    private String employeeType;

    @JsonProperty("room_id")
    private Long roomId;

    @JsonProperty("room_name")
    private String roomName;

    @JsonProperty("room_type")
    private String roomType;

    private String phone;
    private String email;

    @JsonProperty("is_active")
    private Integer isActive;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
