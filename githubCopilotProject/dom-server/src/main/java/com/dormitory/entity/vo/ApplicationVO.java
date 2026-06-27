package com.dormitory.entity.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 入居申請VO
 */
@Data
public class ApplicationVO {
    private Long id;

    @JsonProperty("resident_id")
    private Long residentId;

    @JsonProperty("application_type")
    private String applicationType;

    @JsonProperty("resident_name")
    private String residentName;

    @JsonProperty("resident_employee_id")
    private String residentEmployeeId;

    @JsonProperty("resident_gender")
    private String residentGender;

    @JsonProperty("resident_department")
    private String residentDepartment;

    @JsonProperty("preferred_dormitory_type")
    private String preferredDormitoryType;

    @JsonProperty("preferred_room_id")
    private Long preferredRoomId;

    @JsonProperty("preferred_room_name")
    private String preferredRoomName;

    @JsonProperty("preferred_room_type")
    private String preferredRoomType;

    @JsonProperty("expected_date")
    private LocalDate expectedDate;

    @JsonProperty("expected_check_out_date")
    private LocalDate expectedCheckOutDate;

    private String reason;
    private String status;

    @JsonProperty("reviewer_comment")
    private String reviewerComment;

    @JsonProperty("reviewed_by")
    private Long reviewedBy;

    @JsonProperty("reviewed_by_name")
    private String reviewedByName;

    @JsonProperty("reviewed_at")
    private LocalDateTime reviewedAt;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;
}
