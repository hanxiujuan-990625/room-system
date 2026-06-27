package com.dormitory.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * ロールVO
 */
@Data
public class RoleVO {
    private Long id;
    private String name;
    private String description;
    private Integer isSystem;
    private List<Long> permissionIds;
    private LocalDateTime createdAt;
}
