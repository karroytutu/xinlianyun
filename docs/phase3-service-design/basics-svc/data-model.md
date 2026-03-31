# basics-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统基础资料模块

---

## 1. 数据库概述

### 1.1 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_basics_db |
| Schema | public（生产）/ dev（开发） |
| 表数量 | 7张 |
| ORM框架 | MyBatis-Plus |

### 1.2 表清单

| 序号 | 表名 | 中文名称 | 说明 |
|------|------|----------|------|
| 1 | mst_organization | 组织架构表 | 组织树形结构 |
| 2 | mst_product_category | 商品分类表 | 分类树形结构 |
| 3 | mst_product | 商品主表 | 商品基本信息 |
| 4 | mst_product_sku | 商品SKU表 | 商品规格信息 |
| 5 | mst_supplier | 供应商表 | 供应商档案 |
| 6 | mst_warehouse | 仓库表 | 仓库资料 |
| 7 | mst_vehicle | 车辆表 | 车辆档案 |

### 1.3 表关系图

```
┌──────────────────┐         ┌──────────────────┐
│ mst_organization │         │mst_product_category│
│    (树形结构)     │         │    (树形结构)      │
└──────────────────┘         └────────┬─────────┘
                                      │
                                      │ 1:N
                                      ▼
                             ┌──────────────────┐
                             │   mst_product    │
                             └────────┬─────────┘
                                      │
                                      │ 1:N
                                      ▼
                             ┌──────────────────┐
                             │ mst_product_sku  │
                             └──────────────────┘

┌──────────────────┐         ┌──────────────────┐
│  mst_supplier    │         │  mst_warehouse   │
└──────────────────┘         └────────┬─────────┘
                                      │
                                      │ 1:N
                                      ▼
                             ┌──────────────────┐
                             │   mst_vehicle    │
                             └──────────────────┘
```

---

## 2. 公共字段规范

所有业务表继承 `BaseEntity`，包含以下公共字段：

| 字段名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| id | BIGINT | Snowflake ID | 主键 |
| created_at | TIMESTAMP | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | 创建人ID |
| updated_at | TIMESTAMP | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | 更新人ID |
| is_deleted | SMALLINT | 0 | 删除标记(0/1) |
| version | BIGINT | 0 | 乐观锁版本号 |

---

## 3. 表结构定义

### 3.1 mst_organization 组织架构表

**表说明**：存储组织架构树形结构，支持无限层级。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| org_code | VARCHAR(50) | NO | - | 组织编码，唯一 |
| org_name | VARCHAR(100) | NO | - | 组织名称 |
| org_type | SMALLINT | NO | 1 | 组织类型：1-公司 2-部门 3-小组 |
| parent_id | BIGINT | YES | NULL | 父组织ID |
| parent_path | VARCHAR(500) | YES | NULL | 父级路径（如：/1/2/3） |
| level | INT | NO | 1 | 层级深度 |
| leader_id | BIGINT | YES | NULL | 负责人ID（关联sys_user） |
| leader_name | VARCHAR(50) | YES | NULL | 负责人姓名（冗余） |
| phone | VARCHAR(20) | YES | NULL | 联系电话 |
| email | VARCHAR(100) | YES | NULL | 邮箱 |
| sort_order | INT | NO | 0 | 排序号 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_organization | PRIMARY | id | 主键索引 |
| uk_mst_organization_code | UNIQUE | org_code | 组织编码唯一索引 |
| idx_mst_organization_parent_id | INDEX | parent_id | 父组织ID索引 |
| idx_mst_organization_status | INDEX | status | 状态索引 |

**组织类型枚举**：

| 值 | 说明 | 适用场景 |
|----|------|----------|
| 1 | 公司 | 顶级组织 |
| 2 | 部门 | 二级组织 |
| 3 | 小组 | 三级及以下组织 |

---

### 3.2 mst_product_category 商品分类表

