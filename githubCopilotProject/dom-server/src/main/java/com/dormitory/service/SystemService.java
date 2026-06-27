package com.dormitory.service;

import com.dormitory.entity.vo.*;
import com.dormitory.entity.vo.CurrentUserVO;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import jakarta.servlet.http.HttpServletRequest;

/**
 * システム管理 Service
 */
public interface SystemService {

    /** ログイン */
    LoginVO login(LoginDTO dto);

    /** トークンリフレッシュ */
    LoginVO refreshToken(RefreshTokenDTO dto);

    /** ログアウト */
    void logout(Long userId);

    /** 現在ユーザー */
    CurrentUserVO getCurrentUser(Long userId);

    /** パスワード変更 */
    void changePassword(Long userId, ChangePasswordDTO dto);

    /** ユーザー一覧 */
    PageResult<UserVO> userPage(Integer page, Integer pageSize);

    /** ユーザー一覧（キーワード検索） */
    PageResult<UserVO> userPage(String keyword, Integer page, Integer pageSize);

    /** ユーザー新規 */
    UserVO createUser(UserCreateDTO dto);

    /** ユーザー更新 */
    UserVO updateUser(Long id, UserUpdateDTO dto);

    /** ユーザー有効切替 */
    void toggleUserActive(Long id);

    /** ロール一覧 */
    PageResult<RoleVO> rolePage(Integer page, Integer pageSize);

    /** ロール新規 */
    RoleVO createRole(RoleCreateDTO dto);

    /** ロール更新 */
    RoleVO updateRole(Long id, RoleUpdateDTO dto);

    /** 権限割当 */
    void assignPermissions(Long roleId, AssignPermissionsDTO dto);

    /** 操作ログ一覧 */
    PageResult<AuditLogVO> auditLogPage(String module, String action, Long userId,
                                        String startDate, String endDate, Integer page, Integer pageSize);

    /** 操作ログエクスポート */
    void exportAuditLogs(String startDate, String endDate, jakarta.servlet.http.HttpServletResponse response);

    /** 設定一覧 */
    java.util.List<com.dormitory.entity.SystemSetting> getSettings();

    /** 設定更新 */
    void updateSetting(String key, SettingUpdateDTO dto);

    /** 操作ログ記録 */
    void recordAuditLog(Long userId, String action, String module,
                        String targetType, Long targetId, String detail, HttpServletRequest request);
}
