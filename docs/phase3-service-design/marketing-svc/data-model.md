# Marketing Service - 数据模型设计

> 营销服务数据库表结构详细设计文档

---

## 一、数据库概述

### 1.1 数据库信息

| 属性 | 值 |
|------|-----|
| 数据库名称 | xly_erp_marketing_db |
| 数据库类型 | PostgreSQL 15+ |
| 字符集 | UTF-8 |
| 排序规则 | zh_CN.UTF-8 |
| Schema | public (生产) / dev (开发) |

### 1.2 表清单

| 序号 | 表名 | 说明 | 预估数据量 |
|------|------|------|------------|
| 1 | mkt_promotion | 促销方案表 | 1万/年 |
| 2 | mkt_coupon | 优惠券模板表 | 5000/年 |
| 3 | mkt_coupon_record | 优惠券发放记录表 | 100万/年 |
| 4 | mkt_activity | 营销活动表 | 2000/年 |

---

## 二、表关系图

```
┌─────────────────────────────────────────────────────────────────────────────────────┐
│                              xly_erp_marketing_db                                    │
│                                                                                     │
│  ┌─────────────────┐         ┌─────────────────┐                                   │
│  │  mkt_activity   │         │ mkt_promotion   │                                   │
│  ├─────────────────┤         ├─────────────────┤                                   │
│  │ id (PK)         │◄────────│ activity_id(FK) │                                   │
│  │ activity_no     │    1:N  │ id (PK)         │                                   │
│  │ activity_name   │         │ promotion_no    │                                   │
│  │ activity_type   │         │ promotion_type  │                                   │
│  │ start_time      │         │ rule_config     │                                   │
│  │ end_time        │         │ start_time      │                                   │
│  │ status          │         │ end_time        │                                   │
│  │ ...             │         │ status          │                                   │
│  └─────────────────┘         │ ...             │                                   │
│                              └────────┬────────┘                                   │
│                                       │                                            │
│                                       │ 1:N                                        │
│                                       ▼                                            │
│                              ┌─────────────────┐         ┌─────────────────┐       │
│                              │   mkt_coupon    │─────────▶mkt_coupon_record│       │
│                              ├─────────────────┤   1:N   ├─────────────────┤       │
│                              │ id (PK)         │         │ id (PK)         │       │
│                              │ coupon_no       │         │ coupon_id (FK)  │       │
│                              │ promotion_id(FK)│         │ coupon_no       │       │
│                              │ coupon_type     │         │ customer_id     │       │
│                              │ discount_value  │         │ status          │       │
│                              │ total_quantity  │         │ used_at         │       │
│                              │ status          │         │ order_no        │       │
│                              │ ...             │         │ ...             │       │
│                              └─────────────────┘         └─────────────────┘       │
│                                                                                     │
└─────────────────────────────────────────────────────────────────────────────────────┘

关联关系说明:
├── mkt_activity 1:N mkt_promotion   (一个活动可包含多个促销方案)
├── mkt_promotion 1:N mkt_coupon     (一个促销可关联多个优惠券模板)
└── mkt_coupon 1:N mkt_coupon_record (一个优惠券模板可发放多张优惠券)
```

---

## 三、表结构详细设计

### 3.1 促销方案表 (mkt_promotion)

#### 3.1.1 表说明

存储促销方案的基本信息和规则配置，支持特价、满减、满赠三种促销类型。