**表说明**：存储商品分类树形结构，最多支持3级。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| category_code | VARCHAR(50) | NO | - | 分类编码，唯一 |
| category_name | VARCHAR(100) | NO | - | 分类名称 |
| parent_id | BIGINT | YES | NULL | 父分类ID |
| parent_path | VARCHAR(500) | YES | NULL | 父级路径（如：/1/2） |
| level | INT | NO | 1 | 层级深度（1-3） |
| sort_order | INT | NO | 0 | 排序号 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_product_category | PRIMARY | id | 主键索引 |
| uk_mst_product_category_code | UNIQUE | category_code | 分类编码唯一索引 |
| idx_mst_product_category_parent_id | INDEX | parent_id | 父分类ID索引 |
| idx_mst_product_category_status | INDEX | status | 状态索引 |

---

### 3.3 mst_product 商品主表

**表说明**：存储商品基本信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| product_code | VARCHAR(50) | NO | - | 商品编码，唯一 |
| product_name | VARCHAR(200) | NO | - | 商品名称 |
| category_id | BIGINT | YES | NULL | 分类ID |
| category_name | VARCHAR(100) | YES | NULL | 分类名称（冗余） |
| brand | VARCHAR(100) | YES | NULL | 品牌 |
| origin | VARCHAR(100) | YES | NULL | 产地 |
| base_unit | VARCHAR(20) | NO | - | 基本单位（件/箱/瓶等） |
| default_price | DECIMAL(18,4) | NO | 0 | 默认销售价格 |
| cost_price | DECIMAL(18,4) | YES | NULL | 成本价 |
| image_url | VARCHAR(500) | YES | NULL | 商品图片URL |
| description | TEXT | YES | NULL | 商品描述 |
| status | SMALLINT | NO | 1 | 状态：1-上架 0-下架 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_product | PRIMARY | id | 主键索引 |
| uk_mst_product_code | UNIQUE | product_code | 商品编码唯一索引 |
| idx_mst_product_category_id | INDEX | category_id | 分类ID索引 |
| idx_mst_product_status | INDEX | status | 状态索引 |
| idx_mst_product_name | INDEX | product_name | 商品名称索引 |

---

### 3.4 mst_product_sku 商品SKU表

**表说明**：存储商品SKU规格信息，一个商品可有多个SKU。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| sku_code | VARCHAR(50) | NO | - | SKU编码，唯一 |
| sku_name | VARCHAR(200) | NO | - | SKU名称 |
| product_id | BIGINT | NO | - | 商品ID |
| product_code | VARCHAR(50) | YES | NULL | 商品编码（冗余） |
| product_name | VARCHAR(200) | YES | NULL | 商品名称（冗余） |
| spec | VARCHAR(200) | YES | NULL | 规格描述（如：500ml/瓶） |
| barcode | VARCHAR(50) | YES | NULL | 条形码 |
| unit | VARCHAR(20) | NO | - | 单位 |
| sale_price | DECIMAL(18,4) | NO | 0 | 销售价格 |
| cost_price | DECIMAL(18,4) | YES | NULL | 成本价 |
| is_default | SMALLINT | NO | 0 | 是否默认SKU：1-是 0-否 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_product_sku | PRIMARY | id | 主键索引 |
| uk_mst_product_sku_code | UNIQUE | sku_code | SKU编码唯一索引 |
| uk_mst_product_sku_barcode | UNIQUE | barcode | 条形码唯一索引（可空） |
| idx_mst_product_sku_product_id | INDEX | product_id | 商品ID索引 |
| idx_mst_product_sku_status | INDEX | status | 状态索引 |

**SKU编码规则**：
- 格式：`{商品编码}-{规格简称}`
- 示例：`P001-500ml`、`P001-1L`

---

### 3.5 mst_supplier 供应商表

