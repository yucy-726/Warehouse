-- ============================================================
-- 合作社农产品仓储管理系统 - 数据库初始化脚本
-- 库名: coop_storage
-- 字符集: utf8mb4
-- ============================================================

DROP DATABASE IF EXISTS coop_storage;
CREATE DATABASE coop_storage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE coop_storage;

-- ============================================================
-- 1. 合作社成员表（替换原 user 表）
-- ============================================================
CREATE TABLE member (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(50)  NOT NULL COMMENT '姓名',
  phone       VARCHAR(20)           COMMENT '联系电话',
  join_date   DATE                  COMMENT '入社日期',
  crop_type   VARCHAR(50)           COMMENT '负责作物类型（粮食/蔬菜/水果/肉禽/水产）',
  username    VARCHAR(50)  UNIQUE    COMMENT '登录账号',
  password    VARCHAR(100)          COMMENT '密码',
  role        VARCHAR(20)  NOT NULL DEFAULT 'MEMBER' COMMENT '角色：ADMIN/LEADER/MEMBER',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '合作社成员';

-- ============================================================
-- 2. 农产品表
-- ============================================================
CREATE TABLE product (
  id              INT PRIMARY KEY AUTO_INCREMENT,
  name            VARCHAR(100) NOT NULL COMMENT '农产品名称',
  category        VARCHAR(30)  NOT NULL COMMENT '品类：粮食/蔬菜/水果/肉禽/水产',
  origin          VARCHAR(100)          COMMENT '产地',
  unit            VARCHAR(10)  NOT NULL DEFAULT '公斤' COMMENT '单位',
  certification   VARCHAR(20)           COMMENT '认证：有机/绿色/无公害/普通',
  shelf_life_days INT                   COMMENT '保质期天数',
  create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '农产品';

-- ============================================================
-- 3. 客户表
-- ============================================================
CREATE TABLE customer (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  name         VARCHAR(100) NOT NULL COMMENT '客户名称',
  type         VARCHAR(30)           COMMENT '类型：批发商/商超/食堂/电商',
  contact      VARCHAR(50)           COMMENT '联系人',
  phone        VARCHAR(20)           COMMENT '联系电话',
  address      VARCHAR(200)          COMMENT '地址',
  credit_level VARCHAR(10)          COMMENT '信用等级：A/B/C',
  create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '客户';

-- ============================================================
-- 4. 出入库单据表
-- ============================================================
CREATE TABLE warehouse_order (
  id          INT PRIMARY KEY AUTO_INCREMENT,
  order_no    VARCHAR(30)  UNIQUE NOT NULL COMMENT '单据号',
  type        VARCHAR(10)  NOT NULL COMMENT '类型：IN 入库 / OUT 出库',
  member_id   INT                     COMMENT '入库时的交售成员',
  customer_id INT                     COMMENT '出库时的客户',
  product_id  INT          NOT NULL    COMMENT '农产品ID',
  batch_no    VARCHAR(30)              COMMENT '批次号',
  quantity    DECIMAL(12,2) NOT NULL   COMMENT '数量',
  unit_price  DECIMAL(12,2)            COMMENT '单价（元）',
  total_amount DECIMAL(14,2)           COMMENT '总金额（元）',
  status      VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/DONE/CANCELLED',
  location    VARCHAR(50)              COMMENT '入库库位',
  produce_date DATE                    COMMENT '生产日期',
  expire_date  DATE                    COMMENT '保质期至',
  remark      VARCHAR(500)             COMMENT '备注',
  create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_order_member   FOREIGN KEY (member_id)   REFERENCES member(id),
  CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
  CONSTRAINT fk_order_product  FOREIGN KEY (product_id)  REFERENCES product(id)
) COMMENT '出入库单据';

-- ============================================================
-- 5. 库存表（按批次管理）
-- ============================================================
CREATE TABLE inventory (
  id             INT PRIMARY KEY AUTO_INCREMENT,
  product_id     INT          NOT NULL    COMMENT '农产品ID',
  batch_no       VARCHAR(30)              COMMENT '批次号',
  quantity       DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT '当前库存数量',
  location       VARCHAR(50)              COMMENT '库位',
  produce_date   DATE                     COMMENT '生产日期',
  expire_date    DATE                     COMMENT '过期日期',
  status         VARCHAR(20)  NOT NULL DEFAULT '正常' COMMENT '状态：正常/预警/已出库',
  create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES product(id)
) COMMENT '库存';

-- ============================================================
-- 索引
-- ============================================================
CREATE INDEX idx_order_no      ON warehouse_order(order_no);
CREATE INDEX idx_order_type    ON warehouse_order(type);
CREATE INDEX idx_order_status  ON warehouse_order(status);
CREATE INDEX idx_inventory_product ON inventory(product_id);
CREATE INDEX idx_inventory_batch   ON inventory(batch_no);

-- ============================================================
-- 种子数据
-- ============================================================
INSERT INTO member (name, phone, join_date, crop_type, username, password, role) VALUES
('张三', '13800138001', '2023-03-15', '蔬菜', 'zhangsan', '123456', 'MEMBER'),
('李四', '13800138002', '2023-05-20', '水果', 'lisi',     '123456', 'MEMBER'),
('王五', '13800138003', '2022-09-01', '粮食', 'wangwu',   '123456', 'LEADER'),
('管理员', '13800138000', '2022-01-01', NULL,  'admin',    '123456', 'ADMIN');

INSERT INTO product (name, category, origin, unit, certification, shelf_life_days) VALUES
('有机番茄', '蔬菜', '山东寿光', '公斤', '有机',  14),
('绿色黄瓜', '蔬菜', '河北邯郸', '公斤', '绿色',  10),
('无公害大米', '粮食', '黑龙江五常', '公斤', '无公害', 365),
('红富士苹果', '水果', '陕西洛川', '公斤', '普通',   30),
('土鸡蛋',   '肉禽', '河南南阳', '公斤', '绿色',  21);

INSERT INTO customer (name, type, contact, phone, address, credit_level) VALUES
('阳光批发市场',   '批发商', '赵六', '13900139001', '北京市朝阳区', 'A'),
('惠民生鲜超市',   '商超',   '钱七', '13900139002', '上海市浦东新区', 'A'),
('机关食堂',       '食堂',   '孙八', '13900139003', '广州市天河区',   'B'),
('电商优选',       '电商',   '周九', '13900139004', '杭州市余杭区',   'A');
