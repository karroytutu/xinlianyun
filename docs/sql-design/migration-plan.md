# Flyway 迁移计划

> **文档版本**：V1.0
> **编制日期**：2026-03-31
> **适用范围**：快消品供应链ERP系统数据库版本管理

---

## 一、Flyway 配置概述

### 1.1 版本管理策略

采用 Flyway 进行数据库版本化管理，实现：
- 数据库结构版本控制
- 自动化迁移执行
- 环境一致性保证
- 回滚支持

### 1.2 迁移脚本目录结构

```
script/sql/migration/
├── xly_erp_system_db/                    # 系统管理数据库
│   ├── V1.0.0__init_schema.sql           # 初始化Schema
│   ├── V1.0.1__create_sys_user.sql       # 用户表
│   ├── V1.0.2__create_sys_role.sql       # 角色表
│   ├── V1.0.3__create_sys_permission.sql # 权限表
│   ├── V1.0.4__create_sys_menu.sql       # 菜单表
│   ├── V1.0.5__create_sys_user_role.sql  # 用户角色关联表
│   ├── V1.0.6__create_sys_role_permission.sql
│   ├── V1.0.7__create_sys_operation_log.sql
│   ├── V1.0.8__init_sys_data.sql         # 初始数据
│   └── V1.6.0__create_rpt_tables.sql     # 报表服务表
│
├── xly_erp_basics_db/                    # 基础资料数据库
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_mst_organization.sql
│   ├── V1.0.2__create_mst_product_category.sql
│   ├── V1.0.3__create_mst_product.sql
│   ├── V1.0.4__create_mst_product_sku.sql
│   ├── V1.0.5__create_mst_supplier.sql
│   ├── V1.0.6__create_mst_warehouse.sql
│   ├── V1.0.7__create_mst_vehicle.sql
│   └── V1.0.8__init_mst_data.sql
│
├── xly_erp_crm_db/                       # 客户关系数据库
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_crm_customer.sql
│   ├── V1.0.2__create_crm_contact.sql
│   ├── V1.0.3__create_crm_visit.sql
│   ├── V1.0.4__create_crm_complaint.sql
│   └── V1.0.5__init_crm_data.sql
│
├── xly_erp_order_db/                     # 订单管理数据库
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_ord_sales_order.sql
│   ├── V1.0.2__create_ord_sales_order_item.sql
│   ├── V1.0.3__create_ord_purchase_order.sql
│   ├── V1.0.4__create_ord_purchase_order_item.sql
│   ├── V1.0.5__create_ord_return_order.sql
│   └── V1.0.6__init_ord_data.sql
│
├── xly_erp_wms_db/                       # 仓储物流数据库
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_wms_inbound.sql
│   ├── V1.0.2__create_wms_inbound_item.sql
│   ├── V1.0.3__create_wms_outbound.sql
│   ├── V1.0.4__create_wms_outbound_item.sql
│   ├── V1.0.5__create_wms_inventory.sql
│   ├── V1.0.6__create_wms_inventory_reserve.sql
│   ├── V1.0.7__create_wms_delivery.sql
│   ├── V1.0.8__create_wms_stock_check.sql
│   └── V1.0.9__init_wms_data.sql
│
├── xly_erp_finance_db/                   # 财务管理数据库
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_fin_receivable.sql
│   ├── V1.0.2__create_fin_payable.sql
│   ├── V1.0.3__create_fin_receipt.sql
│   ├── V1.0.4__create_fin_payment.sql
│   ├── V1.0.5__create_fin_voucher.sql
│   ├── V1.0.6__create_fin_voucher_entry.sql
│   ├── V1.0.7__create_fin_account.sql
│   ├── V1.0.8__create_fin_settlement_log.sql
│   └── V1.0.9__init_fin_data.sql
│
└── xly_erp_marketing_db/                 # 营销管理数据库
    ├── V1.0.0__init_schema.sql
    ├── V1.0.1__create_mkt_promotion.sql
    ├── V1.0.2__create_mkt_coupon.sql
    ├── V1.0.3__create_mkt_coupon_record.sql
    ├── V1.0.4__create_mkt_activity.sql
    └── V1.0.5__init_mkt_data.sql
```

---

## 二、迁移版本规划

### 2.1 版本号规则

```
V{主版本}.{次版本}.{补丁版本}__{描述}.sql

示例：
V1.0.0__init_schema.sql
V1.0.1__create_sys_user.sql
```

**版本号说明**：
- **主版本**：重大架构变更
- **次版本**：新增表或重大结构调整
- **补丁版本**：字段调整、索引优化等

### 2.2 迁移执行顺序

按照服务依赖关系，数据库迁移执行顺序：

