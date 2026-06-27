# occupancy.js — 入退寮API

> **对应文件:** `src/api/occupancy.js`  
> **包含:** 入居申請 + 審査 + 部屋割当 + 退居処理

---

## 一、入居申請

### getApplications — 获取申请列表

**接口名称：** 获取入居申请列表

**接口地址：** `/api/v1/move-in/applications`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| status | string | 否 | 状态（pending/approved/rejected） | pending |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

### getApplication — 获取申请详情

**接口名称：** 获取申请详情

**接口地址：** `/api/v1/move-in/applications/{id}`

**请求方式：** GET

### createApplication — 提交入居申请

**接口名称：** 提交入居申请

**接口地址：** `/api/v1/move-in/applications`

**请求方式：** POST

```json
{
  "resident_id": 1,
  "preferred_dormitory_type": "男性寮",
  "preferred_room_id": null,
  "expected_date": "2026-07-01",
  "reason": "転勤のため宿舍が必要"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| resident_id | int | 是 | 申请员工ID | 1 |
| preferred_dormitory_type | string | 否 | 期望寮种别 | 男性寮 |
| preferred_room_id | int | 否 | 期望房间ID | null |
| expected_date | string | 是 | 期望入居日（YYYY-MM-DD） | 2026-07-01 |
| reason | string | 否 | 申请理由 | 転勤のため宿舍が必要 |

---

## 二、審査

### approveApplication — 审批通过

**接口名称：** 审批通过

**接口地址：** `/api/v1/move-in/applications/{id}/approve`

**请求方式：** PUT

```json
{ "reviewer_comment": "承認します" }
```

### rejectApplication — 审批拒绝

**接口名称：** 审批拒绝

**接口地址：** `/api/v1/move-in/applications/{id}/reject`

**请求方式：** PUT

```json
{ "reviewer_comment": "不承認" }
```

---

## 三、部屋割当

### assignRoom — 分配房间

**接口名称：** 分配房间

**功能描述：** 为入居者分配房间，创建入居履历，更新房间状态为 occupied。使用事务+行锁防止超卖。

**接口地址：** `/api/v1/occupancy/assign`

**请求方式：** POST

```json
{
  "resident_id": 1,
  "room_id": 1,
  "check_in_date": "2026-07-01",
  "first_dormitory_date": "2026-07-01"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| resident_id | int | 是 | 入居者ID | 1 |
| room_id | int | 是 | 房间ID | 1 |
| check_in_date | string | 是 | 入居日期 | 2026-07-01 |
| first_dormitory_date | string | 否 | 初次使用宿舍日 | 2026-07-01 |

---

## 四、入退履歴

### getOccupancyHistory — 获取入退履历列表

**接口名称：** 获取入退履历列表

**接口地址：** `/api/v1/occupancy/history`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| resident_id | int | 否 | 入居者ID | 1 |
| room_id | int | 否 | 房间ID | 2 |
| status | string | 否 | active/ended | active |
| q | string | 否 | 姓名/工号搜索 | 山田 |
| start_date | string | 否 | 入居日(開始) | 2026-01-01 |
| end_date | string | 否 | 入居日(終了) | 2026-12-31 |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "resident_id": 1, "room_id": 2,
      "resident_name": "山田太郎", "employee_id": "EMP001",
      "dormitory_name": "男性寮A", "room_name": "102",
      "check_in_date": "2026-04-01", "check_out_date": null,
      "first_dormitory_date": "2026-04-01",
      "check_out_reason": null, "status": "active",
      "approved_by": 1, "approved_at": "2026-03-30 10:00:00"
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### getOccupancyDetail — 获取履历详情

**接口名称：** 获取履历详情

**接口地址：** `/api/v1/occupancy/history/{id}`

**请求方式：** GET

---

## 五、退居処理

### checkoutOccupancy — 退居处理

**接口名称：** 退居处理

**功能描述：** 退居登记，更新履历为 ended，释放房间为 available

**接口地址：** `/api/v1/occupancy/{id}/checkout`

**请求方式：** PUT

```json
{
  "check_out_date": "2026-06-30",
  "check_out_reason": "退職のため"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| check_out_date | string | 是 | 退居日（>=入居日） | 2026-06-30 |
| check_out_reason | string | 是 | 退居理由 | 退職のため |