#### 3.1.2 字段定义

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NOT NULL | - | 主键，Snowflake ID |
| promotion_no | VARCHAR(32) | NOT NULL | - | 促销编号，唯一 |
| promotion_name | VARCHAR(100) | NOT NULL | - | 促销名称 |
| promotion_type | VARCHAR(20) | NOT NULL | - | 促销类型：SPECIAL_PRICE/FULL_REDUCTION/FULL_GIFT |
| activity_id | BIGINT | NULL | - | 关联活动ID |
| description | VARCHAR(500) | NULL | - | 促销描述 |
| rule_config | JSONB | NOT NULL | - | 促销规则配置（JSON格式） |
| start_time | TIMESTAMP | NOT NULL | - | 生效开始时间 |
| end_time | TIMESTAMP | NOT NULL | - | 生效结束时间 |
| status | VARCHAR(20) | NOT NULL | 'DRAFT' | 状态：DRAFT/PENDING/APPROVED/ACTIVE/SUSPENDED/FINISHED/REJECTED |
| applicable_scope | VARCHAR(20) | NOT NULL | 'ALL' | 适用范围：ALL/CUSTOMER_LEVEL/PRODUCT/CUSTOMER |
| customer_level_ids | JSONB | NULL | - | 适用客户等级ID列表 |
| warehouse_ids | JSONB | NULL | - | 适用仓库ID列表 |
| product_ids | JSONB | NULL | - | 适用商品ID列表（空表示全部商品） |
| customer_ids | JSONB | NULL | - | 指定客户ID列表 |
| priority | INTEGER | NOT NULL | 100 | 优先级（数值越小优先级越高） |
| max_usage_count | INTEGER | NULL | - | 最大使用次数限制（空表示不限制） |
| used_count | INTEGER | NOT NULL | 0 | 已使用次数 |
| approved_at | TIMESTAMP | NULL | - | 审批通过时间 |
| approved_by | BIGINT | NULL | - | 审批人ID |
| created_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | - | 创建人ID |
| updated_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | - | 更新人ID |
| is_deleted | SMALLINT | NOT NULL | 0 | 删除标记：0-未删除，1-已删除 |
| version | BIGINT | NOT NULL | 0 | 乐观锁版本号 |
| remark | VARCHAR(500) | NULL | - | 备注 |

#### 3.1.3 索引设计

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_promotion | PRIMARY KEY | id | 主键索引 |
| uk_promotion_no | UNIQUE | promotion_no | 促销编号唯一索引 |
| idx_promotion_status | BTREE | status | 状态查询索引 |
| idx_promotion_time | BTREE | start_time, end_time | 时间范围查询索引 |
| idx_promotion_activity | BTREE | activity_id | 活动关联索引 |
| idx_promotion_type | BTREE | promotion_type, status | 类型和状态组合索引 |

#### 3.1.4 rule_config JSONB 结构定义

**特价促销 (SPECIAL_PRICE)**

```json
{
  "productPrices": [
    {
      "productId": 1001,
      "productCode": "P001",
      "productName": "可口可乐500ml",
      "originalPrice": 3.00,
      "specialPrice": 2.50,
      "limitQuantity": 10,
      "unit": "瓶"
    }
  ],
  "memberDiscount": true,
  "stackable": true
}
```

**满减促销 (FULL_REDUCTION)**

```json
{
  "rules": [
    {
      "threshold": 100.00,
      "reduction": 10.00,
      "description": "满100减10"
    },
    {
      "threshold": 200.00,
      "reduction": 25.00,
      "description": "满200减25"
    }
  ],
  "calculationBasis": "ORDER_AMOUNT",
  "maxReduction": 100.00,
  "stackable": true
}
```

**满赠促销 (FULL_GIFT)**

```json
{
  "rules": [
    {
      "threshold": 500.00,
      "giftProducts": [
        {
          "productId": 2001,
          "productCode": "G001",
          "productName": "赠品A",
          "quantity": 1
        }
      ]
    }
  ],
  "calculationBasis": "ORDER_AMOUNT",
  "giftFromInventory": true,
  "stackable": false
}
```

**rule_config 字段说明：**

| 字段路径 | 类型 | 说明 |
|----------|------|------|
| productPrices | Array | 特价商品列表（特价促销专用） |
| productPrices[].productId | Long | 商品ID |
| productPrices[].specialPrice | Decimal | 特价金额 |
| productPrices[].limitQuantity | Integer | 限购数量 |
| rules | Array | 满减/满赠规则列表 |
| rules[].threshold | Decimal | 门槛金额 |
| rules[].reduction | Decimal | 减免金额（满减专用） |
| rules[].giftProducts | Array | 赠品列表（满赠专用） |
| calculationBasis | String | 计算依据：ORDER_AMOUNT/PRODUCT_AMOUNT |
| memberDiscount | Boolean | 是否叠加会员折扣 |
| stackable | Boolean | 是否可与其他优惠叠加 |

---

### 3.2 优惠券模板表 (mkt_coupon)

#### 3.2.1 表说明

存储优惠券模板的基本信息和发放规则，优惠券从模板生成实际发放记录。

