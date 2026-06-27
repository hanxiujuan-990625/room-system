# API 文档生成规则

> **版本:** v1.0  
> **適用対象:** API 設計・実装時  
> **目的:** API ドキュメントの統一フォーマットを定義し、入出力・エンドポイント変更時に常に最新を維持する

---

## 1. 文档同步要求

**当生成或修改API接口时，以下内容变更必须同步更新API文档：**

| 变更类型 | 必須更新 |
|---|---|
| 入参结构变更 | ✅ 必須 |
| 返回参数变更 | ✅ 必須 |
| URL地址变更 | ✅ 必須 |
| 请求方式变更 | ✅ 必須 |

---

## 2. 文档格式标准

### 2.1 基本信息

```markdown
## 接口名称

**接口名称：** 简短描述接口功能

**功能描述：** 详细描述接口的业务用途

**接口地址：** /api/endpoint

**请求方式：** GET/POST
```

### 2.2 功能说明

```markdown
### 功能说明

详细描述接口的业务逻辑，可以使用流程图或时序图：

```mermaid
sequenceDiagram
  participant Client
  participant Server
  Client->>Server: 请求数据
  Server-->>Client: 返回结果
```
```

### 2.3 请求参数

```markdown
### 请求参数

```json
{
  "page": 1,
  "page_size": 10,
  "status": "active"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| page | int | 否 | 页码（默认1） | 2 |
| page_size | int | 否 | 每页数量（默认10） | 20 |
| status | string | 否 | 状态过滤 | active |
```
```

### 2.4 响应参数

```markdown
### 响应参数

```json
{
  "error": 0,
  "body": {
    "user_id": 1,
    "username": "admin",
    "email": "admin@example.com",
    "status": "active"
  },
  "message": "获取用户基本信息成功",
  "success": true
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| error | int | 是 | 错误码 | 0 |
| body | object | 是 | 响应数据 |  |
| body.user_id | int | 是 | 用户ID | 1 |
| body.username | string | 是 | 用户名 | admin |
| body.email | string | 是 | 邮箱 | admin@example.com |
| body.status | string | 是 | 用户状态 | active |
| message | string | 是 | 响应消息 | 获取用户基本信息成功 |
| success | bool | 是 | 是否成功 | true |
```
```

**注意：** 如果body是对象，需要列出所有子字段，格式为 `body.字段名`

---

## 3. 完整示例

以下是一个完整的 API 文档示例：

---

## 获取用户列表

**接口名称：** 获取用户列表

**功能描述：** 分页查询系统用户列表，支持按用户名搜索和状态过滤

**接口地址：** /api/v1/users

**请求方式：** GET

### 功能说明

管理员通过此接口获取用户列表，支持关键词搜索、分页查询。默认返回第一页，每页10条数据。

```mermaid
sequenceDiagram
  participant Client
  participant Server
  participant Database
  Client->>Server: GET /api/v1/users?q=&page=1&page_size=10
  Server->>Database: SELECT * FROM users
  Database-->>Server: 用户数据列表
  Server-->>Client: 返回分页后的用户列表
```

### 请求参数

```json
{
  "q": "admin",
  "page": 1,
  "page_size": 10
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| q | string | 否 | 搜索关键词（用户名/显示名） | admin |
| page | int | 否 | 页码（默认1） | 1 |
| page_size | int | 否 | 每页数量（默认10） | 20 |

### 响应参数

```json
{
  "error": 0,
  "body": {
    "list": [
      {
        "id": 1,
        "username": "admin",
        "display_name": "系统管理员",
        "email": "admin@example.com",
        "role_id": 1,
        "role_name": "系统管理员",
        "is_active": 1,
        "last_login_at": "2026-06-12 08:00:00"
      }
    ],
    "meta": {
      "total": 5,
      "page": 1,
      "page_size": 10
    }
  },
  "message": "获取成功",
  "success": true
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| error | int | 是 | 错误码（0成功） | 0 |
| body | object | 是 | 响应数据 |  |
| body.list | array | 是 | 用户列表 |  |
| body.list[].id | int | 是 | 用户ID | 1 |
| body.list[].username | string | 是 | 用户名 | admin |
| body.list[].display_name | string | 是 | 显示名称 | 系统管理员 |
| body.list[].email | string | 否 | 邮箱 | admin@example.com |
| body.list[].role_id | int | 是 | 角色ID | 1 |
| body.list[].role_name | string | 是 | 角色名称 | 系统管理员 |
| body.list[].is_active | int | 是 | 是否启用（1启用/0禁用） | 1 |
| body.list[].last_login_at | string | 否 | 最后登录时间 | 2026-06-12 08:00:00 |
| body.meta | object | 是 | 分页信息 |  |
| body.meta.total | int | 是 | 总记录数 | 5 |
| body.meta.page | int | 是 | 当前页码 | 1 |
| body.meta.page_size | int | 是 | 每页数量 | 10 |
| message | string | 是 | 响应消息 | 获取成功 |
| success | bool | 是 | 是否成功 | true |

---

## 4. 常见响应错误码

| 错误码 | 说明 |
|-------|------|
| 0 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证（需要登录） |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## 5. 执行检查清单

- [ ] 入参结构是否有变更？→ 已同步更新文档
- [ ] 返回参数是否有变更？→ 已同步更新文档
- [ ] URL地址是否有变更？→ 已同步更新文档
- [ ] 请求方式是否有变更？→ 已同步更新文档
- [ ] body内子字段是否已展开（`body.xxx` 格式）？
- [ ] 参数表的「类型」「必填」「说明」「示例值」是否完整？
- [ ] JSON示例与实际返回格式是否一致？
