# 后端功能文档 (func_server.md)

> **最终更新:** 2026-06-12
> **プロジェクト:** 寮管理システム (dom-server)
> **技術スタック:** Spring Boot 3.2.5 + MyBatis + MySQL + Redis + JWT + POI

---

## 目次

1. [プロジェクト概要](#1-プロジェクト概要)
2. [Config（系统配置）](#2-config系统配置)
3. [Controller（控制层）](#3-controller控制层)
4. [Service / ServiceImpl（业务层）](#4-service--serviceimpl业务层)
5. [Mapper（持久层）](#5-mapper持久层)
6. [Entity（实体层）](#6-entity实体层)
7. [DTO（入参实体）](#7-dto入参实体)
8. [VO（响应实体）](#8-vo响应实体)
9. [Constant / Enum（常量与枚举）](#9-constant--enum常量与枚举)
10. [Util（工具类）](#10-util工具类)
11. [Exception（异常处理）](#11-exception异常处理)
12. [Security（安全）](#12-security安全)
13. [全体構成図](#13-全体構成図)

---

## 1. プロジェクト概要

| 項目 | 内容 |
|------|------|
| **GroupId** | com.dormitory |
| **ArtifactId** | dom-server |
| **Java** | 21 |
| **Spring Boot** | 3.2.5 |
| **MyBatis** | 3.0.3 |
| **MySQL** | 8.3.0 (mysql-connector-j) |
| **Redis** | Spring Data Redis |
| **JWT** | jjwt 0.12.5 |
| **Lombok** | 1.18.32 |
| **POI** | 5.2.5 (Excel导出) |
| **FastJSON** | 2.0.51 |
| **认证方式** | JWT Bearer Token（JwtAuthenticationFilter） |
| **密码编码** | BCryptPasswordEncoder |

### 数据库

| 項目 | 内容 |
|------|------|
| **DB名** | `dormitory_management` |
| **テーブル数** | 19 |
| **ドライバ** | `com.mysql.cj.jdbc.Driver` |

---

## 2. Config（系统配置）

| ファイル | 説明 |
|---------|------|
| `CorsConfig.java` | 跨域配置，允许所有 Origin / Header / Method |
| `MyBatisConfig.java` | MyBatis配置，Mapper扫描路径 `com.dormitory.mapper` |
| `RedisConfig.java` | Redis配置，Key/String序列化，Value JSON序列化 |
| `SecurityConfig.java` | JWT过滤器注册，拦截 `/api/v1/*` 路径 |

---

## 3. Controller（控制层）

> 接口统一前缀: `/api/v1`
> 统一返回体: `Result<T>`（`code`, `message`, `data`）

### 3.1 `DormitoryController` — 寮情報管理

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| page | `/dormitories` | GET | `q`, `page`, `page_size` | 分页查询（关键词搜索） |
| getById | `/dormitories/{id}` | GET | `id` | 查询详情 |
| create | `/dormitories` | POST | `DormitoryCreateDTO` | 新增寮 |
| update | `/dormitories/{id}` | PUT | `id`, `DormitoryUpdateDTO` | 修改寮 |
| delete | `/dormitories/{id}` | DELETE | `id` | 逻辑删除 |

### 3.2 `RoomController` — 部屋情報管理

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| page | `/rooms` | GET | `dormitory_id`, `status`, `page`, `page_size` | 分页查询 |
| getById | `/rooms/{id}` | GET | `id` | 查询详情 |
| create | `/rooms` | POST | `RoomCreateDTO` | 新增房间 |
| update | `/rooms/{id}` | PUT | `id`, `RoomUpdateDTO` | 修改房间 |
| delete | `/rooms/{id}` | DELETE | `id` | 逻辑删除（仅available可删） |
| vacant | `/rooms/vacant` | GET | `dormitory_id`, `gender`, `has_aircon`, `page`, `page_size` | 空室查询 |
| recommend | `/rooms/recommend` | POST | `resident_id`, `preferred_dormitory_type`, `preferred_floor` | 智能推荐空室 |
| getRoomItems | `/rooms/{roomId}/items` | GET | `roomId` | 部屋備品一覧 |
| assignRoomItem | `/rooms/{roomId}/items` | POST | `roomId`, `RoomItemAssignDTO` | 部屋備品割当 |
| updateRoomItem | `/rooms/{roomId}/items/{itemId}` | PUT | `roomId`, `itemId`, `RoomItemUpdateDTO` | 備品状態更新 |
| removeRoomItem | `/rooms/{roomId}/items/{itemId}` | DELETE | `roomId`, `itemId` | 備品削除 |

### 3.3 `ResidentController` — 入居者情報

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| page | `/residents` | GET | `q`, `gender`, `department`, `page`, `page_size` | 分页查询 |
| getById | `/residents/{id}` | GET | `id` | 查询详情 |
| sync | `/residents/sync` | POST | `ResidentSyncDTO` | 同期（employee_id唯一，重复更新） |

### 3.4 `OccupancyController` — 入退寮管理

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| applications | `/move-in/applications` | GET | `status`, `page`, `page_size` | 申請一覧 |
| getApplication | `/move-in/applications/{id}` | GET | `id` | 申請詳細 |
| createApplication | `/move-in/applications` | POST | `ApplicationCreateDTO` | 新規申請 |
| approve | `/move-in/applications/{id}/approve` | PUT | `id`, `ReviewApplicationDTO` | 承認 |
| reject | `/move-in/applications/{id}/reject` | PUT | `id`, `ReviewApplicationDTO` | 却下 |
| assignRoom | `/occupancy/assign` | POST | `AssignRoomDTO` | 部屋割当（入居実行） |
| history | `/occupancy/history` | GET | `resident_id`, `room_id`, `status`, `page`, `page_size` | 入退履歴一覧 |
| getOccupancy | `/occupancy/history/{id}` | GET | `id` | 履歴詳細 |
| checkout | `/occupancy/{id}/checkout` | PUT | `id`, `CheckoutDTO` | 退居処理 |

### 3.5 `BillingController` — 寮費管理

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| feeRules | `/fee-rules` | GET | `page`, `page_size` | 費用規則一覧 |
| createFeeRule | `/fee-rules` | POST | `FeeRuleCreateDTO` | 新規規則 |
| updateFeeRule | `/fee-rules/{id}` | PUT | `id`, `FeeRuleUpdateDTO` | 更新規則 |
| bills | `/bills` | GET | `resident_id`, `year`, `month`, `status`, `page`, `page_size` | 請求書一覧 |
| getBill | `/bills/{id}` | GET | `id` | 請求書詳細 |
| calculate | `/bills/calculate` | POST | `BillCalculateDTO` | 費用計算実行 |
| confirm | `/bills/{id}/confirm` | PUT | `id`, `BillConfirmDTO` | 請求書確認 |
| export | `/bills/export` | GET | `year`, `month`, `resident_id` | Excel导出（blob） |
| payments | `/payments` | GET | — | 支払い記録一覧 |
| createPayment | `/payments` | POST | — | 支払い記録追加 |

### 3.6 `ItemController` — 備品管理

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| page | `/items` | GET | `category`, `q`, `page`, `page_size` | 備品一覧 |
| getById | `/items/{id}` | GET | `id` | 備品詳細 |
| create | `/items` | POST | `ItemCreateDTO` | 新規備品 |
| update | `/items/{id}` | PUT | `id`, `ItemUpdateDTO` | 更新備品 |
| delete | `/items/{id}` | DELETE | `id` | 削除 |
| stockIn | `/items/{id}/stock-in` | POST | `id`, `StockInDTO` | 入庫 |
| stockOut | `/items/{id}/stock-out` | POST | `id`, `StockOutDTO` | 出庫 |
| lowStock | `/items/low-stock` | GET | `threshold` | 在庫警告（默认20%） |

### 3.7 `ImportController` — データインポート

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| upload | `/imports/upload` | POST | `file`, `import_type` (multipart) | アップロード |
| preview | `/imports/{jobId}/preview` | GET | `jobId` | プレビュー |
| execute | `/imports/{jobId}/execute` | POST | `jobId` | 実行 |
| getResult | `/imports/{jobId}` | GET | `jobId` | 結果取得 |
| page | `/imports` | GET | `status`, `page`, `page_size` | 一覧 |
| getMappings | `/imports/mappings/{type}` | GET | `type` | マッピング取得 |
| saveMappings | `/imports/mappings/{type}` | PUT | `type`, `mappings` | マッピング保存 |

### 3.8 `SystemController` — システム管理

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| login | `/auth/login` | POST | `LoginDTO` | ログイン（JWT発行） |
| logout | `/auth/logout` | POST | — | ログアウト |
| me | `/auth/me` | GET | — | 現在ユーザー（permissions/roles含む） |
| changePassword | `/auth/password` | PUT | `ChangePasswordDTO` | パスワード変更 |
| users | `/users` | GET | `q`, `page`, `page_size` | ユーザー一覧 |
| createUser | `/users` | POST | `UserCreateDTO` | 新規ユーザー |
| updateUser | `/users/{id}` | PUT | `id`, `UserUpdateDTO` | 更新ユーザー |
| toggleUserActive | `/users/{id}/activate` | PUT | `id` | 有効/無効切替 |
| roles | `/roles` | GET | `page`, `page_size` | ロール一覧 |
| createRole | `/roles` | POST | `RoleCreateDTO` | 新規ロール |
| updateRole | `/roles/{id}` | PUT | `id`, `RoleUpdateDTO` | 更新ロール |
| assignPermissions | `/roles/{id}/permissions` | PUT | `id`, `AssignPermissionsDTO` | 権限割当 |
| auditLogs | `/audit-logs` | GET | `module`, `action`, `user_id`, `start_date`, `end_date`, `page`, `page_size` | 操作ログ一覧 |
| exportAuditLogs | `/audit-logs/export` | GET | `start_date`, `end_date` | Excel导出 |
| getSettings | `/settings` | GET | — | 設定一覧 |
| updateSetting | `/settings/{key}` | PUT | `key`, `SettingUpdateDTO` | 設定更新 |

### 3.9 `DashboardController` — ダッシュボード

| メソッド | パス | HTTP | パラメータ | 説明 |
|---------|------|------|-----------|------|
| stats | `/dashboard/stats` | GET | — | 統計情報（寮数/部屋数/入居者数/在住者数） |
| roomChart | `/dashboard/room-chart` | GET | — | ECharts Pie: 部屋ステータス分布 |
| trendChart | `/dashboard/trend-chart` | GET | — | ECharts Bar: 月別入退居推移 |

---

## 4. Service / ServiceImpl（业务层）

| Service | ServiceImpl | 说明 |
|---------|------------|------|
| `DormitoryService` | `DormitoryServiceImpl` | 寮CRUD，分页搜索 |
| `RoomService` | `RoomServiceImpl` | 部屋CRUD，空室查询，智能推荐，部屋備品管理（在庫联动） |
| `ResidentService` | `ResidentServiceImpl` | 入居者查询，同期（employee_id唯一） |
| `OccupancyService` | `OccupancyServiceImpl` | 入居申請（作成/承認/却下），部屋割当，退居処理（部屋状態联动） |
| `BillingService` | `BillingServiceImpl` | 費用規則管理，請求書計算（面積×単価），確認，Excel导出 |
| `ItemService` | `ItemServiceImpl` | 備品CRUD，入出庫（在庫联动），在庫警告 |
| `DashboardService` | `DashboardServiceImpl` | ダッシュボード統計・EChartsチャートデータ |
| `ImportService` | `ImportServiceImpl` | Excelアップロード，プレビュー，実行，マッピング管理 |
| `SystemService` | `SystemServiceImpl` | 認証（JWT+BCrypt），ユーザー/ロール/権限管理，操作ログ，システム設定 |

**事务管理：** 所有写操作（新增/修改/删除/状态变更/库存联动）使用 `@Transactional`

---

## 5. Mapper（持久层）

| Mapper | ファイル | 対象テーブル | 主な機能 |
|--------|---------|-------------|---------|
| `DormitoryMapper` | `DormitoryMapper.xml` | `dormitories` | CRUD, 分页, 关键词搜索 |
| `RoomMapper` | `RoomMapper.xml` | `rooms` | CRUD, 分页, 空室查询, 状态统计 |
| `ResidentMapper` | `ResidentMapper.xml` | `residents` | CRUD, 分页, employee_id 查询 |
| `OccupancyMapper` | `OccupancyMapper.xml` | `occupancy_history`, `move_in_applications` | 申請CRUD, 入退履歴, 日付範囲查询 |
| `BillingMapper` | `BillingMapper.xml` | `fee_rules`, `bills`, `payments` | 規則CRUD, 請求書CRUD, 月次検索, 支払い記録 |
| `ItemMapper` | `ItemMapper.xml` | `items`, `inventory_transactions`, `room_items` | 備品CRUD, 入出庫記録, 在庫警告(%計算), 部屋備品管理 |
| `ImportMapper` | `ImportMapper.xml` | `import_jobs`, `import_mappings` | タスクCRUD, マッピング管理 |
| `SystemMapper` | `SystemMapper.xml` | `users`, `roles`, `permissions`, `role_permissions`, `audit_logs`, `system_settings` | ユーザーCRUD, ロール管理, 権限管理, 操作ログ, 設定 |

---

## 6. Entity（实体层）

| Entity | 対応テーブル |
|--------|-------------|
| `Dormitory` | `dormitories` |
| `Room` | `rooms` |
| `Resident` | `residents` |
| `OccupancyHistory` | `occupancy_history` |
| `MoveInApplication` | `move_in_applications` |
| `FeeRule` | `fee_rules` |
| `Bill` | `bills` |
| `Payment` | `payments` |
| `Item` | `items` |
| `InventoryTransaction` | `inventory_transactions` |
| `RoomItem` | `room_items` |
| `ImportJob` | `import_jobs` |
| `ImportMapping` | `import_mappings` |
| `User` | `users` |
| `Role` | `roles` |
| `Permission` | `permissions` |
| `RolePermission` | `role_permissions` |
| `AuditLog` | `audit_logs` |
| `SystemSetting` | `system_settings` |

**Common:**

| クラス | 説明 |
|--------|------|
| `Result<T>` | 统一响应 `{ code, message, data }` |
| `PageResult<T>` | 分页响应 `{ list, meta: { total, page, page_size } }` |

---

## 7. DTO（入参实体）

| DTO | 用途 |
|-----|------|
| `DormitoryCreateDTO` | 寮作成 |
| `DormitoryUpdateDTO` | 寮更新 |
| `RoomCreateDTO` | 部屋作成 |
| `RoomUpdateDTO` | 部屋更新 |
| `ResidentSyncDTO` | 入居者同期 |
| `ApplicationCreateDTO` | 入居申請作成 |
| `ReviewApplicationDTO` | 申請審査コメント |
| `AssignRoomDTO` | 部屋割当（`check_in_date`, `first_dormitory_date`） |
| `CheckoutDTO` | 退居処理 |
| `FeeRuleCreateDTO` | 費用規則作成 |
| `FeeRuleUpdateDTO` | 費用規則更新 |
| `BillCalculateDTO` | 請求計算（`year`, `month`, `resident_ids`） |
| `BillConfirmDTO` | 請求確認 |
| `ItemCreateDTO` | 備品作成 |
| `ItemUpdateDTO` | 備品更新 |
| `StockInDTO` | 入庫 |
| `StockOutDTO` | 出庫 |
| `RoomItemAssignDTO` | 部屋備品割当 |
| `RoomItemUpdateDTO` | 部屋備品状態更新 |
| `RecommendRoomDTO` | 智能推荐空室 |
| `PaymentCreateDTO` | 支払い記録作成 |
| `UserCreateDTO` | ユーザー作成 |
| `UserUpdateDTO` | ユーザー更新 |
| `LoginDTO` | ログイン |
| `ChangePasswordDTO` | パスワード変更 |
| `RoleCreateDTO` | ロール作成 |
| `RoleUpdateDTO` | ロール更新 |
| `AssignPermissionsDTO` | 権限割当（権限コード文字列配列） |
| `SettingUpdateDTO` | 設定更新 |

---

## 8. VO（响应实体）

| VO | 用途 |
|----|------|
| `DormitoryVO` | 寮情報 |
| `RoomVO` | 部屋情報（`dormitoryName` 含む） |
| `VacantRoomVO` | 空室情報（`dormitoryName`, `dormitoryType`, `currentOccupied`, `availableBeds`, `estimatedMonthlyCost`） |
| `ResidentVO` | 入居者情報 |
| `ApplicationVO` | 入居申請（入居者名・部屋名 含む） |
| `OccupancyVO` | 入退履歴（入居者・部屋・寮名 含む） |
| `FeeRuleVO` | 費用規則 |
| `BillVO` | 請求書（入居者名・寮名・部屋名 含む） |
| `ItemVO` | 備品（`isDeleted` 含む） |
| `RoomItemVO` | 部屋備品 |
| `ImportJobVO` | インポートタスク |
| `UserVO` | ユーザー（`roleName` 含む） |
| `RoleVO` | ロール（`permissionIds` 含む） |
| `AuditLogVO` | 操作ログ（ユーザー名含む） |
| `LoginVO` | ログイン結果（`accessToken`, `refreshToken`, `user`） |
| `CurrentUserVO` | 現在ユーザー（`user`, `permissions[]`, `roles[]`） |
| `DashboardVO` | ダッシュボード統計 |
| `RoomChartVO` | ECharts Pie用（`series[{name, value}]`） |
| `TrendChartVO` | ECharts Bar用（`categories[]`, `series[{name, data[]}]`） |

---

## 9. Constant / Enum（常量与枚举）

### `SystemConstants`

| 定数 | 値 |
|------|-----|
| `NOT_DELETED` / `DELETED` | 0 / 1 逻辑删除 |
| `USER_ACTIVE` / `USER_INACTIVE` | 1 / 0 用户状态 |
| `REDIS_KEY_PREFIX` | `dormitory:` |
| `REDIS_EXPIRE_SECONDS` | 3600 |
| `DEFAULT_PAGE_SIZE` / `MAX_PAGE_SIZE` | 10 / 9999 |

| ネストInterface | 定数 |
|----------------|------|
| `ImportType` | `dormitory`, `room`, `occupancy`, `resident` |
| `RoomStatus` | `available`, `occupied`, `maintenance` |
| `OccupancyStatus` | `active`, `ended` |
| `ApplicationStatus` | `pending`, `approved`, `rejected` |
| `BillStatus` | `unconfirmed`, `confirmed`, `disputed` |
| `TransactionType` | `in`, `out`, `discard` |

---

## 10. Util（工具类）

| クラス | 説明 |
|--------|------|
| `JwtUtil` | JWT生成/解析（`generateAccessToken`, `generateRefreshToken`, `validateToken`, `getUserIdFromToken`, `getUsernameFromToken`） |
| `RedisUtil` | Redis簡易操作（`set`, `get`, `delete`, `hasKey`, `expire`）— Key自動prefix付与 |

---

## 11. Exception（异常处理）

| クラス | 説明 |
|--------|------|
| `BusinessException` | 业务异常（`code` + `message`） |
| `GlobalExceptionHandler` | 全局异常处理器（`@RestControllerAdvice`） |
| | → `BusinessException`: 返回 `500` + 错误消息 |
| | → `MethodArgumentNotValidException`: 返回 `400` + 校验消息 |
| | → `DataAccessException`: 返回 `500` + 数据库消息 |
| | → `Exception`: 返回 `500` + 内部错误消息 |

---

## 12. Security（安全）

| クラス | 説明 |
|--------|------|
| `JwtAuthenticationFilter` | JWT Bearer Token 認証フィルター（`OncePerRequestFilter`） |
| | **ホワイトリスト:** `/api/v1/auth/login`, `/api/v1/auth/refresh` |
| | 認証失敗時: 401 JSON応答 |
| | ユーザー情報を `request.setAttribute("userId", ...)` で設定 |
| `SecurityConfig` | `FilterRegistrationBean` でフィルター登録、`/api/v1/*` に適用 |
| `CorsConfig` | 全許可CORSフィルター |

---

## 13. 全体構成図

```
dom-server/
├── pom.xml
├── src/main/java/com/dormitory/
│   ├── DormitoryApplication.java          # 启动类
│   ├── config/                             # 系统配置（4ファイル）
│   │   ├── CorsConfig.java                #   跨域
│   │   ├── MyBatisConfig.java             #   MyBatis
│   │   ├── RedisConfig.java               #   Redis
│   │   └── SecurityConfig.java            #   JWTフィルター
│   ├── controller/                         # 控制层（9ファイル）
│   │   ├── BillingController.java         #   寮費管理
│   │   ├── DashboardController.java       #   ダッシュボード
│   │   ├── DormitoryController.java       #   寮情報管理
│   │   ├── ImportController.java          #   データインポート
│   │   ├── ItemController.java            #   備品管理
│   │   ├── OccupancyController.java       #   入退寮管理
│   │   ├── ResidentController.java        #   入居者情報
│   │   ├── RoomController.java            #   部屋情報管理
│   │   └── SystemController.java          #   システム管理
│   ├── service/                            # 业务接口（8ファイル）
│   │   ├── BillingService.java
│   │   ├── DormitoryService.java
│   │   ├── ImportService.java
│   │   ├── ItemService.java
│   │   ├── OccupancyService.java
│   │   ├── ResidentService.java
│   │   ├── RoomService.java
│   │   └── SystemService.java
│   │   └── impl/                           # 业务实现（8ファイル）
│   │       ├── BillingServiceImpl.java
│   │       ├── DormitoryServiceImpl.java
│   │       ├── ImportServiceImpl.java
│   │       ├── ItemServiceImpl.java
│   │       ├── OccupancyServiceImpl.java
│   │       ├── ResidentServiceImpl.java
│   │       ├── RoomServiceImpl.java
│   │       └── SystemServiceImpl.java
│   ├── mapper/                             # Mapper接口（8ファイル）
│   │   ├── BillingMapper.java
│   │   ├── DormitoryMapper.java
│   │   ├── ImportMapper.java
│   │   ├── ItemMapper.java
│   │   ├── OccupancyMapper.java
│   │   ├── ResidentMapper.java
│   │   ├── RoomMapper.java
│   │   └── SystemMapper.java
│   ├── entity/                             # 实体层
│   │   ├── *.java                          #   19 Entity
│   │   ├── common/                         #   公共
│   │   │   ├── Result.java
│   │   │   └── PageResult.java
│   │   ├── dto/                            #   28 DTO
│   │   └── vo/                             #   19 VO
│   ├── constant/
│   │   └── SystemConstants.java
│   ├── util/
│   │   ├── JwtUtil.java
│   │   └── RedisUtil.java
│   ├── exception/
│   │   ├── BusinessException.java
│   │   └── GlobalExceptionHandler.java
│   └── security/
│       └── JwtAuthenticationFilter.java
└── src/main/resources/
    ├── application.yml                     # 应用配置
    └── mapper/                             # MyBatis XML（8ファイル）
        ├── BillingMapper.xml
        ├── DormitoryMapper.xml
        ├── ImportMapper.xml
        ├── ItemMapper.xml
        ├── OccupancyMapper.xml
        ├── ResidentMapper.xml
        ├── RoomMapper.xml
        └── SystemMapper.xml
```
