# wms-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统仓储物流服务

---

## 1. 数据库概述

### 1.1 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_wms_db |
| 字符集 | UTF8 |
| 排序规则 | utf8_general_ci |
| Schema | public（生产）/ dev（开发） |
| 表数量 | 8张 |

### 1.2 表清单

| 序号 | 表名 | 中文名称 | 说明 |
|------|------|----------|------|
| 1 | wms_inbound | 入库单表 | 入库单主表，记录入库基本信息 |
| 2 | wms_inbound_item | 入库单明细表 | 入库商品明细，记录SKU级别入库信息 |
| 3 | wms_outbound | 出库单表 | 出库单主表，记录出库基本信息 |
| 4 | wms_outbound_item | 出库单明细表 | 出库商品明细，记录SKU级别出库信息 |
| 5 | wms_inventory | 库存表 | 实时库存，支持批次管理 |
| 6 | wms_inventory_reserve | 库存预留表 | 订单库存预留记录 |
| 7 | wms_delivery | 配送单表 | 配送计划与执行记录 |
| 8 | wms_stock_check | 库存盘点表 | 库存盘点单 |

---

## 2. 表关系图

```
                              ┌─────────────────────┐
                              │    basics-svc       │
                              │  (mst_warehouse)    │
                              │   (mst_product_sku) │
                              └──────────┬──────────┘
                                         │
           ┌─────────────────────────────┼─────────────────────────────┐
           │                             │                             │
           ▼                             ▼                             ▼
┌──────────────────┐           ┌──────────────────┐           ┌──────────────────┐
│   wms_inbound    │           │  wms_inventory   │           │  wms_outbound    │
│    (入库单)       │           │    (库存表)       │           │    (出库单)       │
└────────┬─────────┘           └────────┬─────────┘           └────────┬─────────┘
         │                              │                              │
         │ 1:N                          │ 1:N                          │ 1:N
         ▼                              │                              ▼
┌──────────────────┐                    │                    ┌──────────────────┐
│wms_inbound_item  │                    │                    │wms_outbound_item │
│   (入库明细)      │                    │                    │   (出库明细)      │
└──────────────────┘                    │                    └──────────────────┘
                                        │
                    ┌───────────────────┼───────────────────┐
                    │                   │                   │
                    ▼                   ▼                   ▼
        ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
        │wms_inventory_reserve│  │   wms_delivery   │  │ wms_stock_check  │
        │   (库存预留)       │  │    (配送单)       │  │    (盘点单)       │
        └──────────────────┘  └──────────────────┘  └──────────────────┘
                    │
                    │ 关联订单
                    ▼
        ┌──────────────────┐
        │    order-svc     │
        │ (ord_sales_order)│
        └──────────────────┘
```

---

## 3. 公共字段规范

所有业务表必须包含以下公共字段：

| 字段名 | 字段类型 | 默认值 | 说明 |
|--------|----------|--------|------|
| id | BIGINT | next_id() | 主键，Snowflake ID |
| created_at | TIMESTAMP | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | 创建人ID |
| updated_at | TIMESTAMP | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | 更新人ID |
| is_deleted | SMALLINT | 0 | 删除标记（0-未删除，1-已删除） |
| version | BIGINT | 0 | 乐观锁版本号 |

---

## 4. 表详细设计

### 4.1 wms_inbound（入库单表）