```
阶段1：基础设施（无依赖）
├── V1.0.x - xly_erp_system_db（系统管理）
└── V1.0.x - xly_erp_basics_db（基础资料）

阶段2：业务服务（依赖basics）
├── V1.1.x - xly_erp_crm_db（客户关系）
└── V1.5.x - xly_erp_marketing_db（营销管理）

阶段3：核心业务（依赖crm/basics）
├── V1.2.x - xly_erp_order_db（订单管理）
└── V1.3.x - xly_erp_wms_db（仓储物流）

阶段4：财务结算（依赖order/wms）
└── V1.4.x - xly_erp_finance_db（财务管理）

阶段5：报表服务（依赖所有服务）
└── V1.6.x - xly_erp_system_db（报表表结构）
```

---

## 三、详细迁移计划

### 3.1 xly_erp_system_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema、扩展插件 |
| V1.0.1 | V1.0.1__create_sys_user.sql | DDL | 创建用户表 |
| V1.0.2 | V1.0.2__create_sys_role.sql | DDL | 创建角色表 |
| V1.0.3 | V1.0.3__create_sys_permission.sql | DDL | 创建权限表 |
| V1.0.4 | V1.0.4__create_sys_menu.sql | DDL | 创建菜单表 |
| V1.0.5 | V1.0.5__create_sys_user_role.sql | DDL | 创建用户角色关联表 |
| V1.0.6 | V1.0.6__create_sys_role_permission.sql | DDL | 创建角色权限关联表 |
| V1.0.7 | V1.0.7__create_sys_operation_log.sql | DDL | 创建操作日志表 |
| V1.0.8 | V1.0.8__init_sys_data.sql | DML | 初始化角色、管理员数据 |
| V1.6.0 | V1.6.0__create_rpt_tables.sql | DDL | 创建报表服务表结构 |
| V1.6.1 | V1.6.1__init_rpt_data.sql | DML | 初始化报表模板数据 |

### 3.2 xly_erp_basics_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema |
| V1.0.1 | V1.0.1__create_mst_organization.sql | DDL | 创建组织架构表 |
| V1.0.2 | V1.0.2__create_mst_product_category.sql | DDL | 创建商品分类表 |
| V1.0.3 | V1.0.3__create_mst_product.sql | DDL | 创建商品主表 |
| V1.0.4 | V1.0.4__create_mst_product_sku.sql | DDL | 创建商品SKU表 |
| V1.0.5 | V1.0.5__create_mst_supplier.sql | DDL | 创建供应商表 |
| V1.0.6 | V1.0.6__create_mst_warehouse.sql | DDL | 创建仓库表 |
| V1.0.7 | V1.0.7__create_mst_vehicle.sql | DDL | 创建车辆表 |
| V1.0.8 | V1.0.8__init_mst_data.sql | DML | 初始化组织、分类、仓库数据 |

### 3.3 xly_erp_crm_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema |
| V1.0.1 | V1.0.1__create_crm_customer.sql | DDL | 创建客户档案表 |
| V1.0.2 | V1.0.2__create_crm_contact.sql | DDL | 创建联系人表 |
| V1.0.3 | V1.0.3__create_crm_visit.sql | DDL | 创建拜访记录表 |
| V1.0.4 | V1.0.4__create_crm_complaint.sql | DDL | 创建投诉建议表 |
| V1.0.5 | V1.0.5__init_crm_data.sql | DML | 初始化客户类型等基础数据 |

### 3.4 xly_erp_order_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema |
| V1.0.1 | V1.0.1__create_ord_sales_order.sql | DDL | 创建销售订单表 |
| V1.0.2 | V1.0.2__create_ord_sales_order_item.sql | DDL | 创建销售订单明细表 |
| V1.0.3 | V1.0.3__create_ord_purchase_order.sql | DDL | 创建采购订单表 |
| V1.0.4 | V1.0.4__create_ord_purchase_order_item.sql | DDL | 创建采购订单明细表 |
| V1.0.5 | V1.0.5__create_ord_return_order.sql | DDL | 创建退换货订单表 |
| V1.0.6 | V1.0.6__init_ord_data.sql | DML | 初始化订单状态配置 |

### 3.5 xly_erp_wms_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema |
| V1.0.1 | V1.0.1__create_wms_inbound.sql | DDL | 创建入库单表 |
| V1.0.2 | V1.0.2__create_wms_inbound_item.sql | DDL | 创建入库单明细表 |
| V1.0.3 | V1.0.3__create_wms_outbound.sql | DDL | 创建出库单表 |
| V1.0.4 | V1.0.4__create_wms_outbound_item.sql | DDL | 创建出库单明细表 |
| V1.0.5 | V1.0.5__create_wms_inventory.sql | DDL | 创建库存表 |
| V1.0.6 | V1.0.6__create_wms_inventory_reserve.sql | DDL | 创建库存预留表 |
| V1.0.7 | V1.0.7__create_wms_delivery.sql | DDL | 创建配送单表 |
| V1.0.8 | V1.0.8__create_wms_stock_check.sql | DDL | 创建库存盘点表 |
| V1.0.9 | V1.0.9__init_wms_data.sql | DML | 初始化库存预警规则 |