#### 3.2.2 字段定义

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NOT NULL | - | 主键，Snowflake ID |
| coupon_no | VARCHAR(32) | NOT NULL | - | 优惠券模板编号，唯一 |
| coupon_name | VARCHAR(100) | NOT NULL | - | 优惠券名称 |
| coupon_type | VARCHAR(20) | NOT NULL | - | 优惠券类型：FULL_REDUCTION/DISCOUNT/CASH/GIFT |
| promotion_id | BIGINT | NULL | - | 关联促销ID |
| activity_id | BIGINT | NULL | - | 关联活动ID |
| description | VARCHAR(500) | NULL | - | 优惠券描述 |
| discount_value | DECIMAL(10,2) | NOT NULL | - | 优惠值（金额/折扣率） |
| min_order_amount | DECIMAL(10,2) | NULL | - | 最低订单金额门槛 |
| max_discount_amount | DECIMAL(10,2) | NULL | - | 最大优惠金额（折扣券专用） |
| valid_type | VARCHAR(20) | NOT NULL | - | 有效期类型：FIXED_DATE/RELATIVE_DAYS |
| valid_start_date | DATE | NULL | - | 固定有效期-开始日期 |
| valid_end_date | DATE | NULL | - | 固定有效期-结束日期 |
| valid_days | INTEGER | NULL | - | 相对有效期-天数 |
| total_quantity | INTEGER | NOT NULL | - | 发放总数量 |
| issued_quantity | INTEGER | NOT NULL | 0 | 已发放数量 |
| used_quantity | INTEGER | NOT NULL | 0 | 已使用数量 |
| per_limit | INTEGER | NOT NULL | 1 | 每人限领数量 |
| apply_scope | VARCHAR(20) | NOT NULL | 'ALL' | 适用范围：ALL/PRODUCT/CATEGORY |
| apply_product_ids | JSONB | NULL | - | 适用商品ID列表 |
| apply_category_ids | JSONB | NULL | - | 适用分类ID列表 |
| customer_scope | VARCHAR(20) | NOT NULL | 'ALL' | 客户范围：ALL/LEVEL/SPECIFIC |
| customer_level_ids | JSONB | NULL | - | 适用客户等级ID列表 |
| customer_ids | JSONB | NULL | - | 指定客户ID列表 |
| status | VARCHAR(20) | NOT NULL | 'DRAFT' | 状态：DRAFT/PENDING/APPROVED/RELEASING/ISSUED/EXHAUSTED/REJECTED |
| issue_start_time | TIMESTAMP | NULL | - | 发放开始时间 |
| issue_end_time | TIMESTAMP | NULL | - | 发放结束时间 |
| approved_at | TIMESTAMP | NULL | - | 审批通过时间 |
| approved_by | BIGINT | NULL | - | 审批人ID |
| created_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | - | 创建人ID |
| updated_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | - | 更新人ID |
| is_deleted | SMALLINT | NOT NULL | 0 | 删除标记：0-未删除，1-已删除 |
| version | BIGINT | NOT NULL | 0 | 乐观锁版本号 |
| remark | VARCHAR(500) | NULL | - | 备注 |

#### 3.2.3 索引设计

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_coupon | PRIMARY KEY | id | 主键索引 |
| uk_coupon_no | UNIQUE | coupon_no | 优惠券编号唯一索引 |
| idx_coupon_status | BTREE | status | 状态查询索引 |
| idx_coupon_type | BTREE | coupon_type, status | 类型和状态组合索引 |
| idx_coupon_promotion | BTREE | promotion_id | 促销关联索引 |
| idx_coupon_activity | BTREE | activity_id | 活动关联索引 |
| idx_coupon_issue_time | BTREE | issue_start_time, issue_end_time | 发放时间范围索引 |

#### 3.2.4 优惠券类型说明

| 类型 | 编码 | discount_value 含义 | 说明 |
|------|------|---------------------|------|
| 满减券 | FULL_REDUCTION | 减免金额 | 满足min_order_amount时减免指定金额 |
| 折扣券 | DISCOUNT | 折扣率(0.1-0.99) | 按折扣率计算折扣金额，不超过max_discount_amount |
| 立减券 | CASH | 减免金额 | 无门槛直接减免指定金额 |
| 赠品券 | GIFT | - | 兑换指定赠品，赠品信息存储在apply_product_ids |

---

### 3.3 优惠券发放记录表 (mkt_coupon_record)

#### 3.3.1 表说明

存储优惠券的实际发放记录，每张发放的优惠券对应一条记录。