**表说明**：入库单主表，记录入库基本信息，支持采购入库、退货入库、调拨入库三种类型。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | inbound_no | VARCHAR | 30 | 是 | - | 入库单号，格式IN202603300001 |
| 3 | warehouse_id | BIGINT | - | 是 | - | 仓库ID，关联mst_warehouse |
| 4 | warehouse_name | VARCHAR | 100 | 否 | - | 仓库名称（冗余字段） |
| 5 | inbound_type | SMALLINT | - | 是 | - | 入库类型（1-采购入库 2-退货入库 3-调拨入库） |
| 6 | source_id | BIGINT | - | 否 | - | 来源单据ID（采购订单ID/退货单ID等） |
| 7 | source_no | VARCHAR | 30 | 否 | - | 来源单据编号 |
| 8 | supplier_id | BIGINT | - | 否 | - | 供应商ID（采购入库时填写） |
| 9 | supplier_name | VARCHAR | 100 | 否 | - | 供应商名称（冗余字段） |
| 10 | status | SMALLINT | - | 是 | 1 | 状态（1-草稿 2-待收货 3-收货中 4-已完成 5-已取消） |
| 11 | total_qty | DECIMAL | 18,4 | 是 | 0 | 预期总数量 |
| 12 | total_amount | DECIMAL | 18,2 | 是 | 0 | 总金额 |
| 13 | received_qty | DECIMAL | 18,4 | 是 | 0 | 已收货数量 |
| 14 | received_at | TIMESTAMP | - | 否 | - | 最后收货时间 |
| 15 | completed_at | TIMESTAMP | - | 否 | - | 完成时间 |
| 16 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 17 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 18 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 19 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 20 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 21 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 22 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_inbound | id | PRIMARY | 主键索引 |
| uk_inbound_no | inbound_no | UNIQUE | 入库单号唯一索引 |
| idx_warehouse_id | warehouse_id | NORMAL | 仓库查询索引 |
| idx_status | status | NORMAL | 状态查询索引 |
| idx_source_id | source_id | NORMAL | 来源单据查询索引 |
| idx_created_at | created_at | NORMAL | 创建时间查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| chk_inbound_type | CHECK | inbound_type | inbound_type IN (1, 2, 3) |
| chk_status | CHECK | status | status IN (1, 2, 3, 4, 5) |

---

### 4.2 wms_inbound_item（入库单明细表）

**表说明**：入库单明细表，记录SKU级别的入库信息，支持批次管理。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | inbound_id | BIGINT | - | 是 | - | 入库单ID，关联wms_inbound |
| 3 | inbound_no | VARCHAR | 30 | 是 | - | 入库单号（冗余字段） |
| 4 | sku_id | BIGINT | - | 是 | - | SKU ID，关联mst_product_sku |
| 5 | sku_code | VARCHAR | 50 | 否 | - | SKU编码（冗余字段） |
| 6 | sku_name | VARCHAR | 200 | 否 | - | SKU名称（冗余字段） |
| 7 | unit | VARCHAR | 20 | 否 | - | 单位 |
| 8 | batch_no | VARCHAR | 30 | 否 | - | 批次号 |
| 9 | production_date | DATE | - | 否 | - | 生产日期 |
| 10 | expiry_date | DATE | - | 否 | - | 有效期至 |
| 11 | expect_qty | DECIMAL | 18,4 | 是 | - | 预期数量 |
| 12 | received_qty | DECIMAL | 18,4 | 是 | 0 | 已收货数量 |
| 13 | unit_price | DECIMAL | 18,4 | 是 | 0 | 单价 |
| 14 | amount | DECIMAL | 18,2 | 是 | 0 | 金额（received_qty * unit_price） |
| 15 | location_code | VARCHAR | 50 | 否 | - | 库位编码 |
| 16 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 17 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 18 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 19 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 20 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 21 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 22 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_inbound_item | id | PRIMARY | 主键索引 |
| idx_inbound_id | inbound_id | NORMAL | 入库单查询索引 |
| idx_sku_id | sku_id | NORMAL | SKU查询索引 |
| idx_batch_no | batch_no | NORMAL | 批次号查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| fk_inbound_item_inbound | FOREIGN KEY | inbound_id | 关联入库单 |

---

### 4.3 wms_outbound（出库单表）