### 3.6 xly_erp_finance_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema |
| V1.0.1 | V1.0.1__create_fin_receivable.sql | DDL | 创建应收账款表 |
| V1.0.2 | V1.0.2__create_fin_payable.sql | DDL | 创建应付账款表 |
| V1.0.3 | V1.0.3__create_fin_receipt.sql | DDL | 创建收款单表 |
| V1.0.4 | V1.0.4__create_fin_payment.sql | DDL | 创建付款单表 |
| V1.0.5 | V1.0.5__create_fin_voucher.sql | DDL | 创建会计凭证表 |
| V1.0.6 | V1.0.6__create_fin_voucher_entry.sql | DDL | 创建凭证分录表 |
| V1.0.7 | V1.0.7__create_fin_account.sql | DDL | 创建财务账户表 |
| V1.0.8 | V1.0.8__create_fin_settlement_log.sql | DDL | 创建核销日志表 |
| V1.0.9 | V1.0.9__init_fin_data.sql | DML | 初始化财务账户数据 |

### 3.7 xly_erp_marketing_db

| 版本 | 文件名 | 类型 | 说明 |
|------|--------|------|------|
| V1.0.0 | V1.0.0__init_schema.sql | DDL | 创建Schema |
| V1.0.1 | V1.0.1__create_mkt_promotion.sql | DDL | 创建促销方案表 |
| V1.0.2 | V1.0.2__create_mkt_coupon.sql | DDL | 创建优惠券模板表 |
| V1.0.3 | V1.0.3__create_mkt_coupon_record.sql | DDL | 创建优惠券记录表 |
| V1.0.4 | V1.0.4__create_mkt_activity.sql | DDL | 创建活动表 |
| V1.0.5 | V1.0.5__init_mkt_data.sql | DML | 初始化促销类型配置 |

---

## 四、环境隔离

### 4.1 Schema隔离策略

| 环境 | Schema | 说明 |
|------|--------|------|
| 开发环境 | dev | 开发调试使用 |
| 生产环境 | public | 生产部署使用 |

### 4.2 迁移脚本适配

迁移脚本使用 `IF NOT EXISTS` 和动态Schema：

```sql
-- 示例：适配多Schema的表创建脚本
CREATE TABLE IF NOT EXISTS ${schema}.sys_user (
    id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    ...
);
```

### 4.3 Flyway配置

**application-dev.yml**：
```yaml
spring:
  flyway:
    enabled: true
    schemas: dev
    locations: classpath:db/migration
    baseline-on-migrate: true
```

**application-prod.yml**：
```yaml
spring:
  flyway:
    enabled: true
    schemas: public
    locations: classpath:db/migration
    baseline-on-migrate: true
```

---

## 五、初始数据规划

### 5.1 系统管理初始化数据

| 数据项 | 说明 |
|--------|------|
| 默认角色 | 系统管理员、销售主管、销售员、仓库主管、仓管员、财务 |
| 管理员账号 | admin/admin123 |
| 默认菜单 | 系统管理、基础资料模块菜单 |
| 默认权限 | 各角色基础权限 |

### 5.2 基础资料初始化数据

| 数据项 | 说明 |
|--------|------|
| 组织架构 | 公司、销售部、仓储部、财务部、采购部 |
| 商品分类 | 饮料、碳酸饮料、果汁饮料、休闲食品、膨化食品 |
| 默认仓库 | 主仓库、冷藏仓 |
| 供应商等级 | 战略供应商、重点供应商、普通供应商 |

### 5.3 财务初始化数据

| 数据项 | 说明 |
|--------|------|
| 财务账户 | 默认银行账户、现金账户 |
| 凭证字 | 记、收、付、转 |

---

## 六、迁移执行指南

### 6.1 执行前检查

```bash
# 1. 检查数据库连接
psql -h localhost -U postgres -l

# 2. 检查目标数据库是否存在
psql -h localhost -U postgres -c "SELECT datname FROM pg_database WHERE datname LIKE 'xly_erp%';"

# 3. 检查Schema是否存在
psql -h localhost -U postgres -d xly_erp_system_db -c "SELECT schema_name FROM information_schema.schemata;"
```

### 6.2 执行迁移

