# order-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统订单管理模块

---

## 1. 数据库概述

### 1.1 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_order_db |
| Schema | public（生产）/ dev（开发） |
| 表数量 | 5张 |
| ORM框架 | MyBatis-Plus |

### 1.2 表清单

| 序号 | 表名 | 中文名称 | 说明 |
|------|------|----------|------|
| 1 | ord_sales_order | 销售订单表 | 销售订单主表 |
| 2 | ord_sales_order_item | 销售订单明细表 | 订单商品明细 |
| 3 | ord_purchase_order | 采购订单表 | 采购订单主表 |
| 4 | ord_purchase_order_item | 采购订单明细表 | 采购商品明细 |
| 5 | ord_return_order | 退换货订单表 | 退换货申请 |

### 1.3 表关系图

```
┌──────────────────┐         ┌──────────────────┐
│   crm_customer   │         │   mst_warehouse  │
│   (crm-svc)      │         │   (basics-svc)   │
└────────┬─────────┘         └────────┬─────────┘
         │                            │
         │ 1:N                        │ 1:N
         ▼                            ▼
┌─────────────────────────────────────────────────┐
│              ord_sales_order                     │
│              (销售订单主表)                        │
└──────────────────────┬──────────────────────────┘
                       │
                       │ 1:N
                       ▼
              ┌──────────────────┐
              │ord_sales_order_item│
              │   (订单明细表)     │
              └──────────────────┘

┌──────────────────┐         ┌──────────────────┐
│   mst_supplier   │         │   mst_warehouse  │
│   (basics-svc)   │         │   (basics-svc)   │
└────────┬─────────┘         └────────┬─────────┘
         │                            │
         │ 1:N                        │ 1:N
         ▼                            ▼
┌─────────────────────────────────────────────────┐
│            ord_purchase_order                    │
│              (采购订单主表)                        │
└──────────────────────┬──────────────────────────┘
                       │
                       │ 1:N
                       ▼
              ┌──────────────────┐
              │ord_purchase_order_item│
              │   (采购明细表)     │
              └──────────────────┘

┌──────────────────┐
│ ord_sales_order  │
└────────┬─────────┘
         │
         │ 1:N
         ▼
┌──────────────────┐
│ ord_return_order │
│   (退换货表)      │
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

### 3.1 ord_sales_order 销售订单表

**表说明**：存储销售订单主表信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| order_no | VARCHAR(50) | NO | - | 订单号，唯一 |
| customer_id | BIGINT | NO | - | 客户ID（关联crm_customer） |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| salesperson_id | BIGINT | YES | NULL | 销售员ID（关联sys_user） |
| salesperson_name | VARCHAR(50) | YES | NULL | 销售员姓名（冗余） |
| warehouse_id | BIGINT | YES | NULL | 仓库ID（关联mst_warehouse） |
| warehouse_name | VARCHAR(100) | YES | NULL | 仓库名称（冗余） |
| order_date | DATE | NO | - | 订单日期 |
| order_status | SMALLINT | NO | 1 | 订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消 |
| payment_status | SMALLINT | NO | 1 | 支付状态：1-未支付 2-部分支付 3-已支付 |
| delivery_status | SMALLINT | NO | 1 | 配送状态：1-待配送 2-配送中 3-已送达 |
| item_count | INT | NO | 0 | 商品种类数 |
| total_quantity | DECIMAL(18,4) | NO | 0 | 商品总数量 |
| order_amount | DECIMAL(18,4) | NO | 0 | 订单金额 |
| discount_amount | DECIMAL(18,4) | NO | 0 | 优惠金额 |
| actual_amount | DECIMAL(18,4) | NO | 0 | 实际金额 |
| paid_amount | DECIMAL(18,4) | NO | 0 | 已付金额 |
| receivable_amount | DECIMAL(18,4) | NO | 0 | 应收金额 |
| delivery_fee | DECIMAL(18,4) | NO | 0 | 运费 |
| receiver_name | VARCHAR(50) | YES | NULL | 收货人姓名 |
| receiver_phone | VARCHAR(20) | YES | NULL | 收货人电话 |
| receiver_address | VARCHAR(500) | YES | NULL | 收货地址 |
| province | VARCHAR(50) | YES | NULL | 省份 |
| city | VARCHAR(50) | YES | NULL | 城市 |
| district | VARCHAR(50) | YES | NULL | 区县 |
| expected_delivery_date | DATE | YES | NULL | 预计送达日期 |
| actual_delivery_time | TIMESTAMP | YES | NULL | 实际送达时间 |
| approval_status | SMALLINT | NO | 1 | 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝 |
| approval_by | BIGINT | YES | NULL | 审批人ID |
| approval_time | TIMESTAMP | YES | NULL | 审批时间 |
| approval_remark | VARCHAR(500) | YES | NULL | 审批备注 |
| source | SMALLINT | NO | 1 | 订单来源：1-PC端 2-移动端 3-小程序 4-API |
| external_order_no | VARCHAR(100) | YES | NULL | 外部订单号 |
| promotion_id | BIGINT | YES | NULL | 关联促销活动ID |
| coupon_id | BIGINT | YES | NULL | 关联优惠券ID |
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
| pk_ord_sales_order | PRIMARY | id | 主键索引 |
| uk_ord_sales_order_no | UNIQUE | order_no | 订单号唯一索引 |
| idx_ord_sales_order_customer_id | INDEX | customer_id | 客户ID索引 |
| idx_ord_sales_order_salesperson_id | INDEX | salesperson_id | 销售员ID索引 |
| idx_ord_sales_order_warehouse_id | INDEX | warehouse_id | 仓库ID索引 |
| idx_ord_sales_order_status | INDEX | order_status | 订单状态索引 |
| idx_ord_sales_order_date | INDEX | order_date | 订单日期索引 |

**订单状态枚举**：

| 值 | 说明 | 允许操作 |
|----|------|----------|
| 1 | 草稿 | 编辑、删除、提交 |
| 2 | 已提交 | 取消、确认 |
| 3 | 已确认 | 取消（需审批） |
| 4 | 仓库处理中 | 取消（需审批） |
| 5 | 已发货 | 签收确认 |
| 6 | 已送达 | 完成确认 |
| 7 | 已完成 | 无 |
| 8 | 已取消 | 无 |

**支付状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 未支付 |
| 2 | 部分支付 |
| 3 | 已支付 |

**配送状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 待配送 |
| 2 | 配送中 |
| 3 | 已送达 |

---

### 3.2 ord_sales_order_item 销售订单明细表

**表说明**：存储销售订单商品明细信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| order_id | BIGINT | NO | - | 订单ID |
| order_no | VARCHAR(50) | YES | NULL | 订单号（冗余） |
| item_no | INT | NO | - | 行号 |
| product_id | BIGINT | NO | - | 商品ID（关联mst_product） |
| product_code | VARCHAR(50) | YES | NULL | 商品编码（冗余） |
| product_name | VARCHAR(200) | YES | NULL | 商品名称（冗余） |
| sku_id | BIGINT | NO | - | SKU ID（关联mst_product_sku） |
| sku_code | VARCHAR(50) | YES | NULL | SKU编码（冗余） |
| sku_name | VARCHAR(200) | YES | NULL | SKU名称（冗余） |
| spec | VARCHAR(200) | YES | NULL | 规格描述 |
| unit | VARCHAR(20) | YES | NULL | 单位 |
| barcode | VARCHAR(50) | YES | NULL | 条形码 |
| quantity | DECIMAL(18,4) | NO | - | 数量 |
| unit_price | DECIMAL(18,4) | NO | 0 | 单价 |
| cost_price | DECIMAL(18,4) | YES | NULL | 成本价 |
| min_price | DECIMAL(18,4) | YES | NULL | 最低价 |
| discount_rate | DECIMAL(5,2) | NO | 0 | 折扣率（%） |
| discount_amount | DECIMAL(18,4) | NO | 0 | 折扣金额 |
| amount | DECIMAL(18,4) | NO | 0 | 金额 |
| tax_rate | DECIMAL(5,2) | NO | 0 | 税率（%） |
| tax_amount | DECIMAL(18,4) | NO | 0 | 税额 |
| delivered_quantity | DECIMAL(18,4) | NO | 0 | 已发货数量 |
| returned_quantity | DECIMAL(18,4) | NO | 0 | 已退货数量 |
| is_gift | SMALLINT | NO | 0 | 是否赠品：1-是 0-否 |
| promotion_id | BIGINT | YES | NULL | 关联促销ID |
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
| pk_ord_sales_order_item | PRIMARY | id | 主键索引 |
| idx_ord_sales_order_item_order_id | INDEX | order_id | 订单ID索引 |
| idx_ord_sales_order_item_sku_id | INDEX | sku_id | SKU ID索引 |

---

### 3.3 ord_purchase_order 采购订单表

**表说明**：存储采购订单主表信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| order_no | VARCHAR(50) | NO | - | 采购单号，唯一 |
| supplier_id | BIGINT | NO | - | 供应商ID（关联mst_supplier） |
| supplier_name | VARCHAR(200) | YES | NULL | 供应商名称（冗余） |
| warehouse_id | BIGINT | NO | - | 入库仓库ID（关联mst_warehouse） |
| warehouse_name | VARCHAR(100) | YES | NULL | 仓库名称（冗余） |
| buyer_id | BIGINT | YES | NULL | 采购员ID（关联sys_user） |
| buyer_name | VARCHAR(50) | YES | NULL | 采购员姓名（冗余） |
| order_date | DATE | NO | - | 订单日期 |
| expected_arrival_date | DATE | YES | NULL | 预计到货日期 |
| order_status | SMALLINT | NO | 1 | 订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消 |
| payment_status | SMALLINT | NO | 1 | 支付状态：1-未支付 2-部分支付 3-已支付 |
| item_count | INT | NO | 0 | 商品种类数 |
| total_quantity | DECIMAL(18,4) | NO | 0 | 商品总数量 |
| order_amount | DECIMAL(18,4) | NO | 0 | 订单金额 |
| tax_amount | DECIMAL(18,4) | NO | 0 | 税额 |
| actual_amount | DECIMAL(18,4) | NO | 0 | 实际金额 |
| paid_amount | DECIMAL(18,4) | NO | 0 | 已付金额 |
| payable_amount | DECIMAL(18,4) | NO | 0 | 应付金额 |
| received_quantity | DECIMAL(18,4) | NO | 0 | 已入库数量 |
| approval_status | SMALLINT | NO | 1 | 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝 |
| approval_by | BIGINT | YES | NULL | 审批人ID |
| approval_time | TIMESTAMP | YES | NULL | 审批时间 |
| approval_remark | VARCHAR(500) | YES | NULL | 审批备注 |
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
| pk_ord_purchase_order | PRIMARY | id | 主键索引 |
| uk_ord_purchase_order_no | UNIQUE | order_no | 采购单号唯一索引 |
| idx_ord_purchase_order_supplier_id | INDEX | supplier_id | 供应商ID索引 |
| idx_ord_purchase_order_warehouse_id | INDEX | warehouse_id | 仓库ID索引 |
| idx_ord_purchase_order_status | INDEX | order_status | 订单状态索引 |
| idx_ord_purchase_order_date | INDEX | order_date | 订单日期索引 |

**采购订单状态枚举**：

| 值 | 说明 | 允许操作 |
|----|------|----------|
| 1 | 草稿 | 编辑、删除、提交 |
| 2 | 已提交 | 取消、确认 |
| 3 | 已确认 | 取消（需审批）、入库 |
| 4 | 部分入库 | 继续入库、完成 |
| 5 | 已完成 | 无 |
| 6 | 已取消 | 无 |

---

### 3.4 ord_purchase_order_item 采购订单明细表

**表说明**：存储采购订单商品明细信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| order_id | BIGINT | NO | - | 采购订单ID |
| order_no | VARCHAR(50) | YES | NULL | 采购单号（冗余） |
| item_no | INT | NO | - | 行号 |
| product_id | BIGINT | NO | - | 商品ID（关联mst_product） |
| product_code | VARCHAR(50) | YES | NULL | 商品编码（冗余） |
| product_name | VARCHAR(200) | YES | NULL | 商品名称（冗余） |
| sku_id | BIGINT | NO | - | SKU ID（关联mst_product_sku） |
| sku_code | VARCHAR(50) | YES | NULL | SKU编码（冗余） |
| sku_name | VARCHAR(200) | YES | NULL | SKU名称（冗余） |
| spec | VARCHAR(200) | YES | NULL | 规格描述 |
| unit | VARCHAR(20) | YES | NULL | 单位 |
| quantity | DECIMAL(18,4) | NO | - | 采购数量 |
| unit_price | DECIMAL(18,4) | NO | 0 | 单价 |
| tax_rate | DECIMAL(5,2) | NO | 0 | 税率（%） |
| tax_amount | DECIMAL(18,4) | NO | 0 | 税额 |
| amount | DECIMAL(18,4) | NO | 0 | 金额 |
| received_quantity | DECIMAL(18,4) | NO | 0 | 已入库数量 |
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
| pk_ord_purchase_order_item | PRIMARY | id | 主键索引 |
| idx_ord_purchase_order_item_order_id | INDEX | order_id | 采购订单ID索引 |
| idx_ord_purchase_order_item_sku_id | INDEX | sku_id | SKU ID索引 |

---

### 3.5 ord_return_order 退换货订单表

**表说明**：存储退换货申请信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| return_no | VARCHAR(50) | NO | - | 退货单号，唯一 |
| return_type | SMALLINT | NO | - | 退货类型：1-退货 2-换货 |
| original_order_id | BIGINT | YES | NULL | 原订单ID |
| original_order_no | VARCHAR(50) | YES | NULL | 原订单号 |
| customer_id | BIGINT | NO | - | 客户ID |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| warehouse_id | BIGINT | YES | NULL | 入库仓库ID |
| warehouse_name | VARCHAR(100) | YES | NULL | 仓库名称（冗余） |
| return_status | SMALLINT | NO | 1 | 退货状态：1-待审核 2-审核通过 3-审核拒绝 4-待收货 5-已入库 6-已完成 7-已取消 |
| return_reason | VARCHAR(500) | YES | NULL | 退货原因 |
| return_amount | DECIMAL(18,4) | NO | 0 | 退货金额 |
| refund_amount | DECIMAL(18,4) | NO | 0 | 退款金额 |
| refund_status | SMALLINT | NO | 1 | 退款状态：1-未退款 2-已退款 |
| apply_time | TIMESTAMP | NO | CURRENT_TIMESTAMP | 申请时间 |
| approval_by | BIGINT | YES | NULL | 审批人ID |
| approval_time | TIMESTAMP | YES | NULL | 审批时间 |
| approval_remark | VARCHAR(500) | YES | NULL | 审批备注 |
| receive_time | TIMESTAMP | YES | NULL | 收货时间 |
| complete_time | TIMESTAMP | YES | NULL | 完成时间 |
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
| pk_ord_return_order | PRIMARY | id | 主键索引 |
| uk_ord_return_order_no | UNIQUE | return_no | 退货单号唯一索引 |
| idx_ord_return_order_customer_id | INDEX | customer_id | 客户ID索引 |
| idx_ord_return_order_original_order_id | INDEX | original_order_id | 原订单ID索引 |
| idx_ord_return_order_status | INDEX | return_status | 退货状态索引 |

**退货类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 退货 |
| 2 | 换货 |

**退货状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 待审核 |
| 2 | 审核通过 |
| 3 | 审核拒绝 |
| 4 | 待收货 |
| 5 | 已入库 |
| 6 | 已完成 |
| 7 | 已取消 |

---

## 4. DDL脚本

### 4.1 创建表语句

```sql
-- ============================================
-- 订单服务表结构
-- 数据库：xly_erp_order_db
-- 创建日期：2026-03-30
-- ============================================