**表说明**：存储供应商档案信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| supplier_code | VARCHAR(50) | NO | - | 供应商编码，唯一 |
| supplier_name | VARCHAR(200) | NO | - | 供应商名称 |
| supplier_level | SMALLINT | NO | 3 | 供应商等级：1-战略 2-重点 3-普通 |
| contact | VARCHAR(50) | YES | NULL | 联系人 |
| phone | VARCHAR(20) | YES | NULL | 联系电话 |
| email | VARCHAR(100) | YES | NULL | 邮箱 |
| address | VARCHAR(500) | YES | NULL | 地址 |
| bank_name | VARCHAR(100) | YES | NULL | 开户银行 |
| bank_account | VARCHAR(50) | YES | NULL | 银行账号 |
| tax_no | VARCHAR(50) | YES | NULL | 税号 |
| payment_days | INT | NO | 15 | 账期（天） |
| credit_limit | DECIMAL(18,2) | YES | NULL | 信用额度 |
| status | SMALLINT | NO | 1 | 状态：1-合作中 0-已停用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_supplier | PRIMARY | id | 主键索引 |
| uk_mst_supplier_code | UNIQUE | supplier_code | 供应商编码唯一索引 |
| idx_mst_supplier_level | INDEX | supplier_level | 等级索引 |
| idx_mst_supplier_status | INDEX | status | 状态索引 |
| idx_mst_supplier_name | INDEX | supplier_name | 供应商名称索引 |

**供应商等级枚举**：

| 值 | 名称 | 标准 | 权益 |
|----|------|------|------|
| 1 | 战略供应商 | 年采购额>100万，合作>2年 | 最长账期(60天) |
| 2 | 重点供应商 | 年采购额>50万，合作>1年 | 正常账期(30天) |
| 3 | 普通供应商 | 其他 | 默认账期(15天) |

---

### 3.6 mst_warehouse 仓库表

**表说明**：存储仓库资料信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| warehouse_code | VARCHAR(50) | NO | - | 仓库编码，唯一 |
| warehouse_name | VARCHAR(100) | NO | - | 仓库名称 |
| warehouse_type | SMALLINT | NO | 1 | 仓库类型：1-常温仓 2-冷藏仓 3-冷冻仓 |
| address | VARCHAR(500) | YES | NULL | 仓库地址 |
| province | VARCHAR(50) | YES | NULL | 省份 |
| city | VARCHAR(50) | YES | NULL | 城市 |
| district | VARCHAR(50) | YES | NULL | 区县 |
| manager_id | BIGINT | YES | NULL | 管理员ID（关联sys_user） |
| manager_name | VARCHAR(50) | YES | NULL | 管理员姓名（冗余） |
| manager_phone | VARCHAR(20) | YES | NULL | 管理员电话 |
| capacity | INT | YES | NULL | 库容量（SKU数） |
| area | DECIMAL(10,2) | YES | NULL | 面积（平方米） |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_warehouse | PRIMARY | id | 主键索引 |
| uk_mst_warehouse_code | UNIQUE | warehouse_code | 仓库编码唯一索引 |
| idx_mst_warehouse_type | INDEX | warehouse_type | 类型索引 |
| idx_mst_warehouse_status | INDEX | status | 状态索引 |

**仓库类型枚举**：

| 值 | 说明 | 适用商品 |
|----|------|----------|
| 1 | 常温仓 | 常规快消品 |
| 2 | 冷藏仓 | 乳制品、饮料 |
| 3 | 冷冻仓 | 冷冻食品 |

---

### 3.7 mst_vehicle 车辆表

