package com.dormitory.entity;

import lombok.Data;

/**
 * ロール-権限関連エンティティ
 */
@Data
public class RolePermission {
    private Long id;
    private Long roleId;
    private Long permissionId;
}
