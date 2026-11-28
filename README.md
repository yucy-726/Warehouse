# 🌾 合作社农产品仓储管理系统

> 基于 Spring Boot + Vue 3 的农产品仓储全流程管理平台，支持出入库、库存预警、采购管理、盘点调拨、结算审计等 19 张表完整业务闭环。

---

## 📖 项目简介

本系统是为农产品合作社设计的仓储管理信息系统，实现从**采购入库 → 库存管理 → 销售出库 → 结算审计**的全流程数字化管理。系统采用前后端分离架构，支持多角色权限控制（RBAC），内置数据可视化仪表盘和智能预警机制。

### 核心特性

- 🔐 **JWT 认证 + RBAC 四角色权限**（系统管理员/仓库经理/仓储操作员/财务审计员）
- 📊 **数据可视化**：ECharts 趋势图、饼图、柱状图、金额对比图
- ⚠️ **三级库存预警**：低库存（动态阈值）/ 临期预警 / 过期预警
- 🔄 **单据状态机**：待审核 → 已审核 → 已完成/已取消，全流程可追溯
- 🛒 **采购管理**：供应商 → 采购单 → 入库联动
- 📋 **库存盘点**：草稿 → 提交 → 确认，实盘 vs 账面差异分析
- 🔄 **调拨管理**：库位间库存调拨
- ↩️ **退货管理**：客户退货全流程
- 💰 **结算管理**：收款/退款记录
- 📝 **AOP 操作日志**：自动记录所有增删改操作，审计追溯
- 🏢 **库位管理**：仓库分区/货架/库位编码

---

## 🛠️ 技术栈

### 后端
| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.15 | 核心框架 |
| Spring Security | 5.7 | 认证授权（JWT） |
| MyBatis | 2.3.1 | ORM 框架 |
| MySQL | 8.0 | 数据库 |
| Druid | 1.2.16 | 数据库连接池 |
| JJWT | 0.11.5 | JWT 令牌生成/解析 |
| Spring AOP | — | 操作日志切面 |
| ECharts | 6.x | 前端图表 |

### 前端
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue 3 | 3.5 | 核心框架 |
| Element Plus | 2.8 | UI 组件库 |
| Vite | 6 | 构建工具 |
| Pinia | 2.3 | 状态管理 |
| Vue Router | 4.4 | 路由管理 |
| Axios | 1.7 | HTTP 请求 |
| ECharts | 6.x | 数据可视化 |

---

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────┐
│                    浏览器 (Browser)                   │
│              Vue 3 + Element Plus + ECharts           │
│     Login / MainLayout / 17 个业务页面 / 全局设计系统    │
└──────────────────────┬──────────────────────────────┘
                       │ HTTP (axios + JWT Token)
                       ▼
┌─────────────────────────────────────────────────────┐
│               Nginx / Vite Dev Server                │
│                  /api → localhost:8181               │
└──────────────────────┬──────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│              Spring Boot (port 8181)                 │
│  ┌─────────┐  ┌──────────┐  ┌──────────────────┐   │
│  │Controller│→ │ Service  │→ │   MyBatis Mapper  │   │
│  │  (16个)  │  │  (16个)  │  │   (16组 XML)      │   │
│  └─────────┘  └──────────┘  └──────────────────┘   │
│  ┌──────────────────────────────────────────────┐   │
│  │ Security (JWT + RBAC) + AOP (操作日志)        │   │
│  └──────────────────────────────────────────────┘   │
└──────────────────────┬──────────────────────────────┘
                       │ JDBC (Druid)
                       ▼
┌─────────────────────────────────────────────────────┐
│                  MySQL 8 (port 3306)                 │
│                   19 张业务表                         │
└─────────────────────────────────────────────────────┘
```

---

## 🗄️ 数据库设计（19 张表）

### 用户与权限（3 张）
| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `member` | 合作社成员/用户 | username, password(BCrypt), role, status |
| `operation_log` | 操作日志 | module, action, target_id, ip |
| `notification` | 系统通知/预警 | type, level, is_read |

### 产品与供应商（5 张）
| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `product_category` | 产品分类 | name, sort_order |
| `product` | 农产品 | name, category_id, min_stock, price, shelf_life_days |
| `supplier` | 供应商 | name, contact, credit_level, cooperation_status |
| `quality_inspection` | 质检记录 | result, quality_score |
| `price_history` | 价格调整 | old_price, new_price, reason |

### 客户与销售（3 张）
| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `customer` | 客户 | name, type, credit_level, balance |
| `return_order` | 退货单 | quantity, reason, status |
| `settlement_record` | 结算记录 | amount, method, status |

### 仓储与库存（5 张）
| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `warehouse_location` | 库位 | code, zone, type, capacity |
| `inventory` | 库存 | batch_no, quantity, expire_date, status |
| `stock_check` | 盘点单 | total_diff, status |
| `stock_check_item` | 盘点明细 | book_qty, actual_qty, diff_qty |
| `stock_transfer` | 调拨单 | from/to_location, quantity |

### 订单与流转（3 张）
| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `warehouse_order` | 出入库单据 | order_no, type, quantity, status |
| `purchase_order` | 采购单 | supplier_id, quantity, unit_price |
| `product_price_audit` | 变更审计 | field_name, old_value, new_value |

### 表关系图
```
member ←─┐
customer ←┤
supplier ←┼─ warehouse_order ─→ product ─→ inventory
          │                           ↑
          │                    stock_check ─→ stock_check_item
          │                    stock_transfer ─→ warehouse_location×2
          │                    purchase_order ─→ supplier
          │
       operation_log / notification / price_history
