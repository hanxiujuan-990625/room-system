# system.js — システム管理API

> **对应文件:** `src/api/system.js`  
> **包含:** 認証 + ユーザー管理 + ロール権限 + 操作ログ + システム設定

---

## 一、認証

### login — 用户登录

**接口名称：** 用户登录

**功能描述：** 用户名密码认证，获取JWT令牌

**接口地址：** `/api/v1/auth/login`

**请求方式：** POST

```json
{ "username": "admin", "password": "admin123" }
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| username | string | 是 | 用户名 | admin |
| password | string | 是 | 密码 | admin123 |

```json
{
  "error": 0,
  "body": {
    "access_token": "eyJhbGciOiJIUzI1NiIs...",
    "refresh_token": "dGhpcyBpcyBhIHJlZnJl...",
    "user": {
      "id": 1, "username": "admin",
      "display_name": "系统管理员",
      "email": "admin@example.com",
      "role_id": 1, "role_name": "系统管理员",
      "is_active": 1
    }
  },
  "message": "登录成功",
  "success": true
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| body.access_token | string | 是 | JWT令牌（有效期2h） | eyJhbGciOiJIUzI1NiIs... |
| body.refresh_token | string | 是 | 刷新令牌（有效期7d） | dGhpcyBpcyBhIHJlZnJl... |
| body.user.id | int | 是 | 用户ID | 1 |
| body.user.username | string | 是 | 用户名 | admin |
| body.user.display_name | string | 是 | 显示名称 | 系统管理员 |
| body.user.role_id | int | 是 | 角色ID | 1 |
| body.user.role_name | string | 是 | 角色名称 | 系统管理员 |

### logout — 退出登录

**接口名称：** 退出登录

**接口地址：** `/api/v1/auth/logout`

**请求方式：** POST

### getCurrentUser — 获取当前用户信息

**接口名称：** 获取当前用户信息

**接口地址：** `/api/v1/auth/me`

**请求方式：** GET

```json
{
  "error": 0,
  "body": {
    "user": { "id": 1, "username": "admin", "display_name": "系统管理员", ... },
    "permissions": ["dormitory:create", "dormitory:edit", ...],
    "roles": ["系统管理员"]
  },
  "message": "获取成功",
  "success": true
}
```

### changePassword — 修改密码

**接口名称：** 修改密码

**接口地址：** `/api/v1/auth/password`

**请求方式：** PUT

```json
{ "old_password": "old123456", "new_password": "new123456" }
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| old_password | string | 是 | 当前密码 | old123456 |
| new_password | string | 是 | 新密码（≥8位） | new123456 |

---

## 二、ユーザー管理

### getUsers — 获取用户列表

**接口名称：** 获取用户列表

**接口地址：** `/api/v1/users`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| q | string | 否 | 搜索（用户名/显示名） | admin |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "username": "admin",
      "display_name": "系统管理员", "email": "admin@example.com",
      "role_id": 1, "role_name": "系统管理员",
      "is_active": 1, "last_login_at": "2026-06-12 08:00:00"
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### createUser — 新增用户

**接口名称：** 新增用户

**接口地址：** `/api/v1/users`

**请求方式：** POST

```json
{
  "username": "new_user", "password": "password123",
  "display_name": "新規ユーザー", "email": "new@example.com",
  "role_id": 5
}
```

### updateUser — 修改用户

**接口名称：** 修改用户

**接口地址：** `/api/v1/users/{id}`

**请求方式：** PUT

### toggleUserActive — 启用/禁用用户

**接口名称：** 启用/禁用用户

**接口地址：** `/api/v1/users/{id}/activate`

**请求方式：** PUT

---

## 三、ロール権限

### getRoles — 获取角色列表

**接口名称：** 获取角色列表

**接口地址：** `/api/v1/roles`

**请求方式：** GET

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "name": "系统管理员",
      "description": "システム最高権限",
      "is_system": 1
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### createRole — 新增角色

**接口名称：** 新增角色

**接口地址：** `/api/v1/roles`

**请求方式：** POST

```json
{ "name": "新規ロール", "description": "カスタムロール" }
```

### updateRole — 修改角色

**接口名称：** 修改角色

**接口地址：** `/api/v1/roles/{id}`

**请求方式：** PUT

> 系统预置角色（is_system=1）名称不可修改

### assignPermissions — 分配权限

**接口名称：** 分配权限

**功能描述：** 为角色分配权限（覆盖式全量提交）

**接口地址：** `/api/v1/roles/{id}/permissions`

**请求方式：** PUT

```json
{
  "permissions": ["dormitory:create", "dormitory:edit", "room:view"]
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| permissions | array | 是 | 权限编码列表 | ["dormitory:create"] |

---

## 四、操作ログ

### getAuditLogs — 获取操作日志列表

**接口名称：** 获取操作日志列表

**接口地址：** `/api/v1/audit-logs`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| module | string | 否 | 模块（dormitory/room/occupancy/...） | dormitory |
| action | string | 否 | 操作类型 | create |
| user_id | int | 否 | 操作用户ID | 1 |
| start_date | string | 否 | 开始日期 | 2026-01-01 |
| end_date | string | 否 | 结束日期 | 2026-12-31 |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "user_id": 1, "user_name": "admin",
      "action": "create", "module": "dormitory",
      "target_type": "dormitories", "target_id": 1,
      "detail": "{\"before\":null,\"after\":{\"name\":\"男性寮A\"}}",
      "ip_address": "192.168.1.100",
      "created_at": "2026-01-01 09:00:00"
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### exportAuditLogs — 导出操作日志

**接口名称：** 导出操作日志

**接口地址：** `/api/v1/audit-logs/export`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| start_date | string | 否 | 开始日期 |
| end_date | string | 否 | 结束日期 |

**响应：** 二进制 Excel 文件

---

## 五、システム設定

### getSettings — 获取所有配置

**接口名称：** 获取所有系统配置

**接口地址：** `/api/v1/settings`

**请求方式：** GET

```json
{
  "error": 0,
  "body": {
    "system.name": "寮管理システム",
    "fee.default_unit_price": 800,
    "import.max_file_size": 10,
    "backup.enabled": true,
    "backup.retention_days": 30
  },
  "message": "获取成功",
  "success": true
}
```

### updateSetting — 更新配置

**接口名称：** 更新系统配置

**接口地址：** `/api/v1/settings/{key}`

**请求方式：** PUT

```json
{ "config_value": "新システム名" }
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| config_value | any | 是 | 配置值 | 新システム名 |

### 预设配置项

| 配置键 | 说明 | 默认值 |
|-------|------|--------|
| system.name | 系统名称 | 寮管理システム |
| fee.default_unit_price | 默认每平米单价 | 800 |
| import.max_file_size | 导入文件最大大小(MB) | 10 |
| backup.enabled | 是否启用自动备份 | true |
| backup.retention_days | 备份保留天数 | 30 |