**表说明**：存储车辆档案信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| vehicle_code | VARCHAR(50) | NO | - | 车辆编码，唯一 |
| plate_number | VARCHAR(20) | NO | - | 车牌号，唯一 |
| vehicle_type | SMALLINT | NO | 1 | 车辆类型：1-厢式货车 2-面包车 3-冷链车 |
| driver_name | VARCHAR(50) | YES | NULL | 司机姓名 |
| driver_phone | VARCHAR(20) | YES | NULL | 司机电话 |
| load_capacity | DECIMAL(10,2) | YES | NULL | 载重（吨） |
| volume_capacity | DECIMAL(10,2) | YES | NULL | 容积（立方米） |
| warehouse_id | BIGINT | YES | NULL | 所属仓库ID |
| warehouse_name | VARCHAR(100) | YES | NULL | 所属仓库名称（冗余） |
| status | SMALLINT | NO | 1 | 状态：1-可用 0-停用 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_mst_vehicle | PRIMARY | id | 主键索引 |
| uk_mst_vehicle_code | UNIQUE | vehicle_code | 车辆编码唯一索引 |
| uk_mst_vehicle_plate | UNIQUE | plate_number | 车牌号唯一索引 |
| idx_mst_vehicle_warehouse_id | INDEX | warehouse_id | 仓库ID索引 |
| idx_mst_vehicle_status | INDEX | status | 状态索引 |

**车辆类型枚举**：

| 值 | 说明 | 适用场景 |
|----|------|----------|
| 1 | 厢式货车 | 大批量配送 |
| 2 | 面包车 | 小批量配送 |
| 3 | 冷链车 | 冷冻/冷藏商品 |

---

## 4. DDL脚本

### 4.1 创建表语句

