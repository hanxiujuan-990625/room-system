package com.dormitory.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 寮更新DTO
 */
@Data
public class DormitoryUpdateDTO {
    private String name;
    private String address;
    private String layout;

    @JsonProperty("dormitory_type")
    private String dormitoryType;

    private String remark;
}