-- 1. 销售订单表
CREATE TABLE ord_sales_order (
    id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    salesperson_id BIGINT,
    salesperson_name VARCHAR(50),
    warehouse_id BIGINT,
    warehouse_name VARCHAR(100),
    order_date DATE NOT NULL,
    order_status SMALLINT NOT NULL DEFAULT 1,
    payment_status SMALLINT NOT NULL DEFAULT 1,
    delivery_status SMALLINT NOT NULL DEFAULT 1,
    item_count INT NOT NULL DEFAULT 0,
    total_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    order_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    actual_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    receivable_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    delivery_fee DECIMAL(18,4) NOT NULL DEFAULT 0,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    receiver_address VARCHAR(500),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    expected_delivery_date DATE,
    actual_delivery_time TIMESTAMP,
    approval_status SMALLINT NOT NULL DEFAULT 1,
    approval_by BIGINT,
    approval_time TIMESTAMP,
    approval_remark VARCHAR(500),
    source SMALLINT NOT NULL DEFAULT 1,
    external_order_no VARCHAR(100),
    promotion_id BIGINT,
    coupon_id BIGINT,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_sales_order PRIMARY KEY (id),
    CONSTRAINT uk_ord_sales_order_no UNIQUE (order_no)
);

CREATE INDEX idx_ord_sales_order_customer_id ON ord_sales_order (customer_id);
CREATE INDEX idx_ord_sales_order_salesperson_id ON ord_sales_order (salesperson_id);
CREATE INDEX idx_ord_sales_order_warehouse_id ON ord_sales_order (warehouse_id);
CREATE INDEX idx_ord_sales_order_status ON ord_sales_order (order_status);
CREATE INDEX idx_ord_sales_order_date ON ord_sales_order (order_date);