```sql
-- ============================================
-- 基础资料服务表结构
-- 数据库：xly_erp_basics_db
-- 创建日期：2026-03-30
-- ============================================

-- 1. 组织架构表
CREATE TABLE mst_organization (
    id BIGINT NOT NULL,
    org_code VARCHAR(50) NOT NULL,
    org_name VARCHAR(100) NOT NULL,
    org_type SMALLINT NOT NULL DEFAULT 1,
    parent_id BIGINT,
    parent_path VARCHAR(500),
    level INT NOT NULL DEFAULT 1,
    leader_id BIGINT,
    leader_name VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    sort_order INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_organization PRIMARY KEY (id),
    CONSTRAINT uk_mst_organization_code UNIQUE (org_code)
);

CREATE INDEX idx_mst_organization_parent_id ON mst_organization (parent_id);
CREATE INDEX idx_mst_organization_status ON mst_organization (status);

COMMENT ON TABLE mst_organization IS '组织架构表';
COMMENT ON COLUMN mst_organization.id IS '主键ID';
COMMENT ON COLUMN mst_organization.org_code IS '组织编码';
COMMENT ON COLUMN mst_organization.org_name IS '组织名称';
COMMENT ON COLUMN mst_organization.org_type IS '组织类型：1-公司 2-部门 3-小组';
COMMENT ON COLUMN mst_organization.parent_id IS '父组织ID';
COMMENT ON COLUMN mst_organization.parent_path IS '父级路径';
COMMENT ON COLUMN mst_organization.level IS '层级深度';
COMMENT ON COLUMN mst_organization.leader_id IS '负责人ID';
COMMENT ON COLUMN mst_organization.leader_name IS '负责人姓名';
COMMENT ON COLUMN mst_organization.phone IS '联系电话';
COMMENT ON COLUMN mst_organization.email IS '邮箱';
COMMENT ON COLUMN mst_organization.sort_order IS '排序号';
COMMENT ON COLUMN mst_organization.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_organization.remark IS '备注';

-- 2. 商品分类表
CREATE TABLE mst_product_category (
    id BIGINT NOT NULL,
    category_code VARCHAR(50) NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    parent_id BIGINT,
    parent_path VARCHAR(500),
    level INT NOT NULL DEFAULT 1,
    sort_order INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_product_category PRIMARY KEY (id),
    CONSTRAINT uk_mst_product_category_code UNIQUE (category_code)
);

CREATE INDEX idx_mst_product_category_parent_id ON mst_product_category (parent_id);
CREATE INDEX idx_mst_product_category_status ON mst_product_category (status);

COMMENT ON TABLE mst_product_category IS '商品分类表';
COMMENT ON COLUMN mst_product_category.id IS '主键ID';
COMMENT ON COLUMN mst_product_category.category_code IS '分类编码';
COMMENT ON COLUMN mst_product_category.category_name IS '分类名称';
COMMENT ON COLUMN mst_product_category.parent_id IS '父分类ID';
COMMENT ON COLUMN mst_product_category.parent_path IS '父级路径';
COMMENT ON COLUMN mst_product_category.level IS '层级深度(1-3)';
COMMENT ON COLUMN mst_product_category.sort_order IS '排序号';
COMMENT ON COLUMN mst_product_category.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_product_category.remark IS '备注';

-- 3. 商品主表
CREATE TABLE mst_product (
    id BIGINT NOT NULL,
    product_code VARCHAR(50) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    category_id BIGINT,
    category_name VARCHAR(100),
    brand VARCHAR(100),
    origin VARCHAR(100),
    base_unit VARCHAR(20) NOT NULL,
    default_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4),
    image_url VARCHAR(500),
    description TEXT,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_product PRIMARY KEY (id),
    CONSTRAINT uk_mst_product_code UNIQUE (product_code)
);

CREATE INDEX idx_mst_product_category_id ON mst_product (category_id);
CREATE INDEX idx_mst_product_status ON mst_product (status);
CREATE INDEX idx_mst_product_name ON mst_product (product_name);

COMMENT ON TABLE mst_product IS '商品主表';
COMMENT ON COLUMN mst_product.id IS '主键ID';
COMMENT ON COLUMN mst_product.product_code IS '商品编码';
COMMENT ON COLUMN mst_product.product_name IS '商品名称';
COMMENT ON COLUMN mst_product.category_id IS '分类ID';
COMMENT ON COLUMN mst_product.category_name IS '分类名称';
COMMENT ON COLUMN mst_product.brand IS '品牌';
COMMENT ON COLUMN mst_product.origin IS '产地';
COMMENT ON COLUMN mst_product.base_unit IS '基本单位';
COMMENT ON COLUMN mst_product.default_price IS '默认销售价格';
COMMENT ON COLUMN mst_product.cost_price IS '成本价';
COMMENT ON COLUMN mst_product.image_url IS '商品图片URL';
COMMENT ON COLUMN mst_product.description IS '商品描述';
COMMENT ON COLUMN mst_product.status IS '状态：1-上架 0-下架';
COMMENT ON COLUMN mst_product.remark IS '备注';

-- 4. 商品SKU表
CREATE TABLE mst_product_sku (
    id BIGINT NOT NULL,
    sku_code VARCHAR(50) NOT NULL,
    sku_name VARCHAR(200) NOT NULL,
    product_id BIGINT NOT NULL,
    product_code VARCHAR(50),
    product_name VARCHAR(200),
    spec VARCHAR(200),
    barcode VARCHAR(50),
    unit VARCHAR(20) NOT NULL,
    sale_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4),
    is_default SMALLINT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_product_sku PRIMARY KEY (id),
    CONSTRAINT uk_mst_product_sku_code UNIQUE (sku_code)
);

CREATE UNIQUE INDEX uk_mst_product_sku_barcode ON mst_product_sku (barcode) WHERE barcode IS NOT NULL;
CREATE INDEX idx_mst_product_sku_product_id ON mst_product_sku (product_id);
CREATE INDEX idx_mst_product_sku_status ON mst_product_sku (status);

COMMENT ON TABLE mst_product_sku IS '商品SKU表';
COMMENT ON COLUMN mst_product_sku.id IS '主键ID';
COMMENT ON COLUMN mst_product_sku.sku_code IS 'SKU编码';
COMMENT ON COLUMN mst_product_sku.sku_name IS 'SKU名称';
COMMENT ON COLUMN mst_product_sku.product_id IS '商品ID';
COMMENT ON COLUMN mst_product_sku.product_code IS '商品编码';
COMMENT ON COLUMN mst_product_sku.product_name IS '商品名称';
COMMENT ON COLUMN mst_product_sku.spec IS '规格描述';
COMMENT ON COLUMN mst_product_sku.barcode IS '条形码';
COMMENT ON COLUMN mst_product_sku.unit IS '单位';
COMMENT ON COLUMN mst_product_sku.sale_price IS '销售价格';
COMMENT ON COLUMN mst_product_sku.cost_price IS '成本价';
COMMENT ON COLUMN mst_product_sku.is_default IS '是否默认SKU：1-是 0-否';
COMMENT ON COLUMN mst_product_sku.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_product_sku.remark IS '备注';

-- 5. 供应商表
CREATE TABLE mst_supplier (
    id BIGINT NOT NULL,
    supplier_code VARCHAR(50) NOT NULL,
    supplier_name VARCHAR(200) NOT NULL,
    supplier_level SMALLINT NOT NULL DEFAULT 3,
    contact VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(500),
    bank_name VARCHAR(100),
    bank_account VARCHAR(50),
    tax_no VARCHAR(50),
    payment_days INT NOT NULL DEFAULT 15,
    credit_limit DECIMAL(18,2),
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_supplier PRIMARY KEY (id),
    CONSTRAINT uk_mst_supplier_code UNIQUE (supplier_code)
);

CREATE INDEX idx_mst_supplier_level ON mst_supplier (supplier_level);
CREATE INDEX idx_mst_supplier_status ON mst_supplier (status);
CREATE INDEX idx_mst_supplier_name ON mst_supplier (supplier_name);

COMMENT ON TABLE mst_supplier IS '供应商表';
COMMENT ON COLUMN mst_supplier.id IS '主键ID';
COMMENT ON COLUMN mst_supplier.supplier_code IS '供应商编码';
COMMENT ON COLUMN mst_supplier.supplier_name IS '供应商名称';
COMMENT ON COLUMN mst_supplier.supplier_level IS '供应商等级：1-战略 2-重点 3-普通';
COMMENT ON COLUMN mst_supplier.contact IS '联系人';
COMMENT ON COLUMN mst_supplier.phone IS '联系电话';
COMMENT ON COLUMN mst_supplier.email IS '邮箱';
COMMENT ON COLUMN mst_supplier.address IS '地址';
COMMENT ON COLUMN mst_supplier.bank_name IS '开户银行';
COMMENT ON COLUMN mst_supplier.bank_account IS '银行账号';
COMMENT ON COLUMN mst_supplier.tax_no IS '税号';
COMMENT ON COLUMN mst_supplier.payment_days IS '账期（天）';
COMMENT ON COLUMN mst_supplier.credit_limit IS '信用额度';
COMMENT ON COLUMN mst_supplier.status IS '状态：1-合作中 0-已停用';
COMMENT ON COLUMN mst_supplier.remark IS '备注';

-- 6. 仓库表
CREATE TABLE mst_warehouse (
    id BIGINT NOT NULL,
    warehouse_code VARCHAR(50) NOT NULL,
    warehouse_name VARCHAR(100) NOT NULL,
    warehouse_type SMALLINT NOT NULL DEFAULT 1,
    address VARCHAR(500),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    manager_id BIGINT,
    manager_name VARCHAR(50),
    manager_phone VARCHAR(20),
    capacity INT,
    area DECIMAL(10,2),
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_warehouse PRIMARY KEY (id),
    CONSTRAINT uk_mst_warehouse_code UNIQUE (warehouse_code)
);

CREATE INDEX idx_mst_warehouse_type ON mst_warehouse (warehouse_type);
CREATE INDEX idx_mst_warehouse_status ON mst_warehouse (status);

COMMENT ON TABLE mst_warehouse IS '仓库表';
COMMENT ON COLUMN mst_warehouse.id IS '主键ID';
COMMENT ON COLUMN mst_warehouse.warehouse_code IS '仓库编码';
COMMENT ON COLUMN mst_warehouse.warehouse_name IS '仓库名称';
COMMENT ON COLUMN mst_warehouse.warehouse_type IS '仓库类型：1-常温仓 2-冷藏仓 3-冷冻仓';
COMMENT ON COLUMN mst_warehouse.address IS '仓库地址';
COMMENT ON COLUMN mst_warehouse.province IS '省份';
COMMENT ON COLUMN mst_warehouse.city IS '城市';
COMMENT ON COLUMN mst_warehouse.district IS '区县';
COMMENT ON COLUMN mst_warehouse.manager_id IS '管理员ID';
COMMENT ON COLUMN mst_warehouse.manager_name IS '管理员姓名';
COMMENT ON COLUMN mst_warehouse.manager_phone IS '管理员电话';
COMMENT ON COLUMN mst_warehouse.capacity IS '库容量（SKU数）';
COMMENT ON COLUMN mst_warehouse.area IS '面积（平方米）';
COMMENT ON COLUMN mst_warehouse.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN mst_warehouse.remark IS '备注';

-- 7. 车辆表
CREATE TABLE mst_vehicle (
    id BIGINT NOT NULL,
    vehicle_code VARCHAR(50) NOT NULL,
    plate_number VARCHAR(20) NOT NULL,
    vehicle_type SMALLINT NOT NULL DEFAULT 1,
    driver_name VARCHAR(50),
    driver_phone VARCHAR(20),
    load_capacity DECIMAL(10,2),
    volume_capacity DECIMAL(10,2),
    warehouse_id BIGINT,
    warehouse_name VARCHAR(100),
    status SMALLINT NOT NULL DEFAULT 1,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_mst_vehicle PRIMARY KEY (id),
    CONSTRAINT uk_mst_vehicle_code UNIQUE (vehicle_code),
    CONSTRAINT uk_mst_vehicle_plate UNIQUE (plate_number)
);

CREATE INDEX idx_mst_vehicle_warehouse_id ON mst_vehicle (warehouse_id);
CREATE INDEX idx_mst_vehicle_status ON mst_vehicle (status);

COMMENT ON TABLE mst_vehicle IS '车辆表';
COMMENT ON COLUMN mst_vehicle.id IS '主键ID';
COMMENT ON COLUMN mst_vehicle.vehicle_code IS '车辆编码';
COMMENT ON COLUMN mst_vehicle.plate_number IS '车牌号';
COMMENT ON COLUMN mst_vehicle.vehicle_type IS '车辆类型：1-厢式货车 2-面包车 3-冷链车';
COMMENT ON COLUMN mst_vehicle.driver_name IS '司机姓名';
COMMENT ON COLUMN mst_vehicle.driver_phone IS '司机电话';
COMMENT ON COLUMN mst_vehicle.load_capacity IS '载重（吨）';
COMMENT ON COLUMN mst_vehicle.volume_capacity IS '容积（立方米）';
COMMENT ON COLUMN mst_vehicle.warehouse_id IS '所属仓库ID';
COMMENT ON COLUMN mst_vehicle.warehouse_name IS '所属仓库名称';
COMMENT ON COLUMN mst_vehicle.status IS '状态：1-可用 0-停用';
COMMENT ON COLUMN mst_vehicle.remark IS '备注';
```