**表说明**：出库单主表，记录出库基本信息，支持销售出库、调拨出库、报损出库三种类型。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | outbound_no | VARCHAR | 30 | 是 | - | 出库单号，格式OUT202603300001 |
| 3 | warehouse_id | BIGINT | - | 是 | - | 仓库ID，关联mst_warehouse |
| 4 | warehouse_name | VARCHAR | 100 | 否 | - | 仓库名称（冗余字段） |
| 5 | outbound_type | SMALLINT | - | 是 | - | 出库类型（1-销售出库 2-调拨出库 3-报损出库） |
| 6 | order_id | BIGINT | - | 否 | - | 关联订单ID（销售出库时填写） |
| 7 | order_no | VARCHAR | 30 | 否 | - | 关联订单编号 |
| 8 | customer_id | BIGINT | - | 否 | - | 客户ID（销售出库时填写） |
| 9 | customer_name | VARCHAR | 200 | 否 | - | 客户名称（冗余字段） |
| 10 | status | SMALLINT | - | 是 | 1 | 状态（1-草稿 2-待拣货 3-拣货中 4-待核对 5-已发货 6-配送中 7-已送达 8-已取消） |
| 11 | total_qty | DECIMAL | 18,4 | 是 | 0 | 总数量 |
| 12 | picked_qty | DECIMAL | 18,4 | 是 | 0 | 已拣货数量 |
| 13 | shipped_qty | DECIMAL | 18,4 | 是 | 0 | 已发货数量 |
| 14 | reserve_id | BIGINT | - | 否 | - | 库存预留ID |
| 15 | picked_at | TIMESTAMP | - | 否 | - | 拣货完成时间 |
| 16 | shipped_at | TIMESTAMP | - | 否 | - | 发货时间 |
| 17 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 18 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 19 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 20 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 21 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 22 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 23 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_outbound | id | PRIMARY | 主键索引 |
| uk_outbound_no | outbound_no | UNIQUE | 出库单号唯一索引 |
| idx_warehouse_id | warehouse_id | NORMAL | 仓库查询索引 |
| idx_order_id | order_id | NORMAL | 订单查询索引 |
| idx_status | status | NORMAL | 状态查询索引 |
| idx_created_at | created_at | NORMAL | 创建时间查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| chk_outbound_type | CHECK | outbound_type | outbound_type IN (1, 2, 3) |
| chk_status | CHECK | status | status IN (1, 2, 3, 4, 5, 6, 7, 8) |

---

### 4.4 wms_outbound_item（出库单明细表）

**表说明**：出库单明细表，记录SKU级别的出库信息，支持批次出库。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | outbound_id | BIGINT | - | 是 | - | 出库单ID，关联wms_outbound |
| 3 | outbound_no | VARCHAR | 30 | 是 | - | 出库单号（冗余字段） |
| 4 | sku_id | BIGINT | - | 是 | - | SKU ID，关联mst_product_sku |
| 5 | sku_code | VARCHAR | 50 | 否 | - | SKU编码（冗余字段） |
| 6 | sku_name | VARCHAR | 200 | 否 | - | SKU名称（冗余字段） |
| 7 | unit | VARCHAR | 20 | 否 | - | 单位 |
| 8 | batch_no | VARCHAR | 30 | 否 | - | 批次号（指定批次出库时填写） |
| 9 | quantity | DECIMAL | 18,4 | 是 | - | 需求数量 |
| 10 | picked_qty | DECIMAL | 18,4 | 是 | 0 | 已拣货数量 |
| 11 | shipped_qty | DECIMAL | 18,4 | 是 | 0 | 已发货数量 |
| 12 | location_code | VARCHAR | 50 | 否 | - | 拣货库位编码 |
| 13 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 14 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 15 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 16 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 17 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 18 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 19 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_outbound_item | id | PRIMARY | 主键索引 |
| idx_outbound_id | outbound_id | NORMAL | 出库单查询索引 |
| idx_sku_id | sku_id | NORMAL | SKU查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| fk_outbound_item_outbound | FOREIGN KEY | outbound_id | 关联出库单 |

---

### 4.5 wms_inventory（库存表）