#### 3.3.2 字段定义

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NOT NULL | - | 主键，Snowflake ID |
| coupon_no | VARCHAR(32) | NOT NULL | - | 优惠券唯一编号 |
| coupon_id | BIGINT | NOT NULL | - | 优惠券模板ID |
| customer_id | BIGINT | NOT NULL | - | 领取客户ID |
| customer_name | VARCHAR(100) | NULL | - | 客户名称（冗余存储） |
| status | VARCHAR(20) | NOT NULL | 'ISSUED' | 状态：ISSUED/USED/EXPIRED |
| discount_value | DECIMAL(10,2) | NOT NULL | - | 优惠值（从模板复制） |
| min_order_amount | DECIMAL(10,2) | NULL | - | 最低订单金额门槛（从模板复制） |
| max_discount_amount | DECIMAL(10,2) | NULL | - | 最大优惠金额（从模板复制） |
| valid_start_time | TIMESTAMP | NOT NULL | - | 有效期开始时间 |
| valid_end_time | TIMESTAMP | NOT NULL | - | 有效期结束时间 |
| issued_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 发放时间 |
| issued_by | BIGINT | NULL | - | 发放人ID（系统发放为空） |
| issue_type | VARCHAR(20) | NOT NULL | 'SYSTEM' | 发放方式：SYSTEM/MANUAL/ACTIVITY |
| activity_id | BIGINT | NULL | - | 来源活动ID |
| used_at | TIMESTAMP | NULL | - | 使用时间 |
| used_by | BIGINT | NULL | - | 使用人ID |
| order_no | VARCHAR(32) | NULL | - | 使用的订单编号 |
| order_amount | DECIMAL(10,2) | NULL | - | 使用时的订单金额 |
| discount_amount | DECIMAL(10,2) | NULL | - | 实际优惠金额 |
| created_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 更新时间 |
| is_deleted | SMALLINT | NOT NULL | 0 | 删除标记：0-未删除，1-已删除 |
| version | BIGINT | NOT NULL | 0 | 乐观锁版本号 |

#### 3.3.3 索引设计

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_coupon_record | PRIMARY KEY | id | 主键索引 |
| uk_coupon_record_no | UNIQUE | coupon_no | 优惠券编号唯一索引 |
| idx_coupon_record_coupon | BTREE | coupon_id | 优惠券模板关联索引 |
| idx_coupon_record_customer | BTREE | customer_id, status | 客户和状态组合索引 |
| idx_coupon_record_status | BTREE | status, valid_end_time | 状态和有效期索引（过期处理用） |
| idx_coupon_record_used | BTREE | order_no | 订单使用索引 |

#### 3.3.4 发放方式说明

| 发放方式 | 编码 | 说明 |
|----------|------|------|
| 系统自动发放 | SYSTEM | 根据规则自动发放给符合条件的客户 |
| 手动发放 | MANUAL | 管理员手动发放给指定客户 |
| 活动发放 | ACTIVITY | 客户参与活动自动获得 |

---

### 3.4 营销活动表 (mkt_activity)

#### 3.4.1 表说明

存储营销活动的基本信息和配置，活动可以关联促销方案和优惠券资源。

#### 3.4.2 字段定义

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NOT NULL | - | 主键，Snowflake ID |
| activity_no | VARCHAR(32) | NOT NULL | - | 活动编号，唯一 |
| activity_name | VARCHAR(100) | NOT NULL | - | 活动名称 |
| activity_type | VARCHAR(20) | NOT NULL | - | 活动类型：PROMOTION/COUPON/COMBINED |
| description | VARCHAR(500) | NULL | - | 活动描述 |
| start_time | TIMESTAMP | NOT NULL | - | 活动开始时间 |
| end_time | TIMESTAMP | NOT NULL | - | 活动结束时间 |
| status | VARCHAR(20) | NOT NULL | 'DRAFT' | 状态：DRAFT/PENDING/APPROVED/EXECUTING/SUSPENDED/FINISHED/REJECTED |
| budget | DECIMAL(12,2) | NULL | - | 活动预算 |
| used_budget | DECIMAL(12,2) | NOT NULL | 0 | 已使用预算 |
| target_customer_scope | VARCHAR(20) | NOT NULL | 'ALL' | 目标客户范围：ALL/LEVEL/AREA/NEW/OLD |
| target_customer_level_ids | JSONB | NULL | - | 目标客户等级ID列表 |
| target_area_ids | JSONB | NULL | - | 目标区域ID列表 |
| promotion_ids | JSONB | NULL | - | 关联促销ID列表 |
| coupon_ids | JSONB | NULL | - | 关联优惠券模板ID列表 |
| kpi_target | JSONB | NULL | - | KPI目标配置 |
| kpi_actual | JSONB | NULL | - | KPI实际数据 |
| approved_at | TIMESTAMP | NULL | - | 审批通过时间 |
| approved_by | BIGINT | NULL | - | 审批人ID |
| created_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | - | 创建人ID |
| updated_at | TIMESTAMP | NOT NULL | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | - | 更新人ID |
| is_deleted | SMALLINT | NOT NULL | 0 | 删除标记：0-未删除，1-已删除 |
| version | BIGINT | NOT NULL | 0 | 乐观锁版本号 |
| remark | VARCHAR(500) | NULL | - | 备注 |

