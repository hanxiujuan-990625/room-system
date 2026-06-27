# resident.js — 入居者情報API

> **对应文件:** `src/api/resident.js`

---

## getResidents — 获取入居者列表

**接口名称：** 获取入居者列表

**接口地址：** `/api/v1/residents`

**请求方式：** GET

### 请求参数

```json
{ "q": "", "gender": "male", "department": "営業部", "page": 1, "page_size": 10 }
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| q | string | 否 | 姓名/工号搜索 | 山田 |
| gender | string | 否 | 性别（male/female） | male |
| department | string | 否 | 部门 | 営業部 |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

### 响应参数

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "employee_id": "EMP001",
      "name": "山田太郎", "name_en": "Yamada Taro",
      "gender": "male", "department": "営業部",
      "employee_type": "正社員", "phone": "090-1111-1111",
      "email": "yamada.taro@example.com",
      "is_active": 1,
      "created_at": "2026-01-01 09:00:00",
      "updated_at": "2026-01-01 09:00:00"
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| body.list[].id | int | 是 | 入居者ID | 1 |
| body.list[].employee_id | string | 是 | 工号（唯一） | EMP001 |
| body.list[].name | string | 是 | 姓名（日文） | 山田太郎 |
| body.list[].name_en | string | 否 | 姓名（英文） | Yamada Taro |
| body.list[].gender | string | 是 | 性别 | male |
| body.list[].department | string | 否 | 部门 | 営業部 |
| body.list[].employee_type | string | 否 | 员工类别 | 正社員 |
| body.list[].phone | string | 否 | 电话 | 090-1111-1111 |
| body.list[].email | string | 否 | 邮箱 | yamada.taro@example.com |
| body.list[].is_active | int | 是 | 在职（1在职/0退职） | 1 |

---

## getResident — 获取入居者详情

**接口名称：** 获取入居者详情

**接口地址：** `/api/v1/residents/{id}`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | int | 是 | 入居者ID（路径参数） | 1 |

---

## syncResident — 同步入居者信息

**接口名称：** 同步入居者信息

**功能描述：** 外部系统同步或手动新增。employee_id 唯一，重复时更新

**接口地址：** `/api/v1/residents/sync`

**请求方式：** POST

### 请求参数

```json
{
  "employee_id": "EMP006",
  "name": "渡辺健一",
  "name_en": "Watanabe Kenichi",
  "gender": "male",
  "department": "開発部",
  "employee_type": "正社員",
  "phone": "090-6666-6666",
  "email": "watanabe@example.com"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| employee_id | string | 是 | 工号 | EMP006 |
| name | string | 是 | 姓名 | 渡辺健一 |
| name_en | string | 否 | 姓名(英) | Watanabe Kenichi |
| gender | string | 是 | 性别（male/female） | male |
| department | string | 否 | 部门 | 開発部 |
| employee_type | string | 否 | 员工类别 | 正社員 |
| phone | string | 否 | 联系电话 | 090-6666-6666 |
| email | string | 否 | 邮箱 | watanabe@example.com |
