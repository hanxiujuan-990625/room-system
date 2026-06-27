package com.dormitory.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 入居申請作成DTO
 */
@Data
public class ApplicationCreateDTO {
    @NotNull(message = "入居者IDは必須です")
    @JsonProperty("resident_id")
    private Long residentId;

    @JsonProperty("application_type")
    private String applicationType;

    @JsonProperty("preferred_dormitory_type")
    private String preferredDormitoryType;

    @JsonProperty("preferred_room_id")
    private Long preferredRoomId;

    @JsonProperty("expected_date")
    private LocalDate expectedDate;

    @JsonProperty("expected_check_out_date")
    private LocalDate expectedCheckOutDate;

    private String reason;
}