#### 3.4.3 索引设计

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_activity | PRIMARY KEY | id | 主键索引 |
| uk_activity_no | UNIQUE | activity_no | 活动编号唯一索引 |
| idx_activity_status | BTREE | status | 状态查询索引 |
| idx_activity_time | BTREE | start_time, end_time | 时间范围查询索引 |
| idx_activity_type | BTREE | activity_type, status | 类型和状态组合索引 |

#### 3.4.4 活动类型说明

| 类型 | 编码 | 说明 |
|------|------|------|
| 促销活动 | PROMOTION | 仅包含促销方案的活动 |
| 优惠券活动 | COUPON | 仅包含优惠券发放的活动 |
| 组合活动 | COMBINED | 同时包含促销和优惠券的活动 |

#### 3.4.5 KPI配置结构

```json
{
  "kpiTarget": {
    "salesAmount": 100000.00,
    "orderCount": 500,
    "newCustomerCount": 100,
    "couponUsedCount": 300
  },
  "kpiActual": {
    "salesAmount": 85000.00,
    "orderCount": 420,
    "newCustomerCount": 85,
    "couponUsedCount": 280
  }
}
```

---

## 四、DDL 脚本

### 4.1 创建数据库

```sql
-- 创建营销数据库
CREATE DATABASE xly_erp_marketing_db
    WITH
    ENCODING = 'UTF8'
    LC_COLLATE = 'zh_CN.UTF-8'
    LC_CTYPE = 'zh_CN.UTF-8'
    TEMPLATE = template0;

-- 创建开发环境Schema
CREATE SCHEMA IF NOT EXISTS dev;
```

### 4.2 促销方案表 DDL

```sql
-- 促销方案表
CREATE TABLE mkt_promotion (
    id BIGINT NOT NULL,
    promotion_no VARCHAR(32) NOT NULL,
    promotion_name VARCHAR(100) NOT NULL,
    promotion_type VARCHAR(20) NOT NULL,
    activity_id BIGINT,
    description VARCHAR(500),
    rule_config JSONB NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    applicable_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    customer_level_ids JSONB,
    warehouse_ids JSONB,
    product_ids JSONB,
    customer_ids JSONB,
    priority INTEGER NOT NULL DEFAULT 100,
    max_usage_count INTEGER,
    used_count INTEGER NOT NULL DEFAULT 0,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),

    CONSTRAINT pk_promotion PRIMARY KEY (id),
    CONSTRAINT uk_promotion_no UNIQUE (promotion_no),
    CONSTRAINT chk_promotion_type CHECK (promotion_type IN ('SPECIAL_PRICE', 'FULL_REDUCTION', 'FULL_GIFT')),
    CONSTRAINT chk_promotion_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'ACTIVE', 'SUSPENDED', 'FINISHED', 'REJECTED')),
    CONSTRAINT chk_promotion_time CHECK (start_time < end_time)
);

-- 创建索引
CREATE INDEX idx_promotion_status ON mkt_promotion (status);
CREATE INDEX idx_promotion_time ON mkt_promotion (start_time, end_time);
CREATE INDEX idx_promotion_activity ON mkt_promotion (activity_id);
CREATE INDEX idx_promotion_type ON mkt_promotion (promotion_type, status);

-- 添加注释
COMMENT ON TABLE mkt_promotion IS '促销方案表';
COMMENT ON COLUMN mkt_promotion.id IS '主键ID';
COMMENT ON COLUMN mkt_promotion.promotion_no IS '促销编号';
COMMENT ON COLUMN mkt_promotion.promotion_name IS '促销名称';
COMMENT ON COLUMN mkt_promotion.promotion_type IS '促销类型：SPECIAL_PRICE-特价,FULL_REDUCTION-满减,FULL_GIFT-满赠';
COMMENT ON COLUMN mkt_promotion.activity_id IS '关联活动ID';
COMMENT ON COLUMN mkt_promotion.rule_config IS '促销规则配置(JSON格式)';
COMMENT ON COLUMN mkt_promotion.status IS '状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,ACTIVE-生效中,SUSPENDED-已暂停,FINISHED-已结束,REJECTED-已驳回';
```

