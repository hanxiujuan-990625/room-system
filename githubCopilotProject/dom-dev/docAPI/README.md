# 寮管理システム API 文档

> **版本:** v1.0  
> **更新日:** 2026-06-12  
> **ベースURL:** `/api/v1`  
> **認証方式:** Bearer Token（JWT）

---

## API 模块一览

| # | 文件 | 对应API文件 | 说明 |
|---|------|-----------|------|
| 1 | `01-dormitory.md` | `api/dormitory.js` | 寮情報CRUD |
| 2 | `02-room.md` | `api/room.js` | 部屋CRUD + 空室 + 部屋備品 |
| 3 | `03-resident.md` | `api/resident.js` | 入居者情報 |
| 4 | `04-occupancy.md` | `api/occupancy.js` | 入退寮（申請/審査/割当/退居） |
| 5 | `05-billing.md` | `api/billing.js` | 費用規則 + 請求書 + 支払い |
| 6 | `06-item.md` | `api/item.js` | 備品CRUD + 入出庫 + 在庫警告 |
| 7 | `07-imports.md` | `api/imports.js` | データインポート |
| 8 | `08-system.md` | `api/system.js` | 認証 + ユーザー + ロール + ログ + 設定 |

---

## 共通响应格式

```json
{
  "error": 0,
  "body": {},
  "message": "操作成功",
  "success": true
}
```

## 共通错误码

| 错误码 | 说明 |
|-------|------|
| 0 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证 |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 500 | 服务器错误 |

> **文档规则:** `CodeGraphy/APIドキュメント生成規則.md`
