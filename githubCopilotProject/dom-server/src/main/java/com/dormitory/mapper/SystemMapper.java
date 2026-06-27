package com.dormitory.mapper;

import com.dormitory.entity.User;
import com.dormitory.entity.Role;
import com.dormitory.entity.Permission;
import com.dormitory.entity.RolePermission;
import com.dormitory.entity.AuditLog;
import com.dormitory.entity.SystemSetting;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * システム管理 Mapper
 */
public interface SystemMapper {

    // ========== ユーザー ==========

    List<User> selectUserPage(@Param("keyword") String keyword,
                               @Param("offset") Integer offset,
                               @Param("size") Integer size);

    Long countUserPage(@Param("keyword") String keyword);

    User selectUserById(@Param("id") Long id);

    User selectUserByUsername(@Param("username") String username);

    int insertUser(User user);

    int updateUser(User user);

    int toggleUserActive(@Param("id") Long id, @Param("isActive") Integer isActive);

    int updateLastLogin(@Param("id") Long id, @Param("lastLoginAt") String lastLoginAt);

    int updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

    // ========== ロール ==========

    List<Role> selectRolePage(@Param("offset") Integer offset, @Param("size") Integer size);

    Long countRolePage();

    Role selectRoleById(@Param("id") Long id);

    int insertRole(Role role);

    int updateRole(Role role);

    // ========== 権限 ==========

    List<Permission> selectAllPermissions();

    List<Permission> selectPermissionsByRoleId(@Param("roleId") Long roleId);

    int deleteRolePermissions(@Param("roleId") Long roleId);

    int insertRolePermission(RolePermission rp);

    // ========== 操作ログ ==========

    List<AuditLog> selectAuditLogPage(@Param("module") String module,
                                       @Param("action") String action,
                                       @Param("userId") Long userId,
                                       @Param("startDate") String startDate,
                                       @Param("endDate") String endDate,
                                       @Param("offset") Integer offset,
                                       @Param("size") Integer size);

    Long countAuditLogPage(@Param("module") String module,
                           @Param("action") String action,
                           @Param("userId") Long userId,
                           @Param("startDate") String startDate,
                           @Param("endDate") String endDate);

    int insertAuditLog(AuditLog log);

    // ========== システム設定 ==========

    List<SystemSetting> selectAllSettings();

    SystemSetting selectSettingByKey(@Param("configKey") String configKey);

    int updateSetting(SystemSetting setting);
}