```bash
# 方式一：通过Spring Boot应用启动自动执行
java -jar erp-system.jar --spring.profiles.active=dev

# 方式二：使用Flyway命令行
flyway -url=jdbc:postgresql://localhost:5432/xly_erp_system_db \
       -user=postgres \
       -password=xxx \
       -schemas=dev \
       migrate
```

### 6.3 迁移验证

```bash
# 检查迁移历史
psql -h localhost -U postgres -d xly_erp_system_db -c "SELECT * FROM flyway_schema_history ORDER BY installed_rank;"

# 检查表是否创建成功
psql -h localhost -U postgres -d xly_erp_system_db -c "\dt dev.*"
```

### 6.4 回滚操作

> Flyway Community版本不支持自动回滚，需手动编写回滚脚本。

```bash
# 手动回滚示例
psql -h localhost -U postgres -d xly_erp_system_db -f rollback/V1.0.8__rollback_init_sys_data.sql
```

---

## 七、迁移脚本模板

### 7.1 Schema初始化脚本

```sql
-- V1.0.0__init_schema.sql
-- ============================================
-- Schema初始化
-- 数据库：xly_erp_system_db
-- ============================================

-- 创建Schema（如果不存在）
CREATE SCHEMA IF NOT EXISTS dev;
CREATE SCHEMA IF NOT EXISTS public;

-- 设置默认Schema
SET search_path TO public;

-- 创建UUID扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 创建pgcrypto扩展（用于加密）
CREATE EXTENSION IF NOT EXISTS pgcrypto;
```

### 7.2 表创建脚本

```sql
-- V1.0.1__create_sys_user.sql
-- ============================================
-- 用户表
-- ============================================

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT NOT NULL,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(50) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    avatar VARCHAR(255),
    org_id BIGINT,
    org_name VARCHAR(100),
    status SMALLINT NOT NULL DEFAULT 1,
    last_login_at TIMESTAMP,
    last_login_ip VARCHAR(50),
    pwd_updated_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_sys_user PRIMARY KEY (id),
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_sys_user_org_id ON sys_user (org_id);
CREATE INDEX IF NOT EXISTS idx_sys_user_status ON sys_user (status);

-- 添加注释
COMMENT ON TABLE sys_user IS '用户表';
COMMENT ON COLUMN sys_user.id IS '主键ID';
-- ... 其他字段注释
```

### 7.3 初始数据脚本

```sql
-- V1.0.8__init_sys_data.sql
-- ============================================
-- 系统管理初始数据
-- ============================================

-- 初始化角色数据
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, created_at, is_deleted, version) VALUES
(1, 'ADMIN', '系统管理员', 1, 1, 1, CURRENT_TIMESTAMP, 0, 0),
(2, 'SALES_MANAGER', '销售主管', 2, 2, 1, CURRENT_TIMESTAMP, 0, 0),
(3, 'SALES', '销售员', 3, 3, 1, CURRENT_TIMESTAMP, 0, 0),
(4, 'WAREHOUSE_MANAGER', '仓库主管', 2, 4, 1, CURRENT_TIMESTAMP, 0, 0),
(5, 'WAREHOUSE', '仓管员', 2, 5, 1, CURRENT_TIMESTAMP, 0, 0),
(6, 'FINANCE', '财务', 1, 6, 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (id) DO NOTHING;

-- 初始化管理员用户（密码：admin123）
INSERT INTO sys_user (id, username, password, real_name, status, created_at, is_deleted, version) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1, CURRENT_TIMESTAMP, 0, 0)
ON CONFLICT (id) DO NOTHING;

-- 关联管理员角色
INSERT INTO sys_user_role (id, user_id, role_id, created_at) VALUES
(1, 1, 1, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;
```

---

## 八、注意事项

### 8.1 迁移脚本编写规范

1. **幂等性**：使用 `IF NOT EXISTS`、`IF EXISTS` 确保脚本可重复执行
2. **事务控制**：单张表DDL放在一个脚本中，确保原子性
3. **注释完整**：每个脚本必须有头部注释，说明用途
4. **版本递增**：版本号必须递增，不可跳过

### 8.2 禁止操作

1. **禁止修改已执行的脚本**：已执行的脚本不可修改
2. **禁止删除迁移记录**：`flyway_schema_history` 表记录不可删除
3. **禁止跳过版本号**：版本号必须连续递增

### 8.3 常见问题处理

| 问题 | 原因 | 解决方案 |
|------|------|----------|
| 迁移校验失败 | 脚本被修改 | 使用 `flyway repair` 修复校验和 |
| 版本号冲突 | 重复版本号 | 更正版本号 |
| 表已存在 | 手动创建过表 | 使用 `baseline-on-migrate` |
| 外键约束失败 | 执行顺序错误 | 调整脚本执行顺序 |

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-31 | Qoder | 初始版本 |
