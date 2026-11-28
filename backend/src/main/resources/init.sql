-- ============================================================
-- 合作社农产品仓储管理系统 - 数据库初始化脚本
-- 版本: v2.0（19张表，毕业设计完整版）
-- 库名: coop_storage
-- 字符集: utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS coop_storage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE coop_storage;

-- ============================================================
-- 1. 合作社成员表（用户/账号）
-- ============================================================
CREATE TABLE IF NOT EXISTS member (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  phone       VARCHAR(20)           COMMENT '联系电话',
  join_date   DATE                  COMMENT '入社日期',
  username    VARCHAR(50)  UNIQUE   COMMENT '登录账号',
  password    VARCHAR(100)          COMMENT '密码(BCrypt)',
  role        VARCHAR(20)  NOT NULL DEFAULT 'OPERATOR' COMMENT '角色：ADMIN/MANAGER/OPERATOR/AUDITOR',
  status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '合作社成员';

-- ============================================================
-- 2. 产品分类表（字典表）
-- ============================================================
CREATE TABLE IF NOT EXISTS product_category (
  id        INT PRIMARY KEY AUTO_INCREMENT,
  name      VARCHAR(50) NOT NULL COMMENT '分类名称',
  sort_order INT DEFAULT 0 COMMENT '排序',
  status    TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用 0禁用',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '产品分类字典';

-- ============================================================
-- 3. 农产品表
-- ============================================================
CREATE TABLE IF NOT EXISTS product (
  id              INT PRIMARY KEY AUTO_INCREMENT,
  name            VARCHAR(100) NOT NULL COMMENT '农产品名称',
  category_id     INT          NOT NULL COMMENT '分类ID',
  category        VARCHAR(30)  NOT NULL COMMENT '品类（冗余）',
  origin          VARCHAR(100)          COMMENT '产地',
  unit            VARCHAR(10)  NOT NULL DEFAULT '公斤' COMMENT '单位',
  certification   VARCHAR(20)           COMMENT '认证：有机/绿色/无公害/普通',
  shelf_life_days INT                   COMMENT '保质期天数',
  min_stock       DECIMAL(12,2) DEFAULT 50 COMMENT '安全库存(kg)',
  price           DECIMAL(12,2)          COMMENT '参考单价(元)',
  spec            VARCHAR(50)           COMMENT '规格（如 500g/袋）',
  description     VARCHAR(500)          COMMENT '产品描述',
  status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
  create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES product_category(id)
) COMMENT '农产品';

-- ============================================================
-- 4. 供应商表
-- ============================================================
CREATE TABLE IF NOT EXISTS supplier (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  name         VARCHAR(100) NOT NULL COMMENT '供应商名称',
  contact      VARCHAR(50)           COMMENT '联系人',
  phone        VARCHAR(20)           COMMENT '联系电话',
  address      VARCHAR(200)          COMMENT '地址',
  credit_level VARCHAR(10) DEFAULT 'B' COMMENT '信用等级：A/B/C',
  cooperation_status VARCHAR(20) DEFAULT '合作中' COMMENT '合作状态：合作中/暂停/终止',
  remark       VARCHAR(500)          COMMENT '备注',
  create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '供应商';

-- ============================================================
-- 5. 客户表
-- ============================================================
CREATE TABLE IF NOT EXISTS customer (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  name         VARCHAR(100) NOT NULL COMMENT '客户名称',
  type         VARCHAR(30)           COMMENT '类型：批发商/商超/食堂/电商',
  contact      VARCHAR(50)           COMMENT '联系人',
  phone        VARCHAR(20)           COMMENT '联系电话',
  address      VARCHAR(200)          COMMENT '地址',
  credit_level VARCHAR(10) DEFAULT 'A' COMMENT '信用等级：A/B/C',
  balance      DECIMAL(14,2) DEFAULT 0 COMMENT '账户余额(元)',
  status       TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1合作中 0停用',
  remark       VARCHAR(500)          COMMENT '备注',
  create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '客户';

-- ============================================================
-- 6. 库位表（仓库分区/货架管理）
-- ============================================================
CREATE TABLE IF NOT EXISTS warehouse_location (
  id        INT PRIMARY KEY AUTO_INCREMENT,
  code      VARCHAR(30) UNIQUE NOT NULL COMMENT '库位编码（如 A-01-01）',
  zone      VARCHAR(20) NOT NULL COMMENT '库区（A/B/C...）',
  shelf     VARCHAR(20)           COMMENT '货架号',
  level     VARCHAR(10)           COMMENT '层号',
  type      VARCHAR(20) DEFAULT '普通' COMMENT '类型：普通/冷藏/恒温',
  capacity  DECIMAL(12,2)         COMMENT '容量(kg)',
  status    VARCHAR(20) DEFAULT '空闲' COMMENT '状态：空闲/使用中/维护中',
  remark    VARCHAR(200)          COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '库位管理';

-- ============================================================
-- 7. 采购单表
-- ============================================================
CREATE TABLE IF NOT EXISTS purchase_order (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  order_no     VARCHAR(30) UNIQUE NOT NULL COMMENT '采购单号（CG+时间戳）',
  supplier_id  INT NOT NULL COMMENT '供应商ID',
  member_id    INT          COMMENT '经办人ID',
  product_id   INT NOT NULL COMMENT '产品ID',
  quantity     DECIMAL(12,2) NOT NULL COMMENT '采购数量(kg)',
  unit_price   DECIMAL(12,2) COMMENT '采购单价(元)',
  total_amount DECIMAL(14,2) COMMENT '总金额(元)',
  status       VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/DONE/CANCELLED',
  expect_date  DATE          COMMENT '预计到货日期',
  actual_date  DATE          COMMENT '实际到货日期',
  remark       VARCHAR(500) COMMENT '备注',
  create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(id),
  CONSTRAINT fk_po_member FOREIGN KEY (member_id) REFERENCES member(id),
  CONSTRAINT fk_po_product FOREIGN KEY (product_id) REFERENCES product(id),
  KEY idx_po_status (status),
  KEY idx_po_date (create_time)
) COMMENT '采购单';

-- ============================================================
-- 8. 出入库单据表
-- ============================================================
CREATE TABLE IF NOT EXISTS warehouse_order (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  order_no    VARCHAR(30)  NOT NULL COMMENT '单据号',
  type        VARCHAR(10)  NOT NULL COMMENT '类型：IN 入库 / OUT 出库',
  member_id   INT                     COMMENT '入库时的交售成员',
  customer_id INT                     COMMENT '出库时的客户',
  product_id  INT          NOT NULL    COMMENT '农产品ID',
  batch_no    VARCHAR(30)              COMMENT '批次号',
  quantity    DECIMAL(12,2) NOT NULL   COMMENT '数量(kg)',
  unit_price  DECIMAL(12,2)            COMMENT '单价（元）',
  total_amount DECIMAL(14,2)           COMMENT '总金额（元）',
  status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/DONE/CANCELLED',
  location_id INT                     COMMENT '库位ID',
  location    VARCHAR(50)              COMMENT '入库库位（冗余）',
  produce_date DATE                    COMMENT '生产日期',
  expire_date  DATE                    COMMENT '保质期至',
  remark      VARCHAR(500)             COMMENT '备注',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_order_member   FOREIGN KEY (member_id)   REFERENCES member(id),
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
  CONSTRAINT fk_order_product  FOREIGN KEY (product_id)  REFERENCES product(id),
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_type (type),
  KEY idx_order_status (status),
  KEY idx_order_date (create_time)
) COMMENT '出入库单据';

-- ============================================================
-- 9. 库存表（按批次管理）
-- ============================================================
CREATE TABLE IF NOT EXISTS inventory (
  id             INT PRIMARY KEY AUTO_INCREMENT,
  product_id     INT          NOT NULL    COMMENT '农产品ID',
  batch_no       VARCHAR(30)              COMMENT '批次号',
  quantity       DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '当前库存数量(kg)',
  location_id    INT                      COMMENT '库位ID',
  location       VARCHAR(50)              COMMENT '库位（冗余）',
  produce_date   DATE                     COMMENT '生产日期',
  expire_date    DATE                     COMMENT '过期日期',
  status         VARCHAR(20)  NOT NULL DEFAULT '正常' COMMENT '状态：正常/预警/已出库',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES product(id),
  KEY idx_inventory_product (product_id),
  KEY idx_inventory_batch (batch_no)
) COMMENT '库存';

-- ============================================================
-- 10. 库存盘点单
-- ============================================================
CREATE TABLE IF NOT EXISTS stock_check (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  check_no    VARCHAR(30) UNIQUE NOT NULL COMMENT '盘点单号（PD+时间戳）',
  member_id   INT COMMENT '盘点人ID',
  status      VARCHAR(20) DEFAULT 'DRAFT' COMMENT '状态：DRAFT/SUBMITTED/CONFIRMED',
  total_diff  DECIMAL(12,2) DEFAULT 0 COMMENT '总差异(kg)',
  remark      VARCHAR(500) COMMENT '备注',
  check_date  DATE NOT NULL COMMENT '盘点日期',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_sc_member FOREIGN KEY (member_id) REFERENCES member(id),
  KEY idx_sc_status (status)
) COMMENT '库存盘点单';

-- ============================================================
-- 11. 盘点明细表（中间表）
-- ============================================================
CREATE TABLE IF NOT EXISTS stock_check_item (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  check_id     INT NOT NULL COMMENT '盘点单ID',
  inventory_id INT NOT NULL COMMENT '库存记录ID',
  product_id   INT NOT NULL COMMENT '产品ID',
  batch_no     VARCHAR(30) COMMENT '批次号',
  book_qty     DECIMAL(12,2) NOT NULL COMMENT '账面数量(kg)',
  actual_qty   DECIMAL(12,2) NOT NULL COMMENT '实盘数量(kg)',
  diff_qty     DECIMAL(12,2) GENERATED ALWAYS AS (actual_qty - book_qty) STORED COMMENT '差异数量',
  remark       VARCHAR(200) COMMENT '备注',
  CONSTRAINT fk_sci_check FOREIGN KEY (check_id) REFERENCES stock_check(id),
  CONSTRAINT fk_sci_inventory FOREIGN KEY (inventory_id) REFERENCES inventory(id),
  CONSTRAINT fk_sci_product FOREIGN KEY (product_id) REFERENCES product(id)
) COMMENT '盘点明细';

-- ============================================================
-- 12. 调拨单
-- ============================================================
CREATE TABLE IF NOT EXISTS stock_transfer (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  transfer_no VARCHAR(30) UNIQUE NOT NULL COMMENT '调拨单号（DB+时间戳）',
  product_id  INT NOT NULL COMMENT '产品ID',
  batch_no    VARCHAR(30) COMMENT '批次号',
  from_location_id INT COMMENT '调出库位ID',
  to_location_id   INT COMMENT '调入库位ID',
  quantity    DECIMAL(12,2) NOT NULL COMMENT '调拨数量(kg)',
  status      VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/DONE/CANCELLED',
  member_id   INT COMMENT '经办人ID',
  remark      VARCHAR(500) COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_st_product FOREIGN KEY (product_id) REFERENCES product(id),
  CONSTRAINT fk_st_member FOREIGN KEY (member_id) REFERENCES member(id),
  KEY idx_st_status (status)
) COMMENT '库存调拨单';

-- ============================================================
-- 13. 退货单
-- ============================================================
CREATE TABLE IF NOT EXISTS return_order (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  return_no   VARCHAR(30) UNIQUE NOT NULL COMMENT '退货单号（TH+时间戳）',
  order_id    INT COMMENT '关联出库单ID',
  customer_id INT COMMENT '客户ID',
  product_id  INT NOT NULL COMMENT '产品ID',
  batch_no    VARCHAR(30) COMMENT '批次号',
  quantity    DECIMAL(12,2) NOT NULL COMMENT '退货数量(kg)',
  reason      VARCHAR(200) COMMENT '退货原因',
  status      VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/DONE/CANCELLED',
  member_id   INT COMMENT '经办人ID',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ro_order FOREIGN KEY (order_id) REFERENCES warehouse_order(id),
  CONSTRAINT fk_ro_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
  CONSTRAINT fk_ro_product FOREIGN KEY (product_id) REFERENCES product(id),
  KEY idx_ro_status (status)
) COMMENT '退货单';

-- ============================================================
-- 14. 质检记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS quality_inspection (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  inspect_no  VARCHAR(30) UNIQUE NOT NULL COMMENT '质检单号（QC+时间戳）',
  product_id  INT NOT NULL COMMENT '产品ID',
  batch_no    VARCHAR(30) COMMENT '批次号',
  order_id    INT COMMENT '关联单据ID',
  inspector_id INT COMMENT '质检员ID',
  result      VARCHAR(20) DEFAULT '合格' COMMENT '结果：合格/不合格/待定',
  quality_score INT COMMENT '质量评分(1-10)',
  inspect_date DATE NOT NULL COMMENT '质检日期',
  remark      VARCHAR(500) COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_qi_product FOREIGN KEY (product_id) REFERENCES product(id),
  CONSTRAINT fk_qi_order FOREIGN KEY (order_id) REFERENCES warehouse_order(id),
  KEY idx_qi_result (result)
) COMMENT '质检记录';

-- ============================================================
-- 15. 价格调整记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS price_history (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  product_id  INT NOT NULL COMMENT '产品ID',
  old_price   DECIMAL(12,2) COMMENT '调整前价格',
  new_price   DECIMAL(12,2) NOT NULL COMMENT '调整后价格',
  reason      VARCHAR(200) COMMENT '调整原因',
  operator_id INT COMMENT '操作人ID',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ph_product FOREIGN KEY (product_id) REFERENCES product(id),
  CONSTRAINT fk_ph_member FOREIGN KEY (operator_id) REFERENCES member(id)
) COMMENT '价格调整记录';

-- ============================================================
-- 16. 结算记录表
-- ============================================================
CREATE TABLE IF NOT EXISTS settlement_record (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  settle_no   VARCHAR(30) UNIQUE NOT NULL COMMENT '结算单号（JS+时间戳）',
  customer_id INT COMMENT '客户ID',
  order_id    INT COMMENT '关联单据ID',
  amount      DECIMAL(14,2) NOT NULL COMMENT '结算金额(元)',
  method      VARCHAR(20) DEFAULT '现金' COMMENT '方式：现金/转账/微信/支付宝',
  status      VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/PAID/REFUNDED',
  settle_date DATE NOT NULL COMMENT '结算日期',
  member_id   INT COMMENT '经办人ID',
  remark      VARCHAR(500) COMMENT '备注',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_sr_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
  CONSTRAINT fk_sr_order FOREIGN KEY (order_id) REFERENCES warehouse_order(id),
  KEY idx_sr_status (status)
) COMMENT '结算记录';

-- ============================================================
-- 17. 操作日志表
-- ============================================================
CREATE TABLE IF NOT EXISTS operation_log (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id   INT COMMENT '操作人ID',
  member_name VARCHAR(50) COMMENT '操作人姓名（冗余）',
  module      VARCHAR(50) NOT NULL COMMENT '模块：member/product/order/inventory...',
  action      VARCHAR(20) NOT NULL COMMENT '操作：INSERT/UPDATE/DELETE/LOGIN/LOGOUT',
  target_id   INT COMMENT '操作对象ID',
  target_desc VARCHAR(200) COMMENT '操作对象描述',
  detail      VARCHAR(1000) COMMENT '操作详情',
  ip          VARCHAR(50) COMMENT 'IP地址',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_ol_member (member_id),
  KEY idx_ol_module (module),
  KEY idx_ol_time (create_time)
) COMMENT '操作日志';

-- ============================================================
-- 18. 系统通知/预警表
-- ============================================================
CREATE TABLE IF NOT EXISTS notification (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  type        VARCHAR(30) NOT NULL COMMENT '类型：LOW_STOCK/EXPIRE_SOON/ORDER_PENDING/SYSTEM',
  title       VARCHAR(100) NOT NULL COMMENT '标题',
  content     VARCHAR(500) COMMENT '内容',
  level       VARCHAR(10) DEFAULT 'INFO' COMMENT '级别：INFO/WARNING/CRITICAL',
  is_read     TINYINT DEFAULT 0 COMMENT '是否已读：0未读 1已读',
  target_id   INT COMMENT '关联对象ID',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_n_read (is_read),
  KEY idx_n_type (type),
  KEY idx_n_time (create_time)
) COMMENT '系统通知预警';

-- ============================================================
-- 19. 价格/成本变更审计表（冗余一个专项审计表展示设计能力）
-- ============================================================
CREATE TABLE IF NOT EXISTS product_price_audit (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id  INT NOT NULL COMMENT '产品ID',
  field_name  VARCHAR(50) NOT NULL COMMENT '变更字段',
  old_value   VARCHAR(200) COMMENT '旧值',
  new_value   VARCHAR(200) COMMENT '新值',
  operator_id INT COMMENT '操作人ID',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ppa_product FOREIGN KEY (product_id) REFERENCES product(id)
) COMMENT '产品变更审计';

-- ============================================================
-- 种子数据
-- ============================================================

-- 产品分类
INSERT IGNORE INTO product_category (id, name, sort_order) VALUES
(1, '粮食', 1), (2, '蔬菜', 2), (3, '水果', 3), (4, '肉禽', 4), (5, '水产', 5);

-- 成员（密码 BCrypt 加密，统一为 Admin@2026 等）
INSERT IGNORE INTO member (name, phone, join_date, username, password, role) VALUES
('张伟', '13800138001', '2023-03-15', 'CW', '$2a$10$3XwP2ioLRgAhMx0Y4Q7NfOZ2oCFRy/Qfe0tY82lla3ujVPz7TVlFm', 'OPERATOR'),
('李明', '13800138002', '2023-05-20', 'CC', '$2a$10$.yPZy0Qw3wve12K3zhHzDO24qnpfDegrmMysjL6nqN2B.Zpi405ZC', 'AUDITOR'),
('王强', '13800138003', '2022-09-01', 'CK', '$2a$10$UfyNEfIYciVxHMbigAqrJ.yDnD5u4d6wNl8DX//yqo4LqICWIlQLq', 'MANAGER'),
('系统管理员', '13800138000', '2022-01-01', 'admin', '$2a$10$lb39Eq4BSnWusDh0N3Af1epElZniXJBBRahBmACycysOwunCZlmDu', 'ADMIN');

-- 农产品
INSERT IGNORE INTO product (name, category_id, category, origin, unit, certification, shelf_life_days, min_stock, price, spec, description) VALUES
('有机番茄', 2, '蔬菜', '山东寿光', '公斤', '有机', 14, 50, 8.50, '500g/袋', '有机认证番茄，口感好'),
('绿色黄瓜', 2, '蔬菜', '河北邯郸', '公斤', '绿色', 10, 50, 6.00, '1kg/袋', '绿色认证黄瓜'),
('无公害大米', 1, '粮食', '黑龙江五常', '公斤', '无公害', 365, 200, 12.00, '5kg/袋', '五常大米，品质优良'),
('红富士苹果', 3, '水果', '陕西洛川', '公斤', '普通', 30, 100, 10.00, '1kg/袋', '洛川红富士'),
('土鸡蛋', 4, '肉禽', '河南南阳', '公斤', '绿色', 21, 50, 15.00, '30枚/盒', '散养土鸡蛋');

-- 供应商
INSERT IGNORE INTO supplier (name, contact, phone, address, credit_level, cooperation_status) VALUES
('寿光蔬菜合作社', '赵大', '13700137001', '山东省寿光市', 'A', '合作中'),
('五常大米加工厂', '钱二', '13700137002', '黑龙江省五常市', 'A', '合作中'),
('南阳禽蛋基地', '孙三', '13700137003', '河南省南阳市', 'B', '合作中');

-- 客户
INSERT IGNORE INTO customer (name, type, contact, phone, address, credit_level, balance) VALUES
('阳光批发市场', '批发商', '赵六', '13900139001', '北京市朝阳区', 'A', 50000),
('惠民生鲜超市', '商超', '钱七', '13900139002', '上海市浦东新区', 'A', 30000),
('机关食堂', '食堂', '孙八', '13900139003', '广州市天河区', 'B', 15000),
('电商优选', '电商', '周九', '13900139004', '杭州市余杭区', 'A', 80000);

-- 库位
INSERT IGNORE INTO warehouse_location (code, zone, shelf, level, type, capacity, status) VALUES
('A-01-01', 'A', '01', '01', '普通', 2000, '使用中'),
('A-01-02', 'A', '01', '02', '普通', 2000, '使用中'),
('B-01-01', 'B', '01', '01', '冷藏', 1500, '使用中'),
('B-01-02', 'B', '01', '02', '冷藏', 1500, '空闲'),
('C-01-01', 'C', '01', '01', '恒温', 1000, '使用中'),
('C-01-02', 'C', '01', '02', '恒温', 1000, '空闲');