### 4.3 优惠券模板表 DDL

```sql
-- 优惠券模板表
CREATE TABLE mkt_coupon (
    id BIGINT NOT NULL,
    coupon_no VARCHAR(32) NOT NULL,
    coupon_name VARCHAR(100) NOT NULL,
    coupon_type VARCHAR(20) NOT NULL,
    promotion_id BIGINT,
    activity_id BIGINT,
    description VARCHAR(500),
    discount_value DECIMAL(10,2) NOT NULL,
    min_order_amount DECIMAL(10,2),
    max_discount_amount DECIMAL(10,2),
    valid_type VARCHAR(20) NOT NULL,
    valid_start_date DATE,
    valid_end_date DATE,
    valid_days INTEGER,
    total_quantity INTEGER NOT NULL,
    issued_quantity INTEGER NOT NULL DEFAULT 0,
    used_quantity INTEGER NOT NULL DEFAULT 0,
    per_limit INTEGER NOT NULL DEFAULT 1,
    apply_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    apply_product_ids JSONB,
    apply_category_ids JSONB,
    customer_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    customer_level_ids JSONB,
    customer_ids JSONB,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    issue_start_time TIMESTAMP,
    issue_end_time TIMESTAMP,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),

    CONSTRAINT pk_coupon PRIMARY KEY (id),
    CONSTRAINT uk_coupon_no UNIQUE (coupon_no),
    CONSTRAINT chk_coupon_type CHECK (coupon_type IN ('FULL_REDUCTION', 'DISCOUNT', 'CASH', 'GIFT')),
    CONSTRAINT chk_coupon_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'RELEASING', 'ISSUED', 'EXHAUSTED', 'REJECTED')),
    CONSTRAINT chk_coupon_valid_type CHECK (valid_type IN ('FIXED_DATE', 'RELATIVE_DAYS'))
);

-- 创建索引
CREATE INDEX idx_coupon_status ON mkt_coupon (status);
CREATE INDEX idx_coupon_type ON mkt_coupon (coupon_type, status);
CREATE INDEX idx_coupon_promotion ON mkt_coupon (promotion_id);
CREATE INDEX idx_coupon_activity ON mkt_coupon (activity_id);
CREATE INDEX idx_coupon_issue_time ON mkt_coupon (issue_start_time, issue_end_time);

-- 添加注释
COMMENT ON TABLE mkt_coupon IS '优惠券模板表';
COMMENT ON COLUMN mkt_coupon.id IS '主键ID';
COMMENT ON COLUMN mkt_coupon.coupon_no IS '优惠券模板编号';
COMMENT ON COLUMN mkt_coupon.coupon_type IS '优惠券类型：FULL_REDUCTION-满减券,DISCOUNT-折扣券,CASH-立减券,GIFT-赠品券';
COMMENT ON COLUMN mkt_coupon.discount_value IS '优惠值：满减券/立减券为金额，折扣券为折扣率';
COMMENT ON COLUMN mkt_coupon.valid_type IS '有效期类型：FIXED_DATE-固定日期,RELATIVE_DAYS-相对天数';
```

### 4.4 优惠券发放记录表 DDL