**表说明**：库存表，记录实时库存信息，支持批次管理，是WMS的核心数据表。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | warehouse_id | BIGINT | - | 是 | - | 仓库ID，关联mst_warehouse |
| 3 | warehouse_name | VARCHAR | 100 | 否 | - | 仓库名称（冗余字段） |
| 4 | sku_id | BIGINT | - | 是 | - | SKU ID，关联mst_product_sku |
| 5 | sku_code | VARCHAR | 50 | 否 | - | SKU编码（冗余字段） |
| 6 | sku_name | VARCHAR | 200 | 否 | - | SKU名称（冗余字段） |
| 7 | batch_no | VARCHAR | 30 | 否 | - | 批次号 |
| 8 | actual_qty | DECIMAL | 18,4 | 是 | 0 | 实际库存（物理库存） |
| 9 | reserved_qty | DECIMAL | 18,4 | 是 | 0 | 预留库存（已确认订单占用） |
| 10 | frozen_qty | DECIMAL | 18,4 | 是 | 0 | 冻结库存（盘点中等） |
| 11 | available_qty | DECIMAL | 18,4 | 是 | 0 | 可用库存（actual_qty - reserved_qty - frozen_qty） |
| 12 | in_transit_qty | DECIMAL | 18,4 | 是 | 0 | 在途库存（调拨中） |
| 13 | min_stock | DECIMAL | 18,4 | 是 | 0 | 安全库存（预警下限） |
| 14 | max_stock | DECIMAL | 18,4 | 是 | 0 | 最大库存（预警上限） |
| 15 | cost_price | DECIMAL | 18,4 | 是 | 0 | 成本价 |
| 16 | production_date | DATE | - | 否 | - | 生产日期 |
| 17 | expiry_date | DATE | - | 否 | - | 有效期至 |
| 18 | location_code | VARCHAR | 50 | 否 | - | 默认库位编码 |
| 19 | last_inbound_at | TIMESTAMP | - | 否 | - | 最后入库时间 |
| 20 | last_outbound_at | TIMESTAMP | - | 否 | - | 最后出库时间 |
| 21 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 22 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 23 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 24 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 25 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 26 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_inventory | id | PRIMARY | 主键索引 |
| uk_warehouse_sku_batch | warehouse_id, sku_id, batch_no | UNIQUE | 仓库+SKU+批次唯一索引 |
| idx_warehouse_id | warehouse_id | NORMAL | 仓库查询索引 |
| idx_sku_id | sku_id | NORMAL | SKU查询索引 |
| idx_batch_no | batch_no | NORMAL | 批次号查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| chk_qty_non_negative | CHECK | actual_qty, reserved_qty, frozen_qty, available_qty | 库存数量不能为负数 |

**计算字段说明**：

```
available_qty = actual_qty - reserved_qty - frozen_qty
```

---

### 4.6 wms_inventory_reserve（库存预留表）

**表说明**：库存预留表，记录订单确认时的库存预留信息，用于库存预占和订单取消时释放。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | reserve_no | VARCHAR | 30 | 是 | - | 预留单号，格式RS202603300001 |
| 3 | order_id | BIGINT | - | 是 | - | 订单ID，关联ord_sales_order |
| 4 | order_no | VARCHAR | 30 | 是 | - | 订单编号 |
| 5 | warehouse_id | BIGINT | - | 是 | - | 仓库ID |
| 6 | warehouse_name | VARCHAR | 100 | 否 | - | 仓库名称（冗余字段） |
| 7 | reserve_type | SMALLINT | - | 是 | - | 预留类型（1-订单预留 2-调拨预留 3-其他） |
| 8 | status | SMALLINT | - | 是 | 1 | 状态（1-已预留 2-已扣减 3-已释放 4-已过期） |
| 9 | total_qty | DECIMAL | 18,4 | 是 | 0 | 预留总数量 |
| 10 | deducted_qty | DECIMAL | 18,4 | 是 | 0 | 已扣减数量 |
| 11 | released_qty | DECIMAL | 18,4 | 是 | 0 | 已释放数量 |
| 12 | expire_at | TIMESTAMP | - | 否 | - | 过期时间 |
| 13 | reserved_at | TIMESTAMP | - | 是 | - | 预留时间 |
| 14 | deducted_at | TIMESTAMP | - | 否 | - | 扣减时间 |
| 15 | released_at | TIMESTAMP | - | 否 | - | 释放时间 |
| 16 | release_reason | VARCHAR | 200 | 否 | - | 释放原因 |
| 17 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 18 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 19 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 20 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 21 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 22 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 23 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_inventory_reserve | id | PRIMARY | 主键索引 |
| uk_order_id | order_id | UNIQUE | 订单ID唯一索引（一个订单只有一条预留记录） |
| uk_reserve_no | reserve_no | UNIQUE | 预留单号唯一索引 |
| idx_warehouse_id | warehouse_id | NORMAL | 仓库查询索引 |
| idx_status | status | NORMAL | 状态查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| chk_reserve_type | CHECK | reserve_type | reserve_type IN (1, 2, 3) |
| chk_reserve_status | CHECK | status | status IN (1, 2, 3, 4) |

---

### 4.7 wms_inventory_reserve_item（库存预留明细表）

