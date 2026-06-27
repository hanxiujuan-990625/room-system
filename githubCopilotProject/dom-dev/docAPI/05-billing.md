# billing.js — 寮費API

> **对应文件:** `src/api/billing.js`  
> **包含:** 費用規則 + 請求書 + 支払い記録

---

## 一、費用規則

### getFeeRules — 获取费用规则列表

**接口名称：** 获取费用规则列表

**接口地址：** `/api/v1/fee-rules`

**请求方式：** GET

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "rule_name": "標準単価",
      "room_type": null, "base_price_per_sqm": 800.00,
      "dormitory_type": null,
      "effective_from": "2026-01-01", "effective_to": null,
      "is_active": 1
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### createFeeRule — 新增费用规则

**接口名称：** 新增费用规则

**接口地址：** `/api/v1/fee-rules`

**请求方式：** POST

```json
{
  "rule_name": "新規単価", "room_type": "1K",
  "base_price_per_sqm": 750.00, "dormitory_type": "男性寮",
  "effective_from": "2026-07-01", "effective_to": null,
  "is_active": 1
}
```

### updateFeeRule — 修改费用规则

**接口名称：** 修改费用规则

**接口地址：** `/api/v1/fee-rules/{id}`

**请求方式：** PUT

---

## 二、請求書

### getBills — 获取账单列表

**接口名称：** 获取账单列表

**接口地址：** `/api/v1/bills`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| year | int | 否 | 年份 | 2026 |
| month | int | 否 | 月份 | 4 |
| resident_id | int | 否 | 入居者ID | 1 |
| status | string | 否 | unconfirmed/confirmed/disputed | unconfirmed |
| q | string | 否 | 员工搜索 | 山田 |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

```json
{
  "error": 0,
  "body": {
    "list": [{
      "id": 1, "resident_id": 1, "occupancy_id": 1,
      "resident_name": "山田太郎", "employee_id": "EMP001",
      "dormitory_name": "男性寮A", "room_name": "102",
      "billing_year": 2026, "billing_month": 4,
      "amount": 16000.00, "days_count": 30,
      "room_area": 20.00, "unit_price": 800.00,
      "calculation_detail": "20m2 x 800円 x 30日 / 30日 = 16,000円",
      "status": "confirmed",
      "confirmed_by": 1, "confirmed_at": "2026-05-01 10:00:00"
    }],
    "meta": { "total": 5, "page": 1, "page_size": 10 }
  },
  "message": "获取成功",
  "success": true
}
```

### getBill — 获取账单详情

**接口名称：** 获取账单详情

**接口地址：** `/api/v1/bills/{id}`

**请求方式：** GET

### calculateBills — 手动触发费用计算

**接口名称：** 手动触发费用计算

**功能描述：** 月费用 = (房间面积 × 每平米单价) / 当月天数 × 入住天数（日割计算）

**接口地址：** `/api/v1/bills/calculate`

**请求方式：** POST

```json
{ "year": 2026, "month": 6, "resident_ids": [1, 2, 3] }
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| year | int | 是 | 计算年份 | 2026 |
| month | int | 是 | 计算月份 | 6 |
| resident_ids | array | 否 | 指定入居者（不填则全部） | [1,2,3] |

### confirmBill — 确认账单

**接口名称：** 确认账单

**功能描述：** 确认后不可修改，需调整则创建调整单

**接口地址：** `/api/v1/bills/{id}/confirm`

**请求方式：** PUT

```json
{ "remark": "確認済み" }
```

### exportBills — 导出费用报表

**接口名称：** 导出费用报表

**接口地址：** `/api/v1/bills/export`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|-----|------|
| year | int | 否 | 年份 |
| month | int | 否 | 月份 |
| resident_id | int | 否 | 入居者ID |

**响应：** 二进制 Excel 文件

---

## 三、支払い記録

### getPayments — 获取付款记录列表

**接口名称：** 获取付款记录列表

**接口地址：** `/api/v1/payments`

**请求方式：** GET

### createPayment — 新增付款记录

**接口名称：** 新增付款记录

**接口地址：** `/api/v1/payments`

**请求方式：** POST

```json
{
  "bill_id": 1, "paid_amount": 16000.00,
  "paid_at": "2026-06-15", "payment_method": "銀行振込",
  "remark": "6月分"
}
```