COMMENT ON TABLE ord_sales_order IS '销售订单表';
COMMENT ON COLUMN ord_sales_order.id IS '主键ID';
COMMENT ON COLUMN ord_sales_order.order_no IS '订单号';
COMMENT ON COLUMN ord_sales_order.customer_id IS '客户ID';
COMMENT ON COLUMN ord_sales_order.customer_name IS '客户名称';
COMMENT ON COLUMN ord_sales_order.salesperson_id IS '销售员ID';
COMMENT ON COLUMN ord_sales_order.salesperson_name IS '销售员姓名';
COMMENT ON COLUMN ord_sales_order.warehouse_id IS '仓库ID';
COMMENT ON COLUMN ord_sales_order.warehouse_name IS '仓库名称';
COMMENT ON COLUMN ord_sales_order.order_date IS '订单日期';
COMMENT ON COLUMN ord_sales_order.order_status IS '订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消';
COMMENT ON COLUMN ord_sales_order.payment_status IS '支付状态：1-未支付 2-部分支付 3-已支付';
COMMENT ON COLUMN ord_sales_order.delivery_status IS '配送状态：1-待配送 2-配送中 3-已送达';
COMMENT ON COLUMN ord_sales_order.item_count IS '商品种类数';
COMMENT ON COLUMN ord_sales_order.total_quantity IS '商品总数量';
COMMENT ON COLUMN ord_sales_order.order_amount IS '订单金额';
COMMENT ON COLUMN ord_sales_order.discount_amount IS '优惠金额';
COMMENT ON COLUMN ord_sales_order.actual_amount IS '实际金额';
COMMENT ON COLUMN ord_sales_order.paid_amount IS '已付金额';
COMMENT ON COLUMN ord_sales_order.receivable_amount IS '应收金额';
COMMENT ON COLUMN ord_sales_order.delivery_fee IS '运费';
COMMENT ON COLUMN ord_sales_order.receiver_name IS '收货人姓名';
COMMENT ON COLUMN ord_sales_order.receiver_phone IS '收货人电话';
COMMENT ON COLUMN ord_sales_order.receiver_address IS '收货地址';
COMMENT ON COLUMN ord_sales_order.province IS '省份';
COMMENT ON COLUMN ord_sales_order.city IS '城市';
COMMENT ON COLUMN ord_sales_order.district IS '区县';
COMMENT ON COLUMN ord_sales_order.expected_delivery_date IS '预计送达日期';
COMMENT ON COLUMN ord_sales_order.actual_delivery_time IS '实际送达时间';
COMMENT ON COLUMN ord_sales_order.approval_status IS '审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝';
COMMENT ON COLUMN ord_sales_order.approval_by IS '审批人ID';
COMMENT ON COLUMN ord_sales_order.approval_time IS '审批时间';
COMMENT ON COLUMN ord_sales_order.approval_remark IS '审批备注';
COMMENT ON COLUMN ord_sales_order.source IS '订单来源：1-PC端 2-移动端 3-小程序 4-API';
COMMENT ON COLUMN ord_sales_order.external_order_no IS '外部订单号';
COMMENT ON COLUMN ord_sales_order.promotion_id IS '关联促销活动ID';
COMMENT ON COLUMN ord_sales_order.coupon_id IS '关联优惠券ID';
COMMENT ON COLUMN ord_sales_order.remark IS '备注';