**表说明**：库存预留明细表，记录预留的SKU明细信息。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | reserve_id | BIGINT | - | 是 | - | 预留ID，关联wms_inventory_reserve |
| 3 | reserve_no | VARCHAR | 30 | 是 | - | 预留单号（冗余字段） |
| 4 | sku_id | BIGINT | - | 是 | - | SKU ID |
| 5 | sku_code | VARCHAR | 50 | 否 | - | SKU编码（冗余字段） |
| 6 | sku_name | VARCHAR | 200 | 否 | - | SKU名称（冗余字段） |
| 7 | reserved_qty | DECIMAL | 18,4 | 是 | - | 预留数量 |
| 8 | deducted_qty | DECIMAL | 18,4 | 是 | 0 | 已扣减数量 |
| 9 | released_qty | DECIMAL | 18,4 | 是 | 0 | 已释放数量 |
| 10 | batch_no | VARCHAR | 30 | 否 | - | 批次号（预留时分配） |
| 11 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 12 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 13 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 14 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 15 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 16 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_inventory_reserve_item | id | PRIMARY | 主键索引 |
| idx_reserve_id | reserve_id | NORMAL | 预留ID查询索引 |
| idx_sku_id | sku_id | NORMAL | SKU查询索引 |

---

### 4.8 wms_delivery（配送单表）

**表说明**：配送单表，记录配送计划和执行信息。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | delivery_no | VARCHAR | 30 | 是 | - | 配送单号，格式DL202603300001 |
| 3 | order_id | BIGINT | - | 是 | - | 订单ID，关联ord_sales_order |
| 4 | order_no | VARCHAR | 30 | 是 | - | 订单编号 |
| 5 | outbound_id | BIGINT | - | 是 | - | 出库单ID，关联wms_outbound |
| 6 | outbound_no | VARCHAR | 30 | 是 | - | 出库单编号 |
| 7 | warehouse_id | BIGINT | - | 是 | - | 仓库ID |
| 8 | warehouse_name | VARCHAR | 100 | 否 | - | 仓库名称（冗余字段） |
| 9 | customer_id | BIGINT | - | 是 | - | 客户ID |
| 10 | customer_name | VARCHAR | 200 | 否 | - | 客户名称（冗余字段） |
| 11 | customer_phone | VARCHAR | 20 | 否 | - | 客户电话 |
| 12 | destination | VARCHAR | 500 | 是 | - | 配送地址 |
| 13 | delivery_person_id | BIGINT | - | 否 | - | 配送员ID |
| 14 | delivery_person | VARCHAR | 50 | 否 | - | 配送员姓名 |
| 15 | delivery_phone | VARCHAR | 20 | 否 | - | 配送员电话 |
| 16 | vehicle_id | BIGINT | - | 否 | - | 车辆ID，关联mst_vehicle |
| 17 | vehicle_no | VARCHAR | 20 | 否 | - | 车牌号 |
| 18 | status | SMALLINT | - | 是 | 1 | 状态（1-待发货 2-配送中 3-已送达 4-签收异常） |
| 19 | total_qty | DECIMAL | 18,4 | 是 | 0 | 配送总数量 |
| 20 | shipped_at | TIMESTAMP | - | 否 | - | 发货时间 |
| 21 | delivered_at | TIMESTAMP | - | 否 | - | 送达时间 |
| 22 | signed_qty | DECIMAL | 18,4 | 是 | 0 | 签收数量 |
| 23 | signed_by | VARCHAR | 50 | 否 | - | 签收人 |
| 24 | signed_at | TIMESTAMP | - | 否 | - | 签收时间 |
| 25 | sign_remark | VARCHAR | 500 | 否 | - | 签收备注 |
| 26 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 27 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 28 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 29 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 30 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 31 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 32 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_delivery | id | PRIMARY | 主键索引 |
| uk_delivery_no | delivery_no | UNIQUE | 配送单号唯一索引 |
| idx_order_id | order_id | NORMAL | 订单查询索引 |
| idx_outbound_id | outbound_id | NORMAL | 出库单查询索引 |
| idx_status | status | NORMAL | 状态查询索引 |
| idx_customer_id | customer_id | NORMAL | 客户查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| chk_delivery_status | CHECK | status | status IN (1, 2, 3, 4) |

---

### 4.9 wms_stock_check（库存盘点表）

