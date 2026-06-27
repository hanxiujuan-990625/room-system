package com.dormitory.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入退履歴VO
 */
@Data
public class OccupancyVO {
    private Long id;

    @JsonProperty("resident_id")
    private Long residentId;

    @JsonProperty("resident_name")
    private String residentName;

    @JsonProperty("resident_employee_id")
    private String residentEmployeeId;

    @JsonProperty("resident_gender")
    private String residentGender;

    @JsonProperty("resident_department")
    private String residentDepartment;

    @JsonProperty("room_id")
    private Long roomId;

    @JsonProperty("room_name")
    private String roomName;

    @JsonProperty("room_type")
    private String roomType;

    @JsonProperty("dormitory_name")
    private String dormitoryName;

    @JsonProperty("dormitory_type")
    private String dormitoryType;

    @JsonProperty("check_in_date")
    private LocalDate checkInDate;

    @JsonProperty("check_out_date")
    private LocalDate checkOutDate;

    @JsonProperty("first_dormitory_date")
    private LocalDate firstDormitoryDate;

    @JsonProperty("check_out_reason")
    private String checkOutReason;

    private String status;

    @JsonProperty("approved_by")
    private Long approvedBy;

    @JsonProperty("approved_by_name")
    private String approvedByName;

    @JsonProperty("approved_at")
    private LocalDateTime approvedAt;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