-- 2. 销售订单明细表
CREATE TABLE ord_sales_order_item (
    id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50),
    item_no INT NOT NULL,
    product_id BIGINT NOT NULL,
    product_code VARCHAR(50),
    product_name VARCHAR(200),
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50),
    sku_name VARCHAR(200),
    spec VARCHAR(200),
    unit VARCHAR(20),
    barcode VARCHAR(50),
    quantity DECIMAL(18,4) NOT NULL,
    unit_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    cost_price DECIMAL(18,4),
    min_price DECIMAL(18,4),
    discount_rate DECIMAL(5,2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(5,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    delivered_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    returned_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    is_gift SMALLINT NOT NULL DEFAULT 0,
    promotion_id BIGINT,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_sales_order_item PRIMARY KEY (id)
);

CREATE INDEX idx_ord_sales_order_item_order_id ON ord_sales_order_item (order_id);
CREATE INDEX idx_ord_sales_order_item_sku_id ON ord_sales_order_item (sku_id);

COMMENT ON TABLE ord_sales_order_item IS '销售订单明细表';
COMMENT ON COLUMN ord_sales_order_item.id IS '主键ID';
COMMENT ON COLUMN ord_sales_order_item.order_id IS '订单ID';
COMMENT ON COLUMN ord_sales_order_item.order_no IS '订单号';
COMMENT ON COLUMN ord_sales_order_item.item_no IS '行号';
COMMENT ON COLUMN ord_sales_order_item.product_id IS '商品ID';
COMMENT ON COLUMN ord_sales_order_item.product_code IS '商品编码';
COMMENT ON COLUMN ord_sales_order_item.product_name IS '商品名称';
COMMENT ON COLUMN ord_sales_order_item.sku_id IS 'SKU ID';
COMMENT ON COLUMN ord_sales_order_item.sku_code IS 'SKU编码';
COMMENT ON COLUMN ord_sales_order_item.sku_name IS 'SKU名称';
COMMENT ON COLUMN ord_sales_order_item.spec IS '规格描述';
COMMENT ON COLUMN ord_sales_order_item.unit IS '单位';
COMMENT ON COLUMN ord_sales_order_item.barcode IS '条形码';
COMMENT ON COLUMN ord_sales_order_item.quantity IS '数量';
COMMENT ON COLUMN ord_sales_order_item.unit_price IS '单价';
COMMENT ON COLUMN ord_sales_order_item.cost_price IS '成本价';
COMMENT ON COLUMN ord_sales_order_item.min_price IS '最低价';
COMMENT ON COLUMN ord_sales_order_item.discount_rate IS '折扣率（%）';
COMMENT ON COLUMN ord_sales_order_item.discount_amount IS '折扣金额';
COMMENT ON COLUMN ord_sales_order_item.amount IS '金额';
COMMENT ON COLUMN ord_sales_order_item.tax_rate IS '税率（%）';
COMMENT ON COLUMN ord_sales_order_item.tax_amount IS '税额';
COMMENT ON COLUMN ord_sales_order_item.delivered_quantity IS '已发货数量';
COMMENT ON COLUMN ord_sales_order_item.returned_quantity IS '已退货数量';
COMMENT ON COLUMN ord_sales_order_item.is_gift IS '是否赠品：1-是 0-否';
COMMENT ON COLUMN ord_sales_order_item.promotion_id IS '关联促销ID';
COMMENT ON COLUMN ord_sales_order_item.remark IS '备注';

-- 3. 采购订单表
CREATE TABLE ord_purchase_order (
    id BIGINT NOT NULL,
    order_no VARCHAR(50) NOT NULL,
    supplier_id BIGINT NOT NULL,
    supplier_name VARCHAR(200),
    warehouse_id BIGINT NOT NULL,
    warehouse_name VARCHAR(100),
    buyer_id BIGINT,
    buyer_name VARCHAR(50),
    order_date DATE NOT NULL,
    expected_arrival_date DATE,
    order_status SMALLINT NOT NULL DEFAULT 1,
    payment_status SMALLINT NOT NULL DEFAULT 1,
    item_count INT NOT NULL DEFAULT 0,
    total_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    order_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    actual_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    payable_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    received_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    approval_status SMALLINT NOT NULL DEFAULT 1,
    approval_by BIGINT,
    approval_time TIMESTAMP,
    approval_remark VARCHAR(500),
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_purchase_order PRIMARY KEY (id),
    CONSTRAINT uk_ord_purchase_order_no UNIQUE (order_no)
);

CREATE INDEX idx_ord_purchase_order_supplier_id ON ord_purchase_order (supplier_id);
CREATE INDEX idx_ord_purchase_order_warehouse_id ON ord_purchase_order (warehouse_id);
CREATE INDEX idx_ord_purchase_order_status ON ord_purchase_order (order_status);
CREATE INDEX idx_ord_purchase_order_date ON ord_purchase_order (order_date);

COMMENT ON TABLE ord_purchase_order IS '采购订单表';
COMMENT ON COLUMN ord_purchase_order.id IS '主键ID';
COMMENT ON COLUMN ord_purchase_order.order_no IS '采购单号';
COMMENT ON COLUMN ord_purchase_order.supplier_id IS '供应商ID';
COMMENT ON COLUMN ord_purchase_order.supplier_name IS '供应商名称';
COMMENT ON COLUMN ord_purchase_order.warehouse_id IS '入库仓库ID';
COMMENT ON COLUMN ord_purchase_order.warehouse_name IS '仓库名称';
COMMENT ON COLUMN ord_purchase_order.buyer_id IS '采购员ID';
COMMENT ON COLUMN ord_purchase_order.buyer_name IS '采购员姓名';
COMMENT ON COLUMN ord_purchase_order.order_date IS '订单日期';
COMMENT ON COLUMN ord_purchase_order.expected_arrival_date IS '预计到货日期';
COMMENT ON COLUMN ord_purchase_order.order_status IS '订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消';
COMMENT ON COLUMN ord_purchase_order.payment_status IS '支付状态：1-未支付 2-部分支付 3-已支付';
COMMENT ON COLUMN ord_purchase_order.item_count IS '商品种类数';
COMMENT ON COLUMN ord_purchase_order.total_quantity IS '商品总数量';
COMMENT ON COLUMN ord_purchase_order.order_amount IS '订单金额';
COMMENT ON COLUMN ord_purchase_order.tax_amount IS '税额';
COMMENT ON COLUMN ord_purchase_order.actual_amount IS '实际金额';
COMMENT ON COLUMN ord_purchase_order.paid_amount IS '已付金额';
COMMENT ON COLUMN ord_purchase_order.payable_amount IS '应付金额';
COMMENT ON COLUMN ord_purchase_order.received_quantity IS '已入库数量';
COMMENT ON COLUMN ord_purchase_order.approval_status IS '审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝';
COMMENT ON COLUMN ord_purchase_order.approval_by IS '审批人ID';
COMMENT ON COLUMN ord_purchase_order.approval_time IS '审批时间';
COMMENT ON COLUMN ord_purchase_order.approval_remark IS '审批备注';
COMMENT ON COLUMN ord_purchase_order.remark IS '备注';

-- 4. 采购订单明细表
CREATE TABLE ord_purchase_order_item (
    id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(50),
    item_no INT NOT NULL,
    product_id BIGINT NOT NULL,
    product_code VARCHAR(50),
    product_name VARCHAR(200),
    sku_id BIGINT NOT NULL,
    sku_code VARCHAR(50),
    sku_name VARCHAR(200),
    spec VARCHAR(200),
    unit VARCHAR(20),
    quantity DECIMAL(18,4) NOT NULL,
    unit_price DECIMAL(18,4) NOT NULL DEFAULT 0,
    tax_rate DECIMAL(5,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    received_quantity DECIMAL(18,4) NOT NULL DEFAULT 0,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_purchase_order_item PRIMARY KEY (id)
);

CREATE INDEX idx_ord_purchase_order_item_order_id ON ord_purchase_order_item (order_id);
CREATE INDEX idx_ord_purchase_order_item_sku_id ON ord_purchase_order_item (sku_id);

COMMENT ON TABLE ord_purchase_order_item IS '采购订单明细表';
COMMENT ON COLUMN ord_purchase_order_item.id IS '主键ID';
COMMENT ON COLUMN ord_purchase_order_item.order_id IS '采购订单ID';
COMMENT ON COLUMN ord_purchase_order_item.order_no IS '采购单号';
COMMENT ON COLUMN ord_purchase_order_item.item_no IS '行号';
COMMENT ON COLUMN ord_purchase_order_item.product_id IS '商品ID';
COMMENT ON COLUMN ord_purchase_order_item.product_code IS '商品编码';
COMMENT ON COLUMN ord_purchase_order_item.product_name IS '商品名称';
COMMENT ON COLUMN ord_purchase_order_item.sku_id IS 'SKU ID';
COMMENT ON COLUMN ord_purchase_order_item.sku_code IS 'SKU编码';
COMMENT ON COLUMN ord_purchase_order_item.sku_name IS 'SKU名称';
COMMENT ON COLUMN ord_purchase_order_item.spec IS '规格描述';
COMMENT ON COLUMN ord_purchase_order_item.unit IS '单位';
COMMENT ON COLUMN ord_purchase_order_item.quantity IS '采购数量';
COMMENT ON COLUMN ord_purchase_order_item.unit_price IS '单价';
COMMENT ON COLUMN ord_purchase_order_item.tax_rate IS '税率（%）';
COMMENT ON COLUMN ord_purchase_order_item.tax_amount IS '税额';
COMMENT ON COLUMN ord_purchase_order_item.amount IS '金额';
COMMENT ON COLUMN ord_purchase_order_item.received_quantity IS '已入库数量';
COMMENT ON COLUMN ord_purchase_order_item.remark IS '备注';

-- 5. 退换货订单表
CREATE TABLE ord_return_order (
    id BIGINT NOT NULL,
    return_no VARCHAR(50) NOT NULL,
    return_type SMALLINT NOT NULL,
    original_order_id BIGINT,
    original_order_no VARCHAR(50),
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    warehouse_id BIGINT,
    warehouse_name VARCHAR(100),
    return_status SMALLINT NOT NULL DEFAULT 1,
    return_reason VARCHAR(500),
    return_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    refund_amount DECIMAL(18,4) NOT NULL DEFAULT 0,
    refund_status SMALLINT NOT NULL DEFAULT 1,
    apply_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approval_by BIGINT,
    approval_time TIMESTAMP,
    approval_remark VARCHAR(500),
    receive_time TIMESTAMP,
    complete_time TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_ord_return_order PRIMARY KEY (id),
    CONSTRAINT uk_ord_return_order_no UNIQUE (return_no)
);

CREATE INDEX idx_ord_return_order_customer_id ON ord_return_order (customer_id);
CREATE INDEX idx_ord_return_order_original_order_id ON ord_return_order (original_order_id);
CREATE INDEX idx_ord_return_order_status ON ord_return_order (return_status);

COMMENT ON TABLE ord_return_order IS '退换货订单表';
COMMENT ON COLUMN ord_return_order.id IS '主键ID';
COMMENT ON COLUMN ord_return_order.return_no IS '退货单号';
COMMENT ON COLUMN ord_return_order.return_type IS '退货类型：1-退货 2-换货';
COMMENT ON COLUMN ord_return_order.original_order_id IS '原订单ID';
COMMENT ON COLUMN ord_return_order.original_order_no IS '原订单号';
COMMENT ON COLUMN ord_return_order.customer_id IS '客户ID';
COMMENT ON COLUMN ord_return_order.customer_name IS '客户名称';
COMMENT ON COLUMN ord_return_order.warehouse_id IS '入库仓库ID';
COMMENT ON COLUMN ord_return_order.warehouse_name IS '仓库名称';
COMMENT ON COLUMN ord_return_order.return_status IS '退货状态：1-待审核 2-审核通过 3-审核拒绝 4-待收货 5-已入库 6-已完成 7-已取消';
COMMENT ON COLUMN ord_return_order.return_reason IS '退货原因';
COMMENT ON COLUMN ord_return_order.return_amount IS '退货金额';
COMMENT ON COLUMN ord_return_order.refund_amount IS '退款金额';
COMMENT ON COLUMN ord_return_order.refund_status IS '退款状态：1-未退款 2-已退款';
COMMENT ON COLUMN ord_return_order.apply_time IS '申请时间';
COMMENT ON COLUMN ord_return_order.approval_by IS '审批人ID';
COMMENT ON COLUMN ord_return_order.approval_time IS '审批时间';
COMMENT ON COLUMN ord_return_order.approval_remark IS '审批备注';
COMMENT ON COLUMN ord_return_order.receive_time IS '收货时间';
COMMENT ON COLUMN ord_return_order.complete_time IS '完成时间';
COMMENT ON COLUMN ord_return_order.remark IS '备注';
```

---

## 5. 实体类定义

### 5.1 SalesOrderEntity

```java
package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 销售订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_sales_order")
public class SalesOrderEntity extends BaseEntity {

    /** 订单号 */
    private String orderNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 销售员ID */
    private Long salespersonId;

    /** 销售员姓名 */
    private String salespersonName;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消 */
    private Integer orderStatus;

    /** 支付状态：1-未支付 2-部分支付 3-已支付 */
    private Integer paymentStatus;

    /** 配送状态：1-待配送 2-配送中 3-已送达 */
    private Integer deliveryStatus;

    /** 商品种类数 */
    private Integer itemCount;

    /** 商品总数量 */
    private BigDecimal totalQuantity;

    /** 订单金额 */
    private BigDecimal orderAmount;

    /** 优惠金额 */
    private BigDecimal discountAmount;

    /** 实际金额 */
    private BigDecimal actualAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 运费 */
    private BigDecimal deliveryFee;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 预计送达日期 */
    private LocalDate expectedDeliveryDate;

    /** 实际送达时间 */
    private LocalDateTime actualDeliveryTime;

    /** 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝 */
    private Integer approvalStatus;

    /** 审批人ID */
    private Long approvalBy;

    /** 审批时间 */
    private LocalDateTime approvalTime;

    /** 审批备注 */
    private String approvalRemark;

    /** 订单来源：1-PC端 2-移动端 3-小程序 4-API */
    private Integer source;

    /** 外部订单号 */
    private String externalOrderNo;

    /** 关联促销活动ID */
    private Long promotionId;

    /** 关联优惠券ID */
    private Long couponId;

    /** 备注 */
    private String remark;
}
```

### 5.2 SalesOrderItemEntity

```java
package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 销售订单明细实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_sales_order_item")
public class SalesOrderItemEntity extends BaseEntity {

    /** 订单ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 行号 */
    private Integer itemNo;

    /** 商品ID */
    private Long productId;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** SKU ID */
    private Long skuId;

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 规格描述 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 条形码 */
    private String barcode;

    /** 数量 */
    private BigDecimal quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 最低价 */
    private BigDecimal minPrice;

    /** 折扣率（%） */
    private BigDecimal discountRate;

    /** 折扣金额 */
    private BigDecimal discountAmount;

    /** 金额 */
    private BigDecimal amount;

    /** 税率（%） */
    private BigDecimal taxRate;

    /** 税额 */
    private BigDecimal taxAmount;

    /** 已发货数量 */
    private BigDecimal deliveredQuantity;

    /** 已退货数量 */
    private BigDecimal returnedQuantity;

    /** 是否赠品：1-是 0-否 */
    private Integer isGift;

    /** 关联促销ID */
    private Long promotionId;

    /** 备注 */
    private String remark;
}
```

### 5.3 PurchaseOrderEntity

```java
package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 采购订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_purchase_order")
public class PurchaseOrderEntity extends BaseEntity {

    /** 采购单号 */
    private String orderNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 入库仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 采购员ID */
    private Long buyerId;

    /** 采购员姓名 */
    private String buyerName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计到货日期 */
    private LocalDate expectedArrivalDate;

    /** 订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消 */
    private Integer orderStatus;

    /** 支付状态：1-未支付 2-部分支付 3-已支付 */
    private Integer paymentStatus;

    /** 商品种类数 */
    private Integer itemCount;

    /** 商品总数量 */
    private BigDecimal totalQuantity;

    /** 订单金额 */
    private BigDecimal orderAmount;

    /** 税额 */
    private BigDecimal taxAmount;

    /** 实际金额 */
    private BigDecimal actualAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 已入库数量 */
    private BigDecimal receivedQuantity;

    /** 审批状态：1-无需审批 2-待审批 3-审批通过 4-审批拒绝 */
    private Integer approvalStatus;

    /** 审批人ID */
    private Long approvalBy;

    /** 审批时间 */
    private LocalDateTime approvalTime;

    /** 审批备注 */
    private String approvalRemark;

    /** 备注 */
    private String remark;
}
```

### 5.4 ReturnOrderEntity

```java
package com.fmc.erp.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退换货订单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ord_return_order")
public class ReturnOrderEntity extends BaseEntity {

    /** 退货单号 */
    private String returnNo;

    /** 退货类型：1-退货 2-换货 */
    private Integer returnType;

    /** 原订单ID */
    private Long originalOrderId;

    /** 原订单号 */
    private String originalOrderNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 入库仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 退货状态：1-待审核 2-审核通过 3-审核拒绝 4-待收货 5-已入库 6-已完成 7-已取消 */
    private Integer returnStatus;

    /** 退货原因 */
    private String returnReason;

    /** 退货金额 */
    private BigDecimal returnAmount;

    /** 退款金额 */
    private BigDecimal refundAmount;

    /** 退款状态：1-未退款 2-已退款 */
    private Integer refundStatus;

    /** 申请时间 */
    private LocalDateTime applyTime;

    /** 审批人ID */
    private Long approvalBy;

    /** 审批时间 */
    private LocalDateTime approvalTime;

    /** 审批备注 */
    private String approvalRemark;

    /** 收货时间 */
    private LocalDateTime receiveTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 备注 */
    private String remark;
}
```

---

## 6. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [业务流程总览](../01-business-process-overview.md)
- [客户数据模型](../crm-svc/data-model.md)
- [商品数据模型](../basics-svc/data-model.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