**表说明**：库存盘点表，记录库存盘点计划和结果。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | check_no | VARCHAR | 30 | 是 | - | 盘点单号，格式CK202603300001 |
| 3 | warehouse_id | BIGINT | - | 是 | - | 仓库ID |
| 4 | warehouse_name | VARCHAR | 100 | 否 | - | 仓库名称（冗余字段） |
| 5 | check_type | SMALLINT | - | 是 | - | 盘点类型（1-全盘 2-抽盘 3-循环盘） |
| 6 | status | SMALLINT | - | 是 | 1 | 状态（1-待盘点 2-盘点中 3-待审核 4-已完成 5-已取消） |
| 7 | total_sku_count | INT | - | 是 | 0 | 盘点SKU总数 |
| 8 | checked_sku_count | INT | - | 是 | 0 | 已盘点SKU数 |
| 9 | diff_count | INT | - | 是 | 0 | 差异SKU数 |
| 10 | total_book_qty | DECIMAL | 18,4 | 是 | 0 | 账面总数量 |
| 11 | total_actual_qty | DECIMAL | 18,4 | 是 | 0 | 实盘总数量 |
| 12 | total_diff_qty | DECIMAL | 18,4 | 是 | 0 | 差异总数量 |
| 13 | started_at | TIMESTAMP | - | 否 | - | 开始盘点时间 |
| 14 | completed_at | TIMESTAMP | - | 否 | - | 完成时间 |
| 15 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 16 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 17 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 18 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 19 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 20 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 21 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_stock_check | id | PRIMARY | 主键索引 |
| uk_check_no | check_no | UNIQUE | 盘点单号唯一索引 |
| idx_warehouse_id | warehouse_id | NORMAL | 仓库查询索引 |
| idx_status | status | NORMAL | 状态查询索引 |

**约束条件**：

| 约束名 | 约束类型 | 字段 | 说明 |
|--------|----------|------|------|
| chk_check_type | CHECK | check_type | check_type IN (1, 2, 3) |
| chk_check_status | CHECK | status | status IN (1, 2, 3, 4, 5) |

---

### 4.10 wms_stock_check_item（库存盘点明细表）

**表说明**：库存盘点明细表，记录每个SKU的盘点信息。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | check_id | BIGINT | - | 是 | - | 盘点单ID，关联wms_stock_check |
| 3 | check_no | VARCHAR | 30 | 是 | - | 盘点单号（冗余字段） |
| 4 | sku_id | BIGINT | - | 是 | - | SKU ID |
| 5 | sku_code | VARCHAR | 50 | 否 | - | SKU编码（冗余字段） |
| 6 | sku_name | VARCHAR | 200 | 否 | - | SKU名称（冗余字段） |
| 7 | batch_no | VARCHAR | 30 | 否 | - | 批次号 |
| 8 | book_qty | DECIMAL | 18,4 | 是 | 0 | 账面数量 |
| 9 | actual_qty | DECIMAL | 18,4 | 是 | 0 | 实盘数量 |
| 10 | diff_qty | DECIMAL | 18,4 | 是 | 0 | 差异数量（actual_qty - book_qty） |
| 11 | diff_type | SMALLINT | - | 是 | 0 | 差异类型（0-无差异 1-盘盈 2-盘亏） |
| 12 | location_code | VARCHAR | 50 | 否 | - | 盘点库位 |
| 13 | is_checked | SMALLINT | - | 是 | 0 | 是否已盘点（0-否 1-是） |
| 14 | checked_at | TIMESTAMP | - | 否 | - | 盘点时间 |
| 15 | checked_by | BIGINT | - | 否 | - | 盘点人ID |
| 16 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 17 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 18 | created_by | BIGINT | - | 否 | - | 创建人ID |
| 19 | updated_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 更新时间 |
| 20 | updated_by | BIGINT | - | 否 | - | 更新人ID |
| 21 | is_deleted | SMALLINT | - | 是 | 0 | 删除标记 |
| 22 | version | BIGINT | - | 是 | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_stock_check_item | id | PRIMARY | 主键索引 |
| idx_check_id | check_id | NORMAL | 盘点单查询索引 |
| idx_sku_id | sku_id | NORMAL | SKU查询索引 |

---

## 5. 库存变动记录表

### 5.1 wms_inventory_log（库存变动日志表）

**表说明**：库存变动日志表，记录所有库存变动操作，用于追溯和审计。

**字段定义**：

