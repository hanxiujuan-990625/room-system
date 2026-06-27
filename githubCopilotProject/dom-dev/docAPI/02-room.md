# room.js — 部屋情報API

> **对应文件:** `src/api/room.js`  
> **包含:** 部屋CRUD + 空室照会 + 部屋備品

---

## 一、部屋CRUD

### getRooms — 获取房间列表

**接口名称：** 获取房间列表

**接口地址：** `/api/v1/rooms`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitory_id | int | 否 | 所属寮ID | 1 |
| status | string | 否 | 状态（available/occupied/maintenance） | available |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

### getRoom — 获取房间详情

**接口名称：** 获取房间详情

**接口地址：** `/api/v1/rooms/{id}`

**请求方式：** GET

### createRoom — 新增房间

**接口名称：** 新增房间

**接口地址：** `/api/v1/rooms`

**请求方式：** POST

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitory_id | int | 是 | 所属寮ID | 1 |
| name | string | 是 | 房间名称（同寮内唯一） | 104 |
| floor | int | 否 | 楼层 | 1 |
| area | decimal | 是 | 面积(㎡) | 20.00 |
| capacity | int | 是 | 定员 | 2 |
| status | string | 是 | 状态（默认available） | available |
| has_aircon | int | 否 | 是否有空调（0/1） | 1 |

### updateRoom — 修改房间

**接口名称：** 修改房间

**接口地址：** `/api/v1/rooms/{id}`

**请求方式：** PUT

### deleteRoom — 删除房间

**接口名称：** 删除房间（逻辑删除）

**接口地址：** `/api/v1/rooms/{id}`

**请求方式：** DELETE

**功能说明：** 仅 `available` 状态允许删除。

---

## 二、空室管理

### getVacantRooms — 查询空房

**接口名称：** 查询空房

**接口地址：** `/api/v1/rooms/vacant`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| dormitory_id | int | 否 | 寮ID | 1 |
| dormitory_type | string | 否 | 寮种别（男性寮/女性寮/混合寮） | 男性寮 |
| gender | string | 否 | 入居者性别（性别约束） | male |
| has_aircon | int | 否 | 是否有空调 | 1 |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "name": "101", "floor": 1, "area": 18.50,
      "capacity": 1, "current_occupied": 0, "available_beds": 1,
      "dormitory_name": "男性寮A", "has_aircon": 1,
      "monthly_fee_estimate": 14800
    }],
    "meta": { "total": 3, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### recommendRoom — 智能推荐空房

**接口名称：** 智能推荐空房

**接口地址：** `/api/v1/rooms/recommend`

**请求方式：** POST

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| resident_id | int | 是 | 入居者ID | 1 |
| preferred_dormitory_type | string | 否 | 期望寮种别 | 男性寮 |
| preferred_floor | int | 否 | 期望楼层 | 2 |

---

## 三、房间備品

### getRoomItems — 获取房间备品清单

**接口名称：** 获取房间备品清单

**接口地址：** `/api/v1/rooms/{id}/items`

**请求方式：** GET

```json
{
  "error": 0,
  "body": {
    "room_id": 2, "room_name": "102",
    "list": [{
      "id": 1, "item_id": 1,
      "item_name": "シングルベッド",
      "quantity": 2, "status": "active"
    }]
  },
  "message": "获取成功",
  "success": true
}
```

### assignRoomItem — 为房间分配备品

**接口名称：** 为房间分配备品

**接口地址：** `/api/v1/rooms/{id}/items`

**请求方式：** POST

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| item_id | int | 是 | 备品ID | 1 |
| quantity | int | 否 | 数量（默认1） | 1 |

### updateRoomItem — 更新房间备品状态

**接口名称：** 更新房间备品状态

**接口地址：** `/api/v1/rooms/{id}/items/{item_id}`

**请求方式：** PUT

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| status | string | 是 | active/discarded/stored | discarded |

### removeRoomItem — 移除房间备品

**接口名称：** 移除房间备品

**接口地址：** `/api/v1/rooms/{id}/items/{item_id}`

**请求方式：** DELETE
