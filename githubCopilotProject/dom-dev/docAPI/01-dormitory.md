# dormitory.js — 寮情報API

> **对应文件:** `src/api/dormitory.js`

---

## getDormitories — 获取寮列表

**接口名称：** 获取寮列表

**功能描述：** 分页查询寮信息列表，支持关键词搜索

**接口地址：** `/api/v1/dormitories`

**请求方式：** GET

### 请求参数

```json
{ "q": "", "page": 1, "page_size": 10 }
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| q | string | 否 | 寮名称/地址搜索 | 男性寮 |
| page | int | 否 | 页码（默认1） | 1 |
| page_size | int | 否 | 每页数量（默认10） | 20 |

### 响应参数

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1,
      "name": "男性寮A",
      "address": "東京都新宿区...",
      "layout": "1K",
      "dormitory_type": "男性寮",
      "total_rooms": 30,
      "remark": "男性社員専用寮",
      "is_deleted": 0,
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
| body.list[].id | int | 是 | 寮ID | 1 |
| body.list[].name | string | 是 | 寮名称 | 男性寮A |
| body.list[].address | string | 是 | 地址 | 東京都新宿区... |
| body.list[].layout | string | 否 | 间取り | 1K |
| body.list[].dormitory_type | string | 是 | 寮种别 | 男性寮 |
| body.list[].total_rooms | int | 是 | 总房间数 | 30 |
| body.list[].remark | string | 否 | 备注 | 男性社員専用寮 |
| body.list[].is_deleted | int | 是 | 逻辑删除（0正常/1删除） | 0 |
| body.meta.total | int | 是 | 总记录数 | 5 |

---

## getDormitory — 获取寮详情

**接口名称：** 获取寮详情

**接口地址：** `/api/v1/dormitories/{id}`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| id | int | 是 | 寮ID（路径参数） | 1 |

---

## createDormitory — 新增寮

**接口名称：** 新增寮

**接口地址：** `/api/v1/dormitories`

**请求方式：** POST

### 请求参数

```json
{
  "name": "男性寮F",
  "address": "東京都千代田区6-6-6",
  "layout": "1K",
  "dormitory_type": "男性寮",
  "remark": "新規男性寮"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| name | string | 是 | 寮名称 | 男性寮F |
| address | string | 是 | 地址 | 東京都千代田区6-6-6 |
| layout | string | 否 | 间取り | 1K |
| dormitory_type | string | 是 | 寮种别 | 男性寮 |
| remark | string | 否 | 备注 | 新規男性寮 |

---

## updateDormitory — 修改寮

**接口名称：** 修改寮

**接口地址：** `/api/v1/dormitories/{id}`

**请求方式：** PUT

### 请求参数

```json
{
  "name": "男性寮A（改）",
  "address": "東京都新宿区...",
  "layout": "1DK",
  "dormitory_type": "男性寮",
  "remark": "更新备注"
}
```

---

## deleteDormitory — 删除寮

**接口名称：** 删除寮（逻辑删除）

**接口地址：** `/api/v1/dormitories/{id}`

**请求方式：** DELETE

**功能说明：** 逻辑删除 `is_deleted=1`。有入住记录的寮不可删除。
