package com.dormitory.controller;

import com.dormitory.entity.SystemSetting;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.common.Result;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.*;
import com.dormitory.service.SystemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * システム管理 Controller
 * 前端API: /api/v1/auth, /api/v1/users, /api/v1/roles, /api/v1/audit-logs, /api/v1/settings
 */
@RestController
@RequestMapping("/api/v1")
public class SystemController {

    private final SystemService systemService;

    public SystemController(SystemService systemService) {
        this.systemService = systemService;
    }

    // ========== 認証 ==========

    @PostMapping("/auth/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success("ログイン成功", systemService.login(dto));
    }

    @PostMapping("/auth/refresh")
    public Result<LoginVO> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        return Result.success("トークン更新成功", systemService.refreshToken(dto));
    }

    @PostMapping("/auth/logout")
    public Result<Void> logout(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        systemService.logout(userId);
        return Result.success("ログアウト成功", null);
    }

    @GetMapping("/auth/me")
    public Result<CurrentUserVO> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(systemService.getCurrentUser(userId));
    }

    @PutMapping("/auth/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        systemService.changePassword(userId, dto);
        return Result.success("パスワード変更成功", null);
    }

    // ========== ユーザー管理 ==========

    @GetMapping("/users")
    public Result<PageResult<UserVO>> users(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        if (q != null && !q.isEmpty()) {
            return Result.success(systemService.userPage(q, page, pageSize));
        }
        return Result.success(systemService.userPage(page, pageSize));
    }

    @PostMapping("/users")
    public Result<UserVO> createUser(@Valid @RequestBody UserCreateDTO dto) {
        return Result.success("作成成功", systemService.createUser(dto));
    }

    @PutMapping("/users/{id}")
    public Result<UserVO> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        return Result.success("更新成功", systemService.updateUser(id, dto));
    }

    @PutMapping("/users/{id}/activate")
    public Result<Void> toggleUserActive(@PathVariable Long id) {
        systemService.toggleUserActive(id);
        return Result.success("状態変更成功", null);
    }

    // ========== ロール管理 ==========

    @GetMapping("/roles")
    public Result<PageResult<RoleVO>> roles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(name = "page_size", defaultValue = "10") Integer pageSize) {
        return Result.success(systemService.rolePage(page, pageSize));
    }

    @PostMapping("/roles")
    public Result<RoleVO> createRole(@Valid @RequestBody RoleCreateDTO dto) {
        return Result.success("作成成功", systemService.createRole(dto));
    }

    @PutMapping("/roles/{id}")
    public Result<RoleVO> updateRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateDTO dto) {
        return Result.success("更新成功", systemService.updateRole(id, dto));
    }

    @PutMapping("/roles/{id}/permissions")
    public Result<Void> assignPermissions(@PathVariable Long id, @RequestBody AssignPermissionsDTO dto) {
        systemService.assignPermissions(id, dto);
        return Result.success("権限割当成功", null);
    }

    // ========== 操作ログ ==========

    @GetMapping("/audit-logs")
    public Result<PageResult<AuditLogVO>> auditLogs(
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long userId,
            @RequestParam(name = "start_date", required = false) String startDate,
            @RequestParam(name = "end_date", required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(systemService.auditLogPage(module, action, userId, startDate, endDate, page, pageSize));
    }

    @GetMapping("/audit-logs/export")
    public void exportAuditLogs(
            @RequestParam(name = "start_date", required = false) String startDate,
            @RequestParam(name = "end_date", required = false) String endDate,
            HttpServletResponse response) {
        systemService.exportAuditLogs(startDate, endDate, response);
    }

    // ========== システム設定 ==========

    @GetMapping("/settings")
    public Result<List<SystemSetting>> getSettings() {
        return Result.success(systemService.getSettings());
    }

    @PutMapping("/settings/{key}")
    public Result<Void> updateSetting(@PathVariable String key, @RequestBody SettingUpdateDTO dto) {
        systemService.updateSetting(key, dto);
        return Result.success("更新成功", null);
    }
}