---

## 5. 初始数据

### 5.1 初始组织

```sql
-- 初始化组织数据
INSERT INTO mst_organization (id, org_code, org_name, org_type, parent_id, parent_path, level, sort_order, status, created_at, is_deleted, version) VALUES
(1, 'ORG001', 'XX供应链有限公司', 1, NULL, '/', 1, 1, 1, CURRENT_TIMESTAMP, 0, 0),
(2, 'ORG002', '销售部', 2, 1, '/1/', 2, 1, 1, CURRENT_TIMESTAMP, 0, 0),
(3, 'ORG003', '仓储部', 2, 1, '/1/', 2, 2, 1, CURRENT_TIMESTAMP, 0, 0),
(4, 'ORG004', '财务部', 2, 1, '/1/', 2, 3, 1, CURRENT_TIMESTAMP, 0, 0),
(5, 'ORG005', '采购部', 2, 1, '/1/', 2, 4, 1, CURRENT_TIMESTAMP, 0, 0);
```

### 5.2 初始商品分类

```sql
-- 初始化商品分类数据
INSERT INTO mst_product_category (id, category_code, category_name, parent_id, parent_path, level, sort_order, status, created_at, is_deleted, version) VALUES
(1, 'CAT001', '饮料', NULL, '/', 1, 1, 1, CURRENT_TIMESTAMP, 0, 0),
(2, 'CAT002', '碳酸饮料', 1, '/1/', 2, 1, 1, CURRENT_TIMESTAMP, 0, 0),
(3, 'CAT003', '果汁饮料', 1, '/1/', 2, 2, 1, CURRENT_TIMESTAMP, 0, 0),
(4, 'CAT004', '休闲食品', NULL, '/', 1, 2, 1, CURRENT_TIMESTAMP, 0, 0),
(5, 'CAT005', '膨化食品', 4, '/4/', 2, 1, 1, CURRENT_TIMESTAMP, 0, 0);
```

