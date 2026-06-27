-- ============================================================
-- 寮管理システム データベース初期化スクリプト（改善版）
-- 作成日: 2026-06-11
-- 対象: MySQL 9.4
-- 改善内容:
--   1. VARCHAR -> ENUM（固定値項目）
--   2. VARCHAR参照 -> BIGINT FK（ユーザー参照）
--   3. ON DELETE / ON UPDATE 制約を明示
-- ============================================================

CREATE DATABASE IF NOT EXISTS dormitory_management
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE dormitory_management;

-- ============================================================
-- 0. 依存関係の逆順ですべてのテーブルを削除
-- ============================================================
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS system_settings;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS import_mappings;
DROP TABLE IF EXISTS import_jobs;
DROP TABLE IF EXISTS room_items;
DROP TABLE IF EXISTS inventory_transactions;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS fee_rules;
DROP TABLE IF EXISTS move_in_applications;
DROP TABLE IF EXISTS occupancy_history;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS residents;
DROP TABLE IF EXISTS rooms;
DROP TABLE IF EXISTS dormitories;

-- ============================================================
-- 1. 基础信息管理モジュール
-- ============================================================

-- 1.1 寮情報テーブル
CREATE TABLE dormitories (
  id              BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '寮唯一ID',
  name            VARCHAR(100)  NOT NULL                 COMMENT '寮名称',
  address         VARCHAR(255)  NOT NULL                 COMMENT '地址',
  layout          VARCHAR(50)   DEFAULT NULL             COMMENT '间取り（例: 1K, 2DK, 3LDK）',
  dormitory_type  ENUM('男性寮','女性寮') NOT NULL COMMENT '寮种别',
  total_rooms     INT           DEFAULT 0                COMMENT '总房间数',
  remark          TEXT          DEFAULT NULL             COMMENT '备注',
  is_deleted      TINYINT(1)    DEFAULT 0                COMMENT '逻辑删除标志',
  created_at      DATETIME      NOT NULL                 COMMENT '创建时间',
  updated_at      DATETIME      NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  INDEX idx_name (name),
  INDEX idx_dormitory_type (dormitory_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='寮情報テーブル';

-- 1.2 部屋情報テーブル
CREATE TABLE rooms (
  id            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '房间唯一ID',
  dormitory_id  BIGINT        NOT NULL                 COMMENT '所属寮ID',
  name          VARCHAR(100)  NOT NULL                 COMMENT '房间名称/编号（例: 101, 201）',
  floor         INT           DEFAULT NULL             COMMENT '楼层',
  area          DECIMAL(8,2)  NOT NULL                 COMMENT '面积（m2）',
  capacity      INT           NOT NULL                 COMMENT '定员（最多入住人数）',
  status        ENUM('available','occupied','maintenance') NOT NULL DEFAULT 'available' COMMENT '房间状态',
  room_type     VARCHAR(20)   DEFAULT NULL             COMMENT '部屋詳細（洋室/中和室/小和室）',
  has_aircon    TINYINT(1)    DEFAULT 0                COMMENT '是否有空调',
  is_deleted    TINYINT(1)    DEFAULT 0                COMMENT '逻辑删除标志',
  created_at    DATETIME      NOT NULL                 COMMENT '创建时间',
  updated_at    DATETIME      NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  INDEX idx_dormitory_id (dormitory_id),
  INDEX idx_status (status),
  INDEX idx_dormitory_room (dormitory_id, name),
  CONSTRAINT fk_rooms_dormitory FOREIGN KEY (dormitory_id) REFERENCES dormitories(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部屋情報テーブル';

-- 1.3 入居者情報テーブル
CREATE TABLE residents (
  id            BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '入居者唯一ID',
  employee_id   VARCHAR(50)   NOT NULL                 COMMENT '员工ID（工号）',
  name          VARCHAR(100)  NOT NULL                 COMMENT '姓名（日文）',
  name_en       VARCHAR(100)  DEFAULT NULL             COMMENT '姓名（英文/罗马音）',
  gender        ENUM('male','female') NOT NULL         COMMENT '性别',
  department    VARCHAR(100)  DEFAULT NULL             COMMENT '部门',
  employee_type VARCHAR(20)   DEFAULT NULL             COMMENT '员工类别（正式/派遣/出差）',
  phone         VARCHAR(20)   DEFAULT NULL             COMMENT '联系电话',
  email         VARCHAR(100)  DEFAULT NULL             COMMENT '邮箱',
  is_active     TINYINT(1)    DEFAULT 1                COMMENT '是否在职',
  created_at    DATETIME      NOT NULL                 COMMENT '创建时间',
  updated_at    DATETIME      NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_employee_id (employee_id),
  INDEX idx_gender (gender),
  INDEX idx_department (department)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入居者情報テーブル';

-- ============================================================
-- 2. 空房管理モジュール（roomsテーブルを使用、追加テーブルなし）
-- ============================================================

-- ============================================================
-- 3. 入退寮管理モジュール
-- ============================================================

-- 3.1 入退寮履歴テーブル
CREATE TABLE occupancy_history (
  id                   BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '履历唯一ID',
  resident_id          BIGINT       NOT NULL                 COMMENT '入居者ID',
  room_id              BIGINT       NOT NULL                 COMMENT '房间ID',
  check_in_date        DATE         NOT NULL                 COMMENT '入居日期',
  check_out_date       DATE         DEFAULT NULL             COMMENT '退居日期（NULL表示在住中）',
  first_dormitory_date DATE         DEFAULT NULL             COMMENT '初次使用宿舍日期',
  check_out_reason     VARCHAR(200) DEFAULT NULL             COMMENT '退居理由',
  status               ENUM('active','ended') NOT NULL DEFAULT 'active' COMMENT '状态',
  approved_by          BIGINT       DEFAULT NULL             COMMENT '审批人ID（FK->users）',
  approved_at          DATETIME     DEFAULT NULL             COMMENT '审批时间',
  is_deleted           TINYINT(1)   DEFAULT 0                COMMENT '逻辑删除标志',
  created_at           DATETIME     NOT NULL                 COMMENT '创建时间',
  updated_at           DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  INDEX idx_resident_id (resident_id),
  INDEX idx_room_id (room_id),
  INDEX idx_status (status),
  INDEX idx_check_in_date (check_in_date),
  CONSTRAINT fk_occ_resident FOREIGN KEY (resident_id) REFERENCES residents(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_occ_room FOREIGN KEY (room_id) REFERENCES rooms(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入退寮履歴テーブル';

-- 3.2 入居申請テーブル
CREATE TABLE move_in_applications (
  id                    BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '申请唯一ID',
  resident_id           BIGINT       NOT NULL                 COMMENT '申请员工ID',
  application_type      VARCHAR(20)  DEFAULT '入居'           COMMENT '申請区分（入居/退居）',
  preferred_dormitory_type ENUM('男性寮','女性寮') DEFAULT NULL COMMENT '期望寮种别',
  preferred_room_id     BIGINT       DEFAULT NULL             COMMENT '期望房间ID（可选）',
  expected_date         DATE         DEFAULT NULL              COMMENT '期望入居日期',
  expected_check_out_date DATE       DEFAULT NULL             COMMENT '希望退居日',
  reason                VARCHAR(500) DEFAULT NULL             COMMENT '申请理由',
  status                ENUM('pending','approved','rejected') NOT NULL DEFAULT 'pending' COMMENT '状态',
  reviewer_comment      VARCHAR(500) DEFAULT NULL             COMMENT '审批意见',
  reviewed_by           BIGINT       DEFAULT NULL             COMMENT '审批人ID（FK->users）',
  reviewed_at           DATETIME     DEFAULT NULL             COMMENT '审批时间',
  created_at            DATETIME     NOT NULL                 COMMENT '创建时间',
  updated_at            DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  INDEX idx_resident_id (resident_id),
  INDEX idx_status (status),
  CONSTRAINT fk_app_resident FOREIGN KEY (resident_id) REFERENCES residents(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_app_room FOREIGN KEY (preferred_room_id) REFERENCES rooms(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='入居申請テーブル';

-- ============================================================
-- 4. 寮費管理モジュール
-- ============================================================

-- 4.1 費用計算規則テーブル
CREATE TABLE fee_rules (
  id                 BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '规则唯一ID',
  rule_name          VARCHAR(100)   NOT NULL                 COMMENT '规则名称',
  room_type          VARCHAR(50)    DEFAULT NULL             COMMENT '房间类型（适用条件）',
  base_price_per_sqm DECIMAL(10,2)  NOT NULL                 COMMENT '每平米单价',
  dormitory_type     ENUM('男性寮','女性寮') DEFAULT NULL COMMENT '寮种别（适用条件，NULL表示全部）,
  effective_from     DATE           NOT NULL                 COMMENT '生效日期',
  effective_to       DATE           DEFAULT NULL             COMMENT '失效日期（NULL表示永久有效）',
  is_active          TINYINT(1)     DEFAULT 1                COMMENT '是否启用',
  created_at         DATETIME       NOT NULL                 COMMENT '创建时间',
  updated_at         DATETIME       NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='費用計算規則テーブル';

-- 4.2 費用請求書テーブル
CREATE TABLE bills (
  id                  BIGINT         NOT NULL AUTO_INCREMENT  COMMENT '账单唯一ID',
  resident_id         BIGINT         NOT NULL                 COMMENT '入居者ID',
  occupancy_id        BIGINT         NOT NULL                 COMMENT '入居履历ID',
  billing_year        INT            NOT NULL                 COMMENT '费用年份',
  billing_month       INT            NOT NULL                 COMMENT '费用月份',
  amount              DECIMAL(10,2)  NOT NULL                 COMMENT '费用金额',
  days_count          INT            NOT NULL                 COMMENT '计费天数',
  room_area           DECIMAL(8,2)   NOT NULL                 COMMENT '房间面积（快照）',
  unit_price          DECIMAL(10,2)  NOT NULL                 COMMENT '单价（快照）',
  calculation_detail  TEXT           DEFAULT NULL             COMMENT '计算明细描述',
  status              ENUM('unconfirmed','confirmed','disputed') NOT NULL DEFAULT 'unconfirmed' COMMENT '状态',
  confirmed_by        BIGINT         DEFAULT NULL             COMMENT '确认人ID（FK->users）',
  confirmed_at        DATETIME       DEFAULT NULL             COMMENT '确认时间',
  remark              TEXT           DEFAULT NULL             COMMENT '备注',
  is_deleted          TINYINT(1)     DEFAULT 0                COMMENT '逻辑删除标志',
  created_at          DATETIME       NOT NULL                 COMMENT '创建时间',
  updated_at          DATETIME       NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  INDEX idx_resident_id (resident_id),
  INDEX idx_month (billing_year, billing_month),
  INDEX idx_status (status),
  CONSTRAINT fk_bills_resident FOREIGN KEY (resident_id) REFERENCES residents(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_bills_occupancy FOREIGN KEY (occupancy_id) REFERENCES occupancy_history(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='費用請求書テーブル';

-- 4.3 支払い記録テーブル
CREATE TABLE payments (
  id              BIGINT        NOT NULL AUTO_INCREMENT  COMMENT '记录唯一ID',
  bill_id         BIGINT        NOT NULL                 COMMENT '关联账单ID',
  paid_amount     DECIMAL(10,2) NOT NULL                 COMMENT '支付金额',
  paid_at         DATE          NOT NULL                 COMMENT '支付日期',
  payment_method  VARCHAR(50)   DEFAULT NULL             COMMENT '支付方式',
  remark          VARCHAR(200)  DEFAULT NULL             COMMENT '备注',
  created_at      DATETIME      NOT NULL                 COMMENT '创建时间',
  PRIMARY KEY (id),
  INDEX idx_bill_id (bill_id),
  CONSTRAINT fk_payments_bill FOREIGN KEY (bill_id) REFERENCES bills(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='支払い記録テーブル';

-- ============================================================
-- 5. 備品管理モジュール
-- ============================================================

-- 5.1 備品主データテーブル
CREATE TABLE items (
  id                 BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '备品唯一ID',
  name               VARCHAR(100) NOT NULL                 COMMENT '备品名称',
  category           ENUM('家具','家電','寝具','その他') NOT NULL COMMENT '备品分类',
  unit               VARCHAR(20)  NOT NULL                 COMMENT '单位（个/台/套）',
  total_quantity     INT          NOT NULL                 COMMENT '总数量',
  available_quantity INT          NOT NULL                 COMMENT '可用数量',
  remark             VARCHAR(500) DEFAULT NULL             COMMENT '备注',
  is_deleted         TINYINT(1)   DEFAULT 0                COMMENT '逻辑删除标志',
  created_at         DATETIME     NOT NULL                 COMMENT '创建时间',
  updated_at         DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='備品主データテーブル';

-- 5.2 備品入出庫記録テーブル
CREATE TABLE inventory_transactions (
  id                   BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '记录唯一ID',
  item_id              BIGINT       NOT NULL                 COMMENT '备品ID',
  transaction_type     ENUM('in','out','discard') NOT NULL   COMMENT '类型',
  quantity             INT          NOT NULL                 COMMENT '数量',
  related_occupancy_id BIGINT       DEFAULT NULL             COMMENT '关联入居履历（可选）',
  related_room_id      BIGINT       DEFAULT NULL             COMMENT '关联房间（可选）',
  handler              BIGINT       DEFAULT NULL             COMMENT '处理人ID（FK->users）',
  remark               VARCHAR(500) DEFAULT NULL             COMMENT '备注（如：废弃/保管/再使用）',
  created_at           DATETIME     NOT NULL                 COMMENT '创建时间',
  PRIMARY KEY (id),
  INDEX idx_item_id (item_id),
  INDEX idx_transaction_type (transaction_type),
  CONSTRAINT fk_inv_item FOREIGN KEY (item_id) REFERENCES items(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_inv_occupancy FOREIGN KEY (related_occupancy_id) REFERENCES occupancy_history(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_inv_room FOREIGN KEY (related_room_id) REFERENCES rooms(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='備品入出庫記録テーブル';

-- 5.3 部屋備品関連テーブル
CREATE TABLE room_items (
  id         BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '关联唯一ID',
  room_id    BIGINT       NOT NULL                 COMMENT '房间ID',
  item_id    BIGINT       NOT NULL                 COMMENT '备品ID',
  quantity   INT          NOT NULL DEFAULT 1       COMMENT '数量',
  status     ENUM('active','discarded','stored') NOT NULL DEFAULT 'active' COMMENT '状态',
  created_at DATETIME     NOT NULL                 COMMENT '创建时间',
  updated_at DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY unique_room_item (room_id, item_id),
  CONSTRAINT fk_ri_room FOREIGN KEY (room_id) REFERENCES rooms(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_ri_item FOREIGN KEY (item_id) REFERENCES items(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部屋備品関連テーブル';

-- ============================================================
-- 6. データインポートモジュール
-- ============================================================

-- 6.1 インポートタスクテーブル
CREATE TABLE import_jobs (
  id            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '任务唯一ID',
  job_id        VARCHAR(36)  NOT NULL                 COMMENT 'UUID 任务标识',
  file_name     VARCHAR(255) NOT NULL                 COMMENT '原始文件名',
  import_type   ENUM('dormitory','room','occupancy','resident') NOT NULL COMMENT '导入类型',
  total_rows    INT          DEFAULT 0                COMMENT '总行数（不含表头）',
  success_rows  INT          DEFAULT 0                COMMENT '成功行数',
  error_rows    INT          DEFAULT 0                COMMENT '失败行数',
  status        ENUM('pending','processing','done','failed') NOT NULL DEFAULT 'pending' COMMENT '状态',
  error_detail  TEXT         DEFAULT NULL             COMMENT '错误明细（JSON格式）',
  created_by    BIGINT       DEFAULT NULL             COMMENT '创建人ID（FK->users）',
  created_at    DATETIME     NOT NULL                 COMMENT '创建时间',
  updated_at    DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_job_id (job_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='インポートタスクテーブル';

-- 6.2 インポートフィールドマッピングテーブル
CREATE TABLE import_mappings (
  id            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '映射唯一ID',
  import_type   VARCHAR(50)  NOT NULL                 COMMENT '导入类型',
  source_column VARCHAR(100) NOT NULL                 COMMENT 'Excel源列名',
  target_field  VARCHAR(100) NOT NULL                 COMMENT '系统目标字段',
  is_required   TINYINT(1)   DEFAULT 0                COMMENT '是否必填',
  default_value VARCHAR(200) DEFAULT NULL             COMMENT '默认值',
  created_at    DATETIME     NOT NULL                 COMMENT '创建时间',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='インポートフィールドマッピングテーブル';

-- ============================================================
-- 7. システム管理モジュール
-- ============================================================

-- 7.1 ロールテーブル
CREATE TABLE roles (
  id          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '角色唯一ID',
  name        VARCHAR(50)  NOT NULL                 COMMENT '角色名称',
  description VARCHAR(200) DEFAULT NULL             COMMENT '角色描述',
  is_system   TINYINT(1)   DEFAULT 0                COMMENT '是否系统预置角色',
  created_at  DATETIME     NOT NULL                 COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_role_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ロールテーブル';

-- 7.2 権限テーブル
CREATE TABLE permissions (
  id          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '权限唯一ID',
  code        VARCHAR(100) NOT NULL                 COMMENT '权限编码（如 dormitory:create）',
  name        VARCHAR(100) NOT NULL                 COMMENT '权限名称',
  module      VARCHAR(50)  NOT NULL                 COMMENT '所属模块',
  description VARCHAR(200) DEFAULT NULL             COMMENT '权限描述',
  created_at  DATETIME     NOT NULL                 COMMENT '创建时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_permission_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='権限テーブル';

-- 7.3 ロール-権限関連テーブル
CREATE TABLE role_permissions (
  id            BIGINT  NOT NULL AUTO_INCREMENT  COMMENT '关联ID',
  role_id       BIGINT  NOT NULL                 COMMENT '角色ID',
  permission_id BIGINT  NOT NULL                 COMMENT '权限ID',
  PRIMARY KEY (id),
  UNIQUE KEY unique_role_permission (role_id, permission_id),
  CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES roles(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_rp_permission FOREIGN KEY (permission_id) REFERENCES permissions(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ロール-権限関連テーブル';

-- 7.4 ユーザーテーブル
CREATE TABLE users (
  id            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户唯一ID',
  username      VARCHAR(50)  NOT NULL                 COMMENT '登录用户名',
  password_hash VARCHAR(255) NOT NULL                 COMMENT '密码哈希（bcrypt）',
  display_name  VARCHAR(100) NOT NULL                 COMMENT '显示名称',
  email         VARCHAR(100) DEFAULT NULL             COMMENT '邮箱',
  role_id       BIGINT       DEFAULT NULL             COMMENT '角色ID',
  is_active     TINYINT(1)   DEFAULT 1                COMMENT '是否启用',
  last_login_at DATETIME     DEFAULT NULL             COMMENT '最后登录时间',
  created_at    DATETIME     NOT NULL                 COMMENT '创建时间',
  updated_at    DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username),
  INDEX idx_role_id (role_id),
  CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ユーザーテーブル';

-- 7.5 操作ログテーブル
CREATE TABLE audit_logs (
  id          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '日志唯一ID',
  user_id     BIGINT       NOT NULL                 COMMENT '操作用户ID',
  action      VARCHAR(50)  NOT NULL                 COMMENT '操作类型（create/update/delete/assign/import）',
  module      VARCHAR(50)  NOT NULL                 COMMENT '操作模块',
  target_type VARCHAR(50)  DEFAULT NULL             COMMENT '操作对象类型',
  target_id   BIGINT       DEFAULT NULL             COMMENT '操作对象ID',
  detail      TEXT         DEFAULT NULL             COMMENT '操作详情（JSON格式，记录变更前后）',
  ip_address  VARCHAR(45)  DEFAULT NULL             COMMENT '请求IP',
  user_agent  VARCHAR(500) DEFAULT NULL             COMMENT '客户端信息',
  created_at  DATETIME     NOT NULL                 COMMENT '操作时间',
  PRIMARY KEY (id),
  INDEX idx_user_id (user_id),
  INDEX idx_action (action),
  INDEX idx_module (module),
  INDEX idx_created_at (created_at),
  CONSTRAINT fk_audit_user FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作ログテーブル';

-- 7.6 システム設定テーブル
CREATE TABLE system_settings (
  id            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '配置唯一ID',
  config_key    VARCHAR(100) NOT NULL                 COMMENT '配置键',
  config_value  TEXT         DEFAULT NULL             COMMENT '配置值（JSON格式）',
  description   VARCHAR(200) DEFAULT NULL             COMMENT '配置说明',
  updated_by    BIGINT       DEFAULT NULL             COMMENT '更新人ID',
  updated_at    DATETIME     NOT NULL                 COMMENT '更新时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_config_key (config_key),
  CONSTRAINT fk_settings_updater FOREIGN KEY (updated_by) REFERENCES users(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='システム設定テーブル';