```

---

## 🔐 权限模型（RBAC 四角色）

| 操作 | 系统管理员 | 仓库经理 | 仓储操作员 | 财务审计员 |
|------|:---------:|:-------:|:---------:|:---------:|
| 成员管理 CRUD | ✅ | ❌ | ❌ | ❌ |
| 产品/客户 增改 | ✅ | ✅ | ✅ | ❌ |
| 产品/客户 删除 | ✅ | ✅ | ❌ | ❌ |
| 创建/修改单据 | ✅ | ✅ | ✅ | ❌ |
| 审核/完成/取消 | ✅ | ✅ | ❌ | ❌ |
| 库存查询 | ✅ | ✅ | ✅ | ✅ |
| 库存调整 | ✅ | ✅ | ✅ | ❌ |
| 报表分析 | ✅ | ✅ | ❌ | ✅ |
| 操作日志 | ✅ | ❌ | ❌ | ✅ |

---

## 🚀 快速启动

### 环境要求
- Java 8 (JDK 1.8.0_281+)
- Maven 3.9+
- MySQL 8.0
- Node.js 18+

### 启动步骤

```bash
# 1. 初始化数据库
mysql -uroot -p123456 < backend/src/main/resources/init.sql

# 2. 启动后端（端口 8181）
cd backend
mvn clean spring-boot:run -Dmaven.test.skip=true

# 3. 启动前端（端口 5173）
cd frontend
npx vite --port 5173

# 4. 浏览器访问
open http://localhost:5173
```

### 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `Admin@2026` | 系统管理员 |
| `CK` | `CK@2026` | 仓库经理 |
| `CW` | `CW@2026` | 仓储操作员 |
| `CC` | `CC@2026` | 财务审计员 |

---

## 📊 功能模块

| 模块 | 路由 | 功能 |
|------|------|------|
| 📊 仪表盘 | `/dashboard` | 统计卡片 + ECharts 图表 + 预警面板 |
| 👥 成员管理 | `/users` | 账号/权限/角色管理 |
| 🥬 农产品管理 | `/products` | 产品信息/分类/安全库存/参考价 |
| 📋 出入库管理 | `/orders` | 入库/出库单据全流程 |
| 📦 库存管理 | `/inventory` | 批次库存/预警高亮 |
| 🏢 客户管理 | `/suppliers` | 客户信息/信用等级 |
| 🛒 采购管理 | `/purchases` | 供应商采购全流程 |
| 📋 库存盘点 | `/stockCheck` | 草稿→提交→确认 |
| 🔄 调拨管理 | `/transfers` | 库位间库存调拨 |
| ↩️ 退货管理 | `/returns` | 客户退货流程 |
| 💰 结算管理 | `/settlements` | 收款/退款记录 |
| 🏢 库位管理 | `/locations` | 仓库分区/货架管理 |
| 📝 操作日志 | `/logs` | 审计追溯 |
| 🔔 系统通知 | `/notifications` | 预警消息管理 |
| 📊 报表分析 | `/reports` | ECharts 数据分析 |

---

## 🔧 配置说明

### 环境变量
| 变量 | 默认值 | 说明 |
|------|--------|------|
| `DB_URL` | `jdbc:mysql://localhost:3306/coop_storage` | 数据库连接 |
| `DB_USER` | `root` | 数据库用户 |
| `DB_PASS` | `123456` | 数据库密码 |
| `JWT_SECRET` | 内置密钥 | JWT 签名密钥 |

### 端口规划
| 端口 | 用途 | 注意 |
|------|------|------|
| 3306 | MySQL | — |
| 8181 | Spring Boot | 8080 被 Windows 保留 |
| 5173 | Vite 前端 | 3000 被权限限制 |

---

## 📁 项目结构

```
project/
├── backend/                          # Spring Boot 后端
│   ├── src/main/java/com/coop/
│   │   ├── config/                   # SecurityConfig
│   │   ├── controller/               # 16 个 Controller
│   │   ├── service/                  # 16 个 Service
│   │   ├── mapper/                   # 16 个 Mapper
│   │   ├── pojo/                     # 20 个实体类
│   │   ├── security/                 # JWT 相关
│   │   ├── aspect/                   # AOP 操作日志
│   │   └── common/                   # Result/BizException/PageResult
│   ├── src/main/resources/
│   │   ├── init.sql                  # 数据库初始化（19 表）
│   │   ├── mapper/                   # 16 个 Mapper XML
│   │   └── application.properties
│   └── src/test/java/com/coop/       # 46 个单元测试
├── frontend/                         # Vue 3 前端
│   ├── src/
│   │   ├── views/                    # 17 个页面
│   │   ├── layouts/                  # MainLayout
│   │   ├── stores/                   # Pinia auth store
│   │   ├── components/               # EChart 组件
│   │   ├── api/                      # API 接口封装
│   │   ├── router/                   # 路由配置
│   │   └── styles/                   # 全局设计系统
│   └── package.json
├── docs/                             # 项目文档
│   ├── worklogs/                     # 工作日志
│   └── knowledge-base/               # 经验知识库
├── docker-compose.yml                # Docker 编排
├── .github/workflows/ci.yml          # CI/CD
└── README.md                         # 本文件
```

---

## 📈 系统规模

| 维度 | 数量 |
|------|------|
| 数据库表 | **19 张** |
| 后端 Controller | 16 个 |
| 后端 Service | 16 个 |
| 前端页面 | **17 个** |
| 单元测试 | **46 个** |
| ECharts 图表 | 6 个 |
| API 接口 | 100+ 个 |

---

## 📄 相关文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 环境搭建与错误排查 | `docs/knowledge-base/KB-20260920-` | 15 个问题 + 检查清单 |
| 工作日志 | `docs/worklogs/` | 开发过程记录 |
| 冒烟测试报告 | `docs/smoke-test-report.md` | 22 项 API 测试 |