```sql
-- 优惠券发放记录表
CREATE TABLE mkt_coupon_record (
    id BIGINT NOT NULL,
    coupon_no VARCHAR(32) NOT NULL,
    coupon_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(100),
    status VARCHAR(20) NOT NULL DEFAULT 'ISSUED',
    discount_value DECIMAL(10,2) NOT NULL,
    min_order_amount DECIMAL(10,2),
    max_discount_amount DECIMAL(10,2),
    valid_start_time TIMESTAMP NOT NULL,
    valid_end_time TIMESTAMP NOT NULL,
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    issued_by BIGINT,
    issue_type VARCHAR(20) NOT NULL DEFAULT 'SYSTEM',
    activity_id BIGINT,
    used_at TIMESTAMP,
    used_by BIGINT,
    order_no VARCHAR(32),
    order_amount DECIMAL(10,2),
    discount_amount DECIMAL(10,2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT pk_coupon_record PRIMARY KEY (id),
    CONSTRAINT uk_coupon_record_no UNIQUE (coupon_no),
    CONSTRAINT chk_coupon_record_status CHECK (status IN ('ISSUED', 'USED', 'EXPIRED')),
    CONSTRAINT chk_coupon_record_issue_type CHECK (issue_type IN ('SYSTEM', 'MANUAL', 'ACTIVITY'))
);

-- 创建索引
CREATE INDEX idx_coupon_record_coupon ON mkt_coupon_record (coupon_id);
CREATE INDEX idx_coupon_record_customer ON mkt_coupon_record (customer_id, status);
CREATE INDEX idx_coupon_record_status ON mkt_coupon_record (status, valid_end_time);
CREATE INDEX idx_coupon_record_used ON mkt_coupon_record (order_no);

-- 添加注释
COMMENT ON TABLE mkt_coupon_record IS '优惠券发放记录表';
COMMENT ON COLUMN mkt_coupon_record.id IS '主键ID';
COMMENT ON COLUMN mkt_coupon_record.coupon_no IS '优惠券唯一编号';
COMMENT ON COLUMN mkt_coupon_record.status IS '状态：ISSUED-已发放,USED-已使用,EXPIRED-已过期';
COMMENT ON COLUMN mkt_coupon_record.issue_type IS '发放方式：SYSTEM-系统自动,MANUAL-手动,ACTIVITY-活动发放';
```

### 4.5 营销活动表 DDL

```sql
-- 营销活动表
CREATE TABLE mkt_activity (
    id BIGINT NOT NULL,
    activity_no VARCHAR(32) NOT NULL,
    activity_name VARCHAR(100) NOT NULL,
    activity_type VARCHAR(20) NOT NULL,
    description VARCHAR(500),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    budget DECIMAL(12,2),
    used_budget DECIMAL(12,2) NOT NULL DEFAULT 0,
    target_customer_scope VARCHAR(20) NOT NULL DEFAULT 'ALL',
    target_customer_level_ids JSONB,
    target_area_ids JSONB,
    promotion_ids JSONB,
    coupon_ids JSONB,
    kpi_target JSONB,
    kpi_actual JSONB,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),

    CONSTRAINT pk_activity PRIMARY KEY (id),
    CONSTRAINT uk_activity_no UNIQUE (activity_no),
    CONSTRAINT chk_activity_type CHECK (activity_type IN ('PROMOTION', 'COUPON', 'COMBINED')),
    CONSTRAINT chk_activity_status CHECK (status IN ('DRAFT', 'PENDING', 'APPROVED', 'EXECUTING', 'SUSPENDED', 'FINISHED', 'REJECTED')),
    CONSTRAINT chk_activity_time CHECK (start_time < end_time)
);

-- 创建索引
CREATE INDEX idx_activity_status ON mkt_activity (status);
CREATE INDEX idx_activity_time ON mkt_activity (start_time, end_time);
CREATE INDEX idx_activity_type ON mkt_activity (activity_type, status);

-- 添加注释
COMMENT ON TABLE mkt_activity IS '营销活动表';
COMMENT ON COLUMN mkt_activity.id IS '主键ID';
COMMENT ON COLUMN mkt_activity.activity_no IS '活动编号';
COMMENT ON COLUMN mkt_activity.activity_type IS '活动类型：PROMOTION-促销活动,COUPON-优惠券活动,COMBINED-组合活动';
COMMENT ON COLUMN mkt_activity.status IS '状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,EXECUTING-执行中,SUSPENDED-已暂停,FINISHED-已结束,REJECTED-已驳回';
```

---

## 五、实体类设计

### 5.1 实体类清单

| 实体类 | 对应表 | 包路径 |
|--------|--------|--------|
| PromotionEntity | mkt_promotion | com.fmc.erp.marketing.entity |
| CouponEntity | mkt_coupon | com.fmc.erp.marketing.entity |
| CouponRecordEntity | mkt_coupon_record | com.fmc.erp.marketing.entity |
| ActivityEntity | mkt_activity | com.fmc.erp.marketing.entity |

### 5.2 枚举类设计

#### 促销类型枚举

```java
public enum PromotionTypeEnum {
    SPECIAL_PRICE("SPECIAL_PRICE", "特价促销"),
    FULL_REDUCTION("FULL_REDUCTION", "满减促销"),
    FULL_GIFT("FULL_GIFT", "满赠促销");
    
    private final String code;
    private final String desc;
}
```

