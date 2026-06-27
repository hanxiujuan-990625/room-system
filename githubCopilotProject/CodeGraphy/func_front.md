# 前端功能文档 (func_front.md)

> **最终更新:** 2026-06-11  
> **プロジェクト:** 寮管理システム (dom-dev)  
> **技術スタック:** Vue 3 + Vite + Element Plus + Axios + Pinia + ECharts

---

## 目次

1. [Views（页面视图）](#1-views页面视图)
2. [Components（公共组件）](#2-components公共组件)
3. [Layout（布局组件）](#3-layout布局组件)
4. [Api（接口模块）](#4-api接口模块)
5. [Store（状态管理）](#5-store状态管理)
6. [Utils（工具函数）](#6-utils工具函数)
7. [Router（路由配置）](#7-router路由配置)
8. [全体構成図](#8-全体構成図)

---

## 1. Views（页面视图）

### 1.1 ログイン（Login）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/login/index.vue` |
| **ルート** | `/login` |
| **説明** | システムログインページ。ユーザー名・パスワードで認証 |
| **主な機能** | フォームバリデーション、JWT認証、ログイン成功後ダッシュボードへ遷移 |

### 1.2 ダッシュボード（Dashboard）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/dashboard/index.vue` |
| **ルート** | `/dashboard` |
| **説明** | トップページ。統計情報とEChartsグラフを表示 |
| **主な機能** | 寮数・部屋数・入居者数・在住者数の表示、部屋ステータス分布（円グラフ）、月別入退居推移（棒グラフ） |
| **呼出API** | `api/dormitory.js` → `getDormitories()`、`api/room.js` → `getRooms()`、`api/resident.js` → `getResidents()`、`api/occupancy.js` → `getOccupancyHistory()` |

### 1.3 寮情報管理（Dormitory）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/dormitory/index.vue` |
| **ルート** | `/dormitory` |
| **説明** | 寮（宿舍楼）のCRUD管理 |
| **主な機能** | 一覧表示、キーワード検索、新規作成、編集、削除（論理削除） |
| **呼出API** | `api/dormitory.js` → `getDormitories()`, `createDormitory()`, `updateDormitory()`, `deleteDormitory()` |
| **呼出Store** | なし（API直接呼出し） |

### 1.4 部屋情報管理（Room）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/room/index.vue` |
| **ルート** | `/room` |
| **説明** | 部屋のCRUD管理 |
| **主な機能** | 一覧表示、寮フィルター・状態フィルター、新規作成、編集、削除 |
| **呼出API** | `api/room.js` → `getRooms()`, `createRoom()`, `updateRoom()`, `deleteRoom()` |
| **依存関係** | 寮一覧を `api/dormitory.js` → `getDormitories()` から取得 |

### 1.5 入居者情報（Resident）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/resident/index.vue` |
| **ルート** | `/resident` |
| **説明** | 入居者（従業員）の情報参照と同期 |
| **主な機能** | 一覧表示、氏名/工号検索、性別・部門フィルター、詳細表示、情報同期 |
| **呼出API** | `api/resident.js` → `getResidents()`, `getResident()`, `syncResident()` |

### 1.6 空室管理（Vacancy）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/vacancy/index.vue` |
| **ルート** | `/vacancy` |
| **説明** | 空室のリアルタイム照会 |
| **主な機能** | 空室一覧、寮フィルター、性別フィルター、エアコンフィルター、空床数表示、月額費用概算表示 |
| **呼出API** | `api/room.js` → `getVacantRooms()` |
| **依存関係** | 寮一覧を `api/dormitory.js` → `getDormitories()` から取得 |

### 1.7 入退寮管理（Occupancy）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/occupancy/index.vue` |
| **ルート** | `/occupancy` |
| **説明** | 入居申請・審査・部屋割当・退居処理の一元管理 |
| **主な機能** | **入居申請タブ**: 申請作成・承認・却下、**在住リストタブ**: 在住者一覧・退居処理、**入退履歴タブ**: 履歴検索・フィルター |
| **呼出API** | `api/occupancy.js` → `getApplications()`, `createApplication()`, `approveApplication()`, `rejectApplication()`, `getOccupancyHistory()`, `checkoutOccupancy()` |
| **依存関係** | 入居者検索に `api/resident.js` → `getResidents()` |

### 1.8 寮費管理（Billing）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/billing/index.vue` |
| **ルート** | `/billing` |
| **説明** | 寮費の自動計算・確認・エクスポート |
| **主な機能** | 請求書一覧、月フィルター、状態フィルター、費用計算実行、確認処理、Excelエクスポート、詳細ポップアップ（計算明細表示） |
| **呼出API** | `api/billing.js` → `getBills()`, `getBill()`, `calculateBills()`, `confirmBill()`, `exportBills()` |

### 1.9 費用規則管理（FeeRules）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/billing/FeeRules.vue` |
| **ルート** | `/fee-rules` |
| **説明** | 費用計算ルールの管理 |
| **主な機能** | 一覧表示、新規作成、編集（単価・適用条件・有効期限） |
| **呼出API** | `api/billing.js` → `getFeeRules()`, `createFeeRule()`, `updateFeeRule()` |

### 1.10 備品管理（Items）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/items/index.vue` |
| **ルート** | `/items` |
| **説明** | 備品の在庫管理と入出庫 |
| **主な機能** | 一覧表示、分類フィルター、検索、入庫・出庫操作、在庫警告（低在庫ハイライト） |
| **呼出API** | `api/item.js` → `getItems()`, `createItem()`, `updateItem()`, `deleteItem()`, `stockIn()`, `stockOut()`, `getLowStockItems()` |

### 1.11 部屋備品管理（RoomItems）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/items/RoomItems.vue` |
| **ルート** | `/rooms/:id/items` |
| **説明** | 特定部屋の備品割当・状態管理 |
| **主な機能** | 部屋の備品一覧、備品割当、状態更新（使用中/廃棄/保管中）、備品削除 |
| **呼出API** | `api/room.js` → `getRoomItems()`, `assignRoomItem()`, `updateRoomItem()`, `removeRoomItem()` |

### 1.12 データインポート（Imports）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/imports/index.vue` |
| **ルート** | `/imports` |
| **説明** | Excelデータのアップロードとインポート |
| **主な機能** | ファイルアップロード、インポート種別選択、インポート履歴一覧、インポート実行、結果表示 |
| **呼出API** | `api/imports.js` → `uploadImportFile()`, `getImportJobs()`, `executeImport()`, `getImportResult()` |

### 1.13 ユーザー管理（System Users）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/system/users.vue` |
| **ルート** | `/system/users` |
| **説明** | システムユーザーの管理 |
| **主な機能** | 一覧表示、検索、新規作成、編集、有効/無効切替 |
| **呼出API** | `api/system.js` → `getUsers()`, `createUser()`, `updateUser()`, `toggleUserActive()` |

### 1.14 ロール権限管理（System Roles）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/system/roles.vue` |
| **ルート** | `/system/roles` |
| **説明** | ロールと権限の管理 |
| **主な機能** | 一覧表示、新規作成、編集、権限ツリーによる権限割当 |
| **呼出API** | `api/system.js` → `getRoles()`, `createRole()`, `updateRole()`, `assignPermissions()` |

### 1.15 操作ログ（Audit Logs）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/system/auditLogs.vue` |
| **ルート** | `/system/audit-logs` |
| **説明** | 操作監査ログの照会とエクスポート |
| **主な機能** | 一覧表示、モジュール・操作タイプ・日付範囲フィルター、詳細表示、Excelエクスポート |
| **呼出API** | `api/system.js` → `getAuditLogs()`, `exportAuditLogs()` |

### 1.16 システム設定（System Settings）

| 項目 | 内容 |
|---|---|
| **ファイル** | `views/system/settings.vue` |
| **ルート** | `/system/settings` |
| **説明** | システムパラメータの設定 |
| **主な機能** | システム名称、単価、ファイルサイズ制限、バックアップ設定の編集・保存 |
| **呼出API** | `api/system.js` → `getSettings()`, `updateSetting()` |

---

## 2. Components（公共组件）

> **現状:** 現在共通コンポーネントは `src/components/` に登録されていません。
>
> 各ページ内で閉じたコンポーネント（ダイアログ内フォーム等）は各 `views/` 配下で定義されています。
>
> **今後の課題:** 以下のような汎用コンポーネントを切り出すことを推奨：
> - `SearchForm.vue` — 検索エリアの汎用ラッパー
> - `TablePagination.vue` — テーブル＋ページネーションの汎用ラッパー
> - `FormDialog.vue` — 新規/編集ダイアログの汎用テンプレート

---

## 3. Layout（布局组件）

| ファイル | 説明 | Props / Events |
|---|---|---|
| `layout/index.vue` | メインレイアウト。サイドバー＋ヘッダー＋メインコンテンツ | なし（内部で `useAppStore` を使用） |
| `layout/Sidebar.vue` | 左側ナビゲーションメニュー（Element Plus Menu使用） | なし（`router` と `useAppStore` を使用） |
| `layout/Navbar.vue` | 上部ナビゲーションバー。折りたたみボタン、パンくずリスト、ユーザードロップダウン（パスワード変更含む） | なし（`useAuthStore`, `useAppStore`, `useRouter` を使用） |

---

## 4. Api（接口模块）

### 4.1 `api/dormitory.js` — 寮情報API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `getDormitories(params)` | GET | `/dormitories` | `?q=&page=&page_size=` |
| `getDormitory(id)` | GET | `/dormitories/{id}` | — |
| `createDormitory(data)` | POST | `/dormitories` | Body: `{name, address, layout, dormitory_type, remark}` |
| `updateDormitory(id, data)` | PUT | `/dormitories/{id}` | Body: `{name, address, layout, dormitory_type, remark}` |
| `deleteDormitory(id)` | DELETE | `/dormitories/{id}` | — |

### 4.2 `api/room.js` — 部屋情報API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `getRooms(params)` | GET | `/rooms` | `?dormitory_id=&status=&page=&page_size=` |
| `getRoom(id)` | GET | `/rooms/{id}` | — |
| `createRoom(data)` | POST | `/rooms` | Body: `{dormitory_id, name, floor, area, capacity, status, has_aircon}` |
| `updateRoom(id, data)` | PUT | `/rooms/{id}` | Body: `{name, floor, area, capacity, status, has_aircon}` |
| `deleteRoom(id)` | DELETE | `/rooms/{id}` | — |
| `getVacantRooms(params)` | GET | `/rooms/vacant` | `?dormitory_id=&gender=&has_aircon=&page=&page_size=` |
| `recommendRoom(data)` | POST | `/rooms/recommend` | Body: `{resident_id, preferred_dormitory_type?, preferred_floor?}` |
| `getRoomItems(roomId)` | GET | `/rooms/{id}/items` | — |
| `assignRoomItem(roomId, data)` | POST | `/rooms/{id}/items` | Body: `{item_id, quantity}` |
| `updateRoomItem(roomId, itemId, data)` | PUT | `/rooms/{id}/items/{itemId}` | Body: `{status}` |
| `removeRoomItem(roomId, itemId)` | DELETE | `/rooms/{id}/items/{itemId}` | — |

### 4.3 `api/resident.js` — 入居者API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `getResidents(params)` | GET | `/residents` | `?q=&gender=&department=&page=&page_size=` |
| `getResident(id)` | GET | `/residents/{id}` | — |
| `syncResident(data)` | POST | `/residents/sync` | Body: `{employee_id, name, gender, department, ...}` |

### 4.4 `api/occupancy.js` — 入退寮API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `getApplications(params)` | GET | `/move-in/applications` | `?status=&page=&page_size=` |
| `getApplication(id)` | GET | `/move-in/applications/{id}` | — |
| `createApplication(data)` | POST | `/move-in/applications` | Body: `{resident_id, expected_date, reason, ...}` |
| `approveApplication(id, data)` | PUT | `/move-in/applications/{id}/approve` | Body: `{reviewer_comment}` |
| `rejectApplication(id, data)` | PUT | `/move-in/applications/{id}/reject` | Body: `{reviewer_comment}` |
| `assignRoom(data)` | POST | `/occupancy/assign` | Body: `{resident_id, room_id, check_in_date}` |
| `getOccupancyHistory(params)` | GET | `/occupancy/history` | `?resident_id=&room_id=&status=&page=&page_size=` |
| `getOccupancyDetail(id)` | GET | `/occupancy/history/{id}` | — |
| `checkoutOccupancy(id, data)` | PUT | `/occupancy/{id}/checkout` | Body: `{check_out_date, check_out_reason}` |

### 4.5 `api/billing.js` — 寮費API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `getFeeRules(params)` | GET | `/fee-rules` | `?page=&page_size=` |
| `createFeeRule(data)` | POST | `/fee-rules` | Body: `{rule_name, base_price_per_sqm, effective_from, ...}` |
| `updateFeeRule(id, data)` | PUT | `/fee-rules/{id}` | — |
| `getBills(params)` | GET | `/bills` | `?resident_id=&year=&month=&status=&page=` |
| `getBill(id)` | GET | `/bills/{id}` | — |
| `calculateBills(data)` | POST | `/bills/calculate` | Body: `{year, month, resident_ids?}` |
| `confirmBill(id, data)` | PUT | `/bills/{id}/confirm` | Body: `{remark}` |
| `exportBills(params)` | GET | `/bills/export` | `?year=&month=&resident_id=` (responseType: blob) |
| `getPayments(params)` | GET | `/payments` | — |
| `createPayment(data)` | POST | `/payments` | — |

### 4.6 `api/item.js` — 備品API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `getItems(params)` | GET | `/items` | `?category=&q=&page=&page_size=` |
| `getItem(id)` | GET | `/items/{id}` | — |
| `createItem(data)` | POST | `/items` | Body: `{name, category, unit, total_quantity, remark}` |
| `updateItem(id, data)` | PUT | `/items/{id}` | — |
| `deleteItem(id)` | DELETE | `/items/{id}` | — |
| `stockIn(id, data)` | POST | `/items/{id}/stock-in` | Body: `{quantity, remark}` |
| `stockOut(id, data)` | POST | `/items/{id}/stock-out` | Body: `{quantity, occupancy_id?, room_id?, remark}` |
| `getLowStockItems(params)` | GET | `/items/low-stock` | `?threshold=` |

### 4.7 `api/imports.js` — データインポートAPI

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `uploadImportFile(data)` | POST | `/imports/upload` | FormData: `file(.xlsx), import_type` |
| `getImportPreview(jobId)` | GET | `/imports/{jobId}/preview` | — |
| `executeImport(jobId)` | POST | `/imports/{jobId}/execute` | — |
| `getImportResult(jobId)` | GET | `/imports/{jobId}` | — |
| `getImportJobs(params)` | GET | `/imports` | `?status=&page=&page_size=` |
| `getMappings(importType)` | GET | `/imports/mappings/{type}` | — |
| `saveMappings(importType, data)` | PUT | `/imports/mappings/{type}` | — |

### 4.8 `api/system.js` — システム管理API

| 関数 | メソッド | パス | パラメータ |
|---|---|---|---|
| `login(data)` | POST | `/auth/login` | Body: `{username, password}` |
| `logout()` | POST | `/auth/logout` | — |
| `getCurrentUser()` | GET | `/auth/me` | — |
| `changePassword(data)` | PUT | `/auth/password` | Body: `{old_password, new_password}` |
| `getUsers(params)` | GET | `/users` | — |
| `createUser(data)` | POST | `/users` | — |
| `updateUser(id, data)` | PUT | `/users/{id}` | — |
| `toggleUserActive(id)` | PUT | `/users/{id}/activate` | — |
| `getRoles(params)` | GET | `/roles` | — |
| `createRole(data)` | POST | `/roles` | — |
| `updateRole(id, data)` | PUT | `/roles/{id}` | — |
| `assignPermissions(roleId, data)` | PUT | `/roles/{id}/permissions` | Body: `{permissions: [...]}` |
| `getAuditLogs(params)` | GET | `/audit-logs` | `?module=&action=&user_id=&start_date=&end_date=&page=` |
| `exportAuditLogs(params)` | GET | `/audit-logs/export` | `?start_date=&end_date=` (responseType: blob) |
| `getSettings()` | GET | `/settings` | — |
| `updateSetting(key, data)` | PUT | `/settings/{key}` | Body: `{config_value}` |

---

## 5. Store（状态管理）

### 5.1 `store/auth.js` — 認証ストア

| 項目 | 内容 |
|---|---|
| **state** | `user`, `permissions`, `roles` |
| **getters** | `isLoggedIn`, `username`, `displayName` |
| **actions** | `login(username, password)`, `logout()`, `fetchUserInfo()`, `changePassword(oldPassword, newPassword)` |
| **依存関係** | `utils/request.js` (Axios) |
| **永続化** | `localStorage` に `access_token`, `refresh_token` を保存 |

### 5.2 `store/app.js` — アプリ状態ストア

| 項目 | 内容 |
|---|---|
| **state** | `sidebarCollapsed`, `breadcrumb` |
| **actions** | `toggleSidebar()`, `setBreadcrumb(items)` |

---

## 6. Utils（工具函数）

### 6.1 `utils/request.js` — Axios HTTP ラッパー

| 項目 | 内容 |
|---|---|
| **baseURL** | `/api/v1` |
| **timeout** | 30000ms |
| **認証** | リクエストヘッダに `Authorization: Bearer {token}` を自動付与 |
| **応答処理** | 成功時は `response.data` を返却、エラー時はHTTPステータス別にメッセージ表示 |
| **401処理** | トークン破棄 → `/login` へリダイレクト |

---

## 7. Router（路由配置）

### 7.1 ルート一覧

| パス | 名称 | メタ情報 | 備考 |
|---|---|---|---|
| `/login` | Login | `{noAuth: true}` | 認証不要 |
| `/` | — | `{requiresAuth: true}` | レイアウトラッパー、`/dashboard` へリダイレクト |
| `/dashboard` | Dashboard | `{title: 'ダッシュボード', icon: 'Odometer'}` | — |
| `/dormitory` | Dormitory | `{title: '寮情報管理', icon: 'HomeFilled'}` | — |
| `/room` | Room | `{title: '部屋情報管理', icon: 'OfficeBuilding'}` | — |
| `/resident` | Resident | `{title: '入居者情報', icon: 'UserFilled'}` | — |
| `/vacancy` | Vacancy | `{title: '空室管理', icon: 'Search'}` | — |
| `/occupancy` | Occupancy | `{title: '入退寮管理', icon: 'SwitchFilled'}` | — |
| `/billing` | Billing | `{title: '寮費管理', icon: 'Money'}` | — |
| `/fee-rules` | FeeRules | `{title: '費用規則管理', icon: 'Setting'}` | — |
| `/items` | Items | `{title: '備品管理', icon: 'Goods'}` | — |
| `/rooms/:id/items` | RoomItems | `{title: '部屋備品', hidden: true}` | 隠しルート |
| `/imports` | Imports | `{title: 'データインポート', icon: 'Upload'}` | — |
| `/system/users` | SystemUsers | `{title: 'ユーザー管理', icon: 'User'}` | — |
| `/system/roles` | SystemRoles | `{title: 'ロール権限管理', icon: 'Key'}` | — |
| `/system/audit-logs` | SystemAuditLogs | `{title: '操作ログ', icon: 'Document'}` | — |
| `/system/settings` | SystemSettings | `{title: 'システム設定', icon: 'Tools'}` | — |

### 7.2 ルートガード

| 処理 | 内容 |
|---|---|
| **タイトル設定** | ルート移動時に `document.title` を更新 |
| **認証チェック** | `noAuth` メタがないルートは `localStorage` のトークンを確認 |
| **ユーザー情報取得** | 未ロードの場合、`fetchUserInfo()` を自動実行 |
| **未認証リダイレクト** | トークンがない場合、`/login` へリダイレクト |

---

## 8. 全体構成図

```
src/
├── api/                          # API インターフェース（全8モジュール）
│   ├── billing.js                #   寮費API
│   ├── dormitory.js              #   寮情報API
│   ├── imports.js                #   データインポートAPI
│   ├── item.js                   #   備品API
│   ├── occupancy.js              #   入退寮API
│   ├── resident.js               #   入居者API
│   ├── room.js                   #   部屋情報API
│   └── system.js                 #   システム管理API
├── assets/                       # 静的リソース
├── components/                   # 公共组件（未実装）
├── layout/                       # 布局组件（3ファイル）
│   ├── index.vue                 #   メインレイアウト
│   ├── Navbar.vue                #   ナビゲーションバー
│   └── Sidebar.vue               #   サイドバーメニュー
├── router/                       # 路由配置
│   └── index.js                  #   ルート定義 + ルートガード
├── store/                        # 状态管理（全2モジュール）
│   ├── app.js                    #   アプリ状態
│   └── auth.js                   #   認証状態
├── utils/                        # 工具函数
│   └── request.js                #   Axios HTTPラッパー
├── views/                        # 页面视图（全16ファイル）
│   ├── login/index.vue           #   ログイン
│   ├── dashboard/index.vue       #   ダッシュボード
│   ├── dormitory/index.vue       #   寮情報管理
│   ├── room/index.vue            #   部屋情報管理
│   ├── resident/index.vue        #   入居者情報
│   ├── vacancy/index.vue         #   空室管理
│   ├── occupancy/index.vue       #   入退寮管理
│   ├── billing/index.vue         #   寮費管理
│   ├── billing/FeeRules.vue      #   費用規則管理
│   ├── items/index.vue           #   備品管理
│   ├── items/RoomItems.vue       #   部屋備品管理
│   ├── imports/index.vue         #   データインポート
│   ├── system/users.vue          #   ユーザー管理
│   ├── system/roles.vue          #   ロール権限管理
│   ├── system/auditLogs.vue      #   操作ログ
│   └── system/settings.vue       #   システム設定
├── App.vue                       # ルートコンポーネント
├── main.js                       # エントリーポイント
└── style.css                     # グローバルCSS
```
