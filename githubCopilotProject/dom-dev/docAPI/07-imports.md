# imports.js — データインポートAPI

> **对应文件:** `src/api/imports.js`

---

## uploadImportFile — 上传并解析Excel

**接口名称：** 上传并解析Excel

**功能描述：** 上传 .xlsx 文件，解析后返回预览数据和字段映射建议

**接口地址：** `/api/v1/imports/upload`

**请求方式：** POST

### 请求参数

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| file | file | 是 | Excel文件（.xlsx，最大10MB） | dormitory.xlsx |
| import_type | string | 是 | 导入类型（dormitory/room/occupancy/resident） | dormitory |

请求格式：`multipart/form-data`

---

## getImportPreview — 获取预览数据

**接口名称：** 获取预览数据

**功能描述：** 获取上传后的Excel预览数据（前10行）

**接口地址：** `/api/v1/imports/{job_id}/preview`

**请求方式：** GET

---

## executeImport — 执行导入

**接口名称：** 执行导入

**功能描述：** 确认映射后执行导入。大数据量（>1000行）异步处理

**接口地址：** `/api/v1/imports/{job_id}/execute`

**请求方式：** POST

---

## getImportResult — 查询导入结果

**接口名称：** 查询导入结果

**接口地址：** `/api/v1/imports/{job_id}`

**请求方式：** GET

```json
{
  "error": 0,
  "body": {
    "job_id": "a1b2c3d4-...",
    "file_name": "dormitory_import.xlsx",
    "import_type": "dormitory",
    "total_rows": 10, "success_rows": 10, "error_rows": 0,
    "status": "done",
    "error_detail": null,
    "created_by": 1,
    "created_at": "2026-04-01 10:00:00",
    "updated_at": "2026-04-01 10:05:00"
  },
  "message": "获取成功",
  "success": true
}
```

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| body.job_id | string | 是 | UUID任务标识 | a1b2c3d4-... |
| body.file_name | string | 是 | 文件名 | dormitory_import.xlsx |
| body.import_type | string | 是 | 导入类型 | dormitory |
| body.total_rows | int | 是 | 总行数 | 10 |
| body.success_rows | int | 是 | 成功行数 | 10 |
| body.error_rows | int | 是 | 失败行数 | 0 |
| body.status | string | 是 | 状态(pending/processing/done/failed) | done |
| body.error_detail | string | 否 | 错误明细（单元格级别JSON） | null |

---

## getImportJobs — 获取导入任务列表

**接口名称：** 获取导入任务列表

**接口地址：** `/api/v1/imports`

**请求方式：** GET

| 参数名 | 类型 | 必填 | 说明 | 示例值 |
|-------|------|-----|------|--------|
| status | string | 否 | 状态过滤 | done |
| page | int | 否 | 页码 | 1 |
| page_size | int | 否 | 每页数量 | 10 |

---

## getMappings — 获取字段映射配置

**接口名称：** 获取字段映射配置

**接口地址：** `/api/v1/imports/mappings/{import_type}`

**请求方式：** GET

---

## saveMappings — 保存字段映射

**接口名称：** 保存字段映射

**接口地址：** `/api/v1/imports/mappings/{import_type}`

**请求方式：** PUT
