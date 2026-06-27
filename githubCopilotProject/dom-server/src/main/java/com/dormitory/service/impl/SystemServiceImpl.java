package com.dormitory.service.impl;

import com.dormitory.entity.*;
import com.dormitory.entity.common.PageResult;
import com.dormitory.entity.dto.*;
import com.dormitory.entity.vo.*;
import com.dormitory.exception.BusinessException;
import com.dormitory.mapper.SystemMapper;
import com.dormitory.service.SystemService;
import com.dormitory.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * システム管理 Service 実装
 */
@Service
public class SystemServiceImpl implements SystemService {

    private final SystemMapper systemMapper;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public SystemServiceImpl(SystemMapper systemMapper, JwtUtil jwtUtil) {
        this.systemMapper = systemMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = systemMapper.selectUserByUsername(dto.getUsername());
        if (user == null) throw new BusinessException("ユーザー名またはパスワードが正しくありません");

        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("ユーザー名またはパスワードが正しくありません");
        }
        if (user.getIsActive() == 0) throw new BusinessException("アカウントが無効です");

        // 最終ログイン更新
        systemMapper.updateLastLogin(user.getId(),
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        return new LoginVO(accessToken, refreshToken, toUserVO(user));
    }

    @Override
    public LoginVO refreshToken(RefreshTokenDTO dto) {
        if (!jwtUtil.validateToken(dto.getRefreshToken())) {
            throw new BusinessException("リフレッシュトークンが無効または期限切れです");
        }
        Long userId = jwtUtil.getUserIdFromToken(dto.getRefreshToken());
        User user = systemMapper.selectUserById(userId);
        if (user == null) throw new BusinessException("ユーザーが存在しません");
        if (user.getIsActive() == 0) throw new BusinessException("アカウントが無効です");

        String accessToken = jwtUtil.generateAccessToken(userId, user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(userId);

        return new LoginVO(accessToken, refreshToken, toUserVO(user));
    }

    @Override
    public void logout(Long userId) {
        // JWTベースのため、実際のログアウト処理はフロントエンドでトークン破棄
    }

    @Override
    public CurrentUserVO getCurrentUser(Long userId) {
        User user = systemMapper.selectUserById(userId);
        if (user == null) throw new BusinessException("ユーザーが存在しません");
        UserVO userVO = toUserVO(user);

        List<String> permissionCodes = new ArrayList<>();
        List<String> roleNames = new ArrayList<>();
        if (user.getRoleId() != null) {
            Role role = systemMapper.selectRoleById(user.getRoleId());
            if (role != null) {
                roleNames.add(role.getName());
                List<Permission> perms = systemMapper.selectPermissionsByRoleId(role.getId());
                permissionCodes = perms.stream().map(Permission::getCode).collect(Collectors.toList());
            }
        }

        return new CurrentUserVO(userVO, permissionCodes, roleNames);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        User user = systemMapper.selectUserById(userId);
        if (user == null) throw new BusinessException("ユーザーが存在しません");
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException("現在のパスワードが正しくありません");
        }
        systemMapper.updatePassword(userId, passwordEncoder.encode(dto.getNewPassword()));
    }

    @Override
    public PageResult<UserVO> userPage(Integer page, Integer pageSize) {
        return userPage(null, page, pageSize);
    }

