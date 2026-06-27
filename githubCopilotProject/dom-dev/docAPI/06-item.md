# item.js — 備品API

> **对应文件:** `src/api/item.js`  
> **包含:** 備品CRUD + 入出庫 + 在庫警告

---

## 一、備品CRUD

### getItems — 获取备品列表

**接口名称：** 获取备品列表

**接口地址：** `/api/v1/items`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| category | string | 否 | 分类（家具/家电/寝具/その他） | 家具 |
| q | string | 否 | 备品名称搜索 | ベッド |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "name": "シングルベッド",
      "category": "家具", "unit": "台",
      "total_quantity": 50, "available_quantity": 45,
      "remark": "スチール製", "is_deleted": 0
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### getItem — 获取备品详情

**接口名称：** 获取备品详情

**接口地址：** `/api/v1/items/{id}`

**请求方式：** GET

### createItem — 新增备品

**接口名称：** 新增备品

**接口地址：** `/api/v1/items`

**请求方式：** POST

```json
{
  "name": "冷蔵庫", "category": "家電", "unit": "台",
  "total_quantity": 10, "remark": "小型冷蔵庫"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| name | string | 是 | 备品名称 | 冷蔵庫 |
| category | string | 是 | 分类 | 家電 |
| unit | string | 是 | 单位 | 台 |
| total_quantity | int | 是 | 总数量 | 10 |
| remark | string | 否 | 备注 | 小型冷蔵庫 |

### updateItem — 修改备品

**接口名称：** 修改备品

**接口地址：** `/api/v1/items/{id}`

**请求方式：** PUT

### deleteItem — 删除备品

**接口名称：** 删除备品

**接口地址：** `/api/v1/items/{id}`

**请求方式：** DELETE

---

## 二、入出庫

### stockIn — 入库

**接口名称：** 备品入库

**功能描述：** 增加库存，自动更新 `available_quantity`

**接口地址：** `/api/v1/items/{id}/stock-in`

**请求方式：** POST

```json
{ "quantity": 10, "remark": "新規入庫" }
```

### stockOut — 出库

**接口名称：** 备品出库

**功能描述：** 减少库存。出库量不能超过 `available_quantity`

**接口地址：** `/api/v1/items/{id}/stock-out`

**请求方式：** POST

```json
{
  "quantity": 1, "occupancy_id": 1,
  "room_id": 2, "remark": "入居用割当"
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| quantity | int | 是 | 出库数量 | 1 |
| occupancy_id | int | 否 | 关联入居履历 | 1 |
| room_id | int | 否 | 关联房间 | 2 |
| remark | string | 否 | 备注 | 入居用割当 |

---

## 三、在庫警告

### getLowStockItems — 获取库存预警列表

**接口名称：** 获取库存预警列表

**功能描述：** 获取库存低于阈值的备品（默认阈值：available_quantity < total_quantity×20%）

**接口地址：** `/api/v1/items/low-stock`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| threshold | int | 否 | 预警阈值百分比（默认20） | 20 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 3, "name": "エアコン",
      "category": "家電",
      "total_quantity": 40, "available_quantity": 5
    }]
  },
  "message": "获取成功",
  "success": true
}
```