#### 促销状态枚举

```java
public enum PromotionStatusEnum {
    DRAFT("DRAFT", "草稿"),
    PENDING("PENDING", "待审批"),
    APPROVED("APPROVED", "已审批"),
    ACTIVE("ACTIVE", "生效中"),
    SUSPENDED("SUSPENDED", "已暂停"),
    FINISHED("FINISHED", "已结束"),
    REJECTED("REJECTED", "已驳回");
    
    private final String code;
    private final String desc;
}
```

#### 优惠券类型枚举

```java
public enum CouponTypeEnum {
    FULL_REDUCTION("FULL_REDUCTION", "满减券"),
    DISCOUNT("DISCOUNT", "折扣券"),
    CASH("CASH", "立减券"),
    GIFT("GIFT", "赠品券");
    
    private final String code;
    private final String desc;
}
```

#### 优惠券状态枚举

```java
public enum CouponStatusEnum {
    DRAFT("DRAFT", "草稿"),
    PENDING("PENDING", "待审批"),
    APPROVED("APPROVED", "已审批"),
    RELEASING("RELEASING", "发放中"),
    ISSUED("ISSUED", "已发放"),
    EXHAUSTED("EXHAUSTED", "已用尽"),
    REJECTED("REJECTED", "已驳回");
    
    private final String code;
    private final String desc;
}
```

#### 优惠券记录状态枚举

```java
public enum CouponRecordStatusEnum {
    ISSUED("ISSUED", "已发放"),
    USED("USED", "已使用"),
    EXPIRED("EXPIRED", "已过期");
    
    private final String code;
    private final String desc;
}
```

#### 活动状态枚举

```java
public enum ActivityStatusEnum {
    DRAFT("DRAFT", "草稿"),
    PENDING("PENDING", "待审批"),
    APPROVED("APPROVED", "已审批"),
    EXECUTING("EXECUTING", "执行中"),
    SUSPENDED("SUSPENDED", "已暂停"),
    FINISHED("FINISHED", "已结束"),
    REJECTED("REJECTED", "已驳回");
    
    private final String code;
    private final String desc;
}
```

---

## 六、数据迁移脚本

### 6.1 Flyway 迁移脚本规划

```
script/sql/migration/xly_erp_marketing_db/
├── V1.0.0__init_schema.sql              # 创建Schema和扩展
├── V1.0.1__create_mkt_promotion.sql     # 创建促销方案表
├── V1.0.2__create_mkt_coupon.sql        # 创建优惠券模板表
├── V1.0.3__create_mkt_coupon_record.sql # 创建优惠券发放记录表
├── V1.0.4__create_mkt_activity.sql      # 创建营销活动表
└── V1.0.5__init_sequence.sql            # 初始化序列
```

---

## 七、数据初始化

### 7.1 测试数据示例

```sql
-- 插入测试活动
INSERT INTO mkt_activity (id, activity_no, activity_name, activity_type, start_time, end_time, status, budget, created_at, updated_at, is_deleted, version)
VALUES (1000000000000001, 'ACT202603300001', '春节促销活动', 'COMBINED', '2026-01-20 00:00:00', '2026-02-10 23:59:59', 'DRAFT', 50000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0);

-- 插入测试促销
INSERT INTO mkt_promotion (id, promotion_no, promotion_name, promotion_type, activity_id, rule_config, start_time, end_time, status, created_at, updated_at, is_deleted, version)
VALUES (1000000000000002, 'PROM202603300001', '春节满减促销', 'FULL_REDUCTION', 1000000000000001, '{"rules":[{"threshold":100,"reduction":10},{"threshold":200,"reduction":25}],"calculationBasis":"ORDER_AMOUNT","stackable":true}'::jsonb, '2026-01-20 00:00:00', '2026-02-10 23:59:59', 'DRAFT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0);

-- 插入测试优惠券模板
INSERT INTO mkt_coupon (id, coupon_no, coupon_name, coupon_type, discount_value, min_order_amount, valid_type, valid_days, total_quantity, per_limit, status, created_at, updated_at, is_deleted, version)
VALUES (1000000000000003, 'CPN202603300001', '春节满50减10优惠券', 'FULL_REDUCTION', 10.00, 50.00, 'RELATIVE_DAYS', 30, 1000, 1, 'DRAFT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0, 0);
```