| 序号 | 字段名 | 字段类型 | 长度 | 是否必填 | 默认值 | 说明 |
|------|--------|----------|------|----------|--------|------|
| 1 | id | BIGINT | - | 是 | - | 主键，Snowflake ID |
| 2 | warehouse_id | BIGINT | - | 是 | - | 仓库ID |
| 3 | sku_id | BIGINT | - | 是 | - | SKU ID |
| 4 | batch_no | VARCHAR | 30 | 否 | - | 批次号 |
| 5 | change_type | SMALLINT | - | 是 | - | 变动类型（1-入库 2-出库 3-预留 4-释放 5-冻结 6-解冻 7-调整 8-盘点） |
| 6 | change_qty | DECIMAL | 18,4 | 是 | - | 变动数量（正数为增加，负数为减少） |
| 7 | before_qty | DECIMAL | 18,4 | 是 | - | 变动前数量 |
| 8 | after_qty | DECIMAL | 18,4 | 是 | - | 变动后数量 |
| 9 | source_type | VARCHAR | 50 | 否 | - | 来源类型（INBOUND/OUTBOUND/ORDER等） |
| 10 | source_id | BIGINT | - | 否 | - | 来源单据ID |
| 11 | source_no | VARCHAR | 30 | 否 | - | 来源单据编号 |
| 12 | remark | VARCHAR | 500 | 否 | - | 备注 |
| 13 | created_at | TIMESTAMP | - | 是 | CURRENT_TIMESTAMP | 创建时间 |
| 14 | created_by | BIGINT | - | 否 | - | 创建人ID |

**索引设计**：

| 索引名 | 字段列表 | 索引类型 | 说明 |
|--------|----------|----------|------|
| pk_wms_inventory_log | id | PRIMARY | 主键索引 |
| idx_warehouse_sku | warehouse_id, sku_id | NORMAL | 仓库+SKU查询索引 |
| idx_source | source_type, source_id | NORMAL | 来源查询索引 |
| idx_created_at | created_at | NORMAL | 时间查询索引 |

---

## 6. 数据字典

### 6.1 入库类型（inbound_type）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 采购入库 | 采购订单到货入库 |
| 2 | 退货入库 | 客户退货入库 |
| 3 | 调拨入库 | 仓库间调拨入库 |

### 6.2 出库类型（outbound_type）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 销售出库 | 销售订单发货出库 |
| 2 | 调拨出库 | 仓库间调拨出库 |
| 3 | 报损出库 | 损耗报损出库 |

### 6.3 入库单状态（inbound_status）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 草稿 | 入库单创建中 |
| 2 | 待收货 | 已提交等待收货 |
| 3 | 收货中 | 正在收货中 |
| 4 | 已完成 | 入库完成 |
| 5 | 已取消 | 入库已取消 |

### 6.4 出库单状态（outbound_status）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 草稿 | 出库单创建中 |
| 2 | 待拣货 | 已提交等待拣货 |
| 3 | 拣货中 | 正在拣货中 |
| 4 | 待核对 | 拣货完成等待核对 |
| 5 | 已发货 | 已发货出库 |
| 6 | 配送中 | 配送中 |
| 7 | 已送达 | 客户已签收 |
| 8 | 已取消 | 出库已取消 |

### 6.5 配送单状态（delivery_status）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 待发货 | 配送单创建，等待发货 |
| 2 | 配送中 | 配送员正在配送 |
| 3 | 已送达 | 客户已签收 |
| 4 | 签收异常 | 签收异常 |

### 6.6 库存预留状态（reserve_status）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 已预留 | 库存已预留 |
| 2 | 已扣减 | 库存已扣减 |
| 3 | 已释放 | 库存已释放 |
| 4 | 已过期 | 预留已过期 |

### 6.7 盘点单状态（check_status）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 待盘点 | 盘点单创建，等待开始 |
| 2 | 盘点中 | 正在盘点中 |
| 3 | 待审核 | 盘点完成，等待审核 |
| 4 | 已完成 | 盘点已完成 |
| 5 | 已取消 | 盘点已取消 |

### 6.8 库存变动类型（change_type）

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 入库 | 入库增加库存 |
| 2 | 出库 | 出库减少库存 |
| 3 | 预留 | 订单预留库存 |
| 4 | 释放 | 取消订单释放预留 |
| 5 | 冻结 | 冻结库存 |
| 6 | 解冻 | 解冻库存 |
| 7 | 调整 | 手动调整库存 |
| 8 | 盘点 | 盘点调整库存 |

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