    public PageResult<UserVO> userPage(String keyword, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<User> list = systemMapper.selectUserPage(keyword, offset, pageSize);
        Long total = systemMapper.countUserPage(keyword);
        List<UserVO> voList = list.stream().map(this::toUserVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    @Transactional
    public UserVO createUser(UserCreateDTO dto) {
        User existing = systemMapper.selectUserByUsername(dto.getUsername());
        if (existing != null) throw new BusinessException("ユーザー名は既に存在します");

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        systemMapper.insertUser(user);
        return toUserVO(user);
    }

    @Override
    @Transactional
    public UserVO updateUser(Long id, UserUpdateDTO dto) {
        User user = systemMapper.selectUserById(id);
        if (user == null) throw new BusinessException("ユーザーが存在しません");
        BeanUtils.copyProperties(dto, user);
        user.setId(id);
        systemMapper.updateUser(user);
        return toUserVO(user);
    }

    @Override
    @Transactional
    public void toggleUserActive(Long id) {
        User user = systemMapper.selectUserById(id);
        if (user == null) throw new BusinessException("ユーザーが存在しません");
        systemMapper.toggleUserActive(id, user.getIsActive() == 1 ? 0 : 1);
    }

    @Override
    public PageResult<RoleVO> rolePage(Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<Role> list = systemMapper.selectRolePage(offset, pageSize);
        Long total = systemMapper.countRolePage();
        List<RoleVO> voList = list.stream().map(this::toRoleVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    @Transactional
    public RoleVO createRole(RoleCreateDTO dto) {
        Role role = new Role();
        BeanUtils.copyProperties(dto, role);
        systemMapper.insertRole(role);
        return toRoleVO(role);
    }

    @Override
    @Transactional
    public RoleVO updateRole(Long id, RoleUpdateDTO dto) {
        Role role = systemMapper.selectRoleById(id);
        if (role == null) throw new BusinessException("ロールが存在しません");
        BeanUtils.copyProperties(dto, role);
        role.setId(id);
        systemMapper.updateRole(role);
        return toRoleVO(role);
    }

    @Override
    @Transactional
    public void assignPermissions(Long roleId, AssignPermissionsDTO dto) {
        Role role = systemMapper.selectRoleById(roleId);
        if (role == null) throw new BusinessException("ロールが存在しません");
        systemMapper.deleteRolePermissions(roleId);
        if (dto.getPermissions() != null) {
            List<Permission> allPerms = systemMapper.selectAllPermissions();
            for (String code : dto.getPermissions()) {
                Permission perm = allPerms.stream()
                        .filter(p -> code.equals(p.getCode()))
                        .findFirst().orElse(null);
                if (perm != null) {
                    RolePermission rp = new RolePermission();
                    rp.setRoleId(roleId);
                    rp.setPermissionId(perm.getId());
                    systemMapper.insertRolePermission(rp);
                }
            }
        }
    }

    @Override
    public PageResult<AuditLogVO> auditLogPage(String module, String action, Long userId,
                                                String startDate, String endDate, Integer page, Integer pageSize) {
        Integer offset = (page - 1) * pageSize;
        List<AuditLog> list = systemMapper.selectAuditLogPage(module, action, userId, startDate, endDate, offset, pageSize);
        Long total = systemMapper.countAuditLogPage(module, action, userId, startDate, endDate);
        List<AuditLogVO> voList = list.stream().map(this::toAuditLogVO).collect(Collectors.toList());
        return PageResult.of(voList, total, page, pageSize);
    }

    @Override
    public void exportAuditLogs(String startDate, String endDate, HttpServletResponse response) {
        List<AuditLog> logs = systemMapper.selectAuditLogPage(null, null, null, startDate, endDate, 0, 99999);
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("操作ログ");
            Row header = sheet.createRow(0);
            String[] headers = {"ID", "ユーザー", "操作", "モジュール", "対象", "詳細", "IP", "日時"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                CellStyle style = wb.createCellStyle();
                Font font = wb.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }
            int rowNum = 1;
            for (AuditLog log : logs) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(log.getId());
                row.createCell(1).setCellValue(log.getUserId().toString());
                row.createCell(2).setCellValue(log.getAction());
                row.createCell(3).setCellValue(log.getModule());
                row.createCell(4).setCellValue(log.getTargetType());
                row.createCell(5).setCellValue(log.getDetail());
                row.createCell(6).setCellValue(log.getIpAddress());
                row.createCell(7).setCellValue(log.getCreatedAt().toString());
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" +
                    URLEncoder.encode("audit-logs.xlsx", StandardCharsets.UTF_8));
            OutputStream os = response.getOutputStream();
            wb.write(os);
            os.flush();
        } catch (Exception e) {
            throw new BusinessException("エクスポートに失敗しました");
        }
    }

    @Override
    public List<SystemSetting> getSettings() {
        return systemMapper.selectAllSettings();
    }

    @Override
    @Transactional
    public void updateSetting(String key, SettingUpdateDTO dto) {
        SystemSetting setting = systemMapper.selectSettingByKey(key);
        if (setting == null) throw new BusinessException("設定が存在しません");
        setting.setConfigValue(dto.getConfigValue());
        systemMapper.updateSetting(setting);
    }

    @Override
    public void recordAuditLog(Long userId, String action, String module,
                                String targetType, Long targetId, String detail, HttpServletRequest request) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setModule(module);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setDetail(detail);
        if (request != null) {
            log.setIpAddress(request.getRemoteAddr());
            log.setUserAgent(request.getHeader("User-Agent"));
        }
        systemMapper.insertAuditLog(log);
    }

    private UserVO toUserVO(User user) {
        if (user == null) return null;
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        Role role = systemMapper.selectRoleById(user.getRoleId());
        if (role != null) vo.setRoleName(role.getName());
        return vo;
    }

    private RoleVO toRoleVO(Role role) {
        if (role == null) return null;
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        List<Permission> perms = systemMapper.selectPermissionsByRoleId(role.getId());
        vo.setPermissionIds(perms.stream().map(Permission::getId).collect(Collectors.toList()));
        return vo;
    }

    private AuditLogVO toAuditLogVO(AuditLog log) {
        if (log == null) return null;
        AuditLogVO vo = new AuditLogVO();
        BeanUtils.copyProperties(log, vo);
        User user = systemMapper.selectUserById(log.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setDisplayName(user.getDisplayName());
        }
        return vo;
    }
}
