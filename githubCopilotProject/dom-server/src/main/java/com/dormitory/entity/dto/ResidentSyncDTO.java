package com.dormitory.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

/**
 * 入居者同期DTO
 */
@Data
public class ResidentSyncDTO {
    @NotBlank(message = "社員番号は必須です")
    @JsonProperty("employee_id")
    private String employeeId;

    @NotBlank(message = "氏名は必須です")
    private String name;

    @JsonProperty("name_en")
    private String nameEn;

    @NotBlank(message = "性別は必須です")
    private String gender;

    private String department;

    @JsonProperty("employee_type")
    private String employeeType;

    @JsonProperty("room_id")
    private Long roomId;

    @JsonProperty("room_type")
    private String roomType;

    private String phone;

    private String email;
}