### 5.3 初始仓库

```sql
-- 初始化仓库数据
INSERT INTO mst_warehouse (id, warehouse_code, warehouse_name, warehouse_type, address, status, created_at, is_deleted, version) VALUES
(1, 'WH001', '主仓库', 1, '上海市浦东新区XX路XX号', 1, CURRENT_TIMESTAMP, 0, 0),
(2, 'WH002', '冷藏仓', 2, '上海市浦东新区XX路XX号', 1, CURRENT_TIMESTAMP, 0, 0);
```

---

## 6. 实体类定义

### 6.1 OrganizationEntity

```java
package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 组织架构实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_organization")
public class OrganizationEntity extends BaseEntity {

    /** 组织编码 */
    private String orgCode;

    /** 组织名称 */
    private String orgName;

    /** 组织类型：1-公司 2-部门 3-小组 */
    private Integer orgType;

    /** 父组织ID */
    private Long parentId;

    /** 父级路径 */
    private String parentPath;

    /** 层级深度 */
    private Integer level;

    /** 负责人ID */
    private Long leaderId;

    /** 负责人姓名 */
    private String leaderName;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 排序号 */
    private Integer sortOrder;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 备注 */
    private String remark;
}
```

### 6.2 ProductEntity

```java
package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_product")
public class ProductEntity extends BaseEntity {

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 分类ID */
    private Long categoryId;

    /** 分类名称 */
    private String categoryName;

    /** 品牌 */
    private String brand;

    /** 产地 */
    private String origin;

    /** 基本单位 */
    private String baseUnit;

    /** 默认销售价格 */
    private BigDecimal defaultPrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 商品图片URL */
    private String imageUrl;

    /** 商品描述 */
    private String description;

    /** 状态：1-上架 0-下架 */
    private Integer status;

    /** 备注 */
    private String remark;
}
```

### 6.3 ProductSkuEntity

```java
package com.fmc.erp.basics.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品SKU实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mst_product_sku")
public class ProductSkuEntity extends BaseEntity {

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 商品ID */
    private Long productId;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 规格描述 */
    private String spec;

    /** 条形码 */
    private String barcode;

    /** 单位 */
    private String unit;

    /** 销售价格 */
    private BigDecimal salePrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 是否默认SKU：1-是 0-否 */
    private Integer isDefault;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 备注 */
    private String remark;
}
```

---

## 7. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
