package com.dormitory.entity.dto;

import lombok.Data;
import java.util.List;

/**
 * 権限割当DTO
 */
@Data
public class AssignPermissionsDTO {
    /** 権限コード配列（例: ["dormitory:create", "room:view"]） */
    private List<String> permissions;
}
