# 表汇总清单

> **文档版本**：V1.0
> **编制日期**：2026-03-31
> **适用范围**：快消品供应链ERP系统全部数据库表

---

## 一、汇总统计

| 统计项 | 数量 |
|--------|------|
| 数据库数量 | 7个 |
| 业务服务数量 | 8个 |
| 业务表总数 | 47张 |
| 关联表数量 | 2张 |
| 主数据表数量 | 45张 |

---

## 二、按服务分组

### 2.1 system-svc（系统管理服务）

**数据库**：xly_erp_system_db
**表前缀**：sys_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | sys_user | 用户表 | 系统用户信息 | 19 | 4 |
| 2 | sys_role | 角色表 | 角色定义 | 13 | 3 |
| 3 | sys_permission | 权限表 | 权限资源定义 | 16 | 4 |
| 4 | sys_menu | 菜单表 | 动态菜单配置 | 19 | 3 |
| 5 | sys_user_role | 用户角色关联表 | 用户-角色多对多 | 5 | 4 |
| 6 | sys_role_permission | 角色权限关联表 | 角色-权限多对多 | 5 | 4 |
| 7 | sys_operation_log | 操作日志表 | 操作审计日志 | 16 | 5 |

**小计**：7张表

---

### 2.2 basics-svc（基础资料服务）

**数据库**：xly_erp_basics_db
**表前缀**：mst_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | mst_organization | 组织架构表 | 组织树形结构 | 18 | 4 |
| 2 | mst_product_category | 商品分类表 | 分类树形结构 | 15 | 4 |
| 3 | mst_product | 商品主表 | 商品基本信息 | 18 | 5 |
| 4 | mst_product_sku | 商品SKU表 | 商品规格信息 | 18 | 5 |
| 5 | mst_supplier | 供应商表 | 供应商档案 | 19 | 5 |
| 6 | mst_warehouse | 仓库表 | 仓库资料 | 19 | 4 |
| 7 | mst_vehicle | 车辆表 | 车辆档案 | 18 | 5 |

**小计**：7张表

---

### 2.3 crm-svc（客户关系服务）

**数据库**：xly_erp_crm_db
**表前缀**：crm_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | crm_customer | 客户档案表 | 客户基本信息、信用额度 | 29 | 7 |
| 2 | crm_contact | 联系人表 | 客户联系人信息 | 16 | 4 |
| 3 | crm_visit | 拜访记录表 | 销售拜访记录 | 21 | 5 |
| 4 | crm_complaint | 投诉建议表 | 客户投诉、建议 | 26 | 7 |

**小计**：4张表

---

### 2.4 order-svc（订单服务）

**数据库**：xly_erp_order_db
**表前缀**：ord_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | ord_sales_order | 销售订单表 | 销售订单主表 | 36 | 7 |
| 2 | ord_sales_order_item | 销售订单明细表 | 订单商品明细 | 20 | 4 |
| 3 | ord_purchase_order | 采购订单表 | 采购订单主表 | 26 | 6 |
| 4 | ord_purchase_order_item | 采购订单明细表 | 采购商品明细 | 15 | 3 |
| 5 | ord_return_order | 退换货订单表 | 退换货申请 | 24 | 6 |

**小计**：5张表

---

### 2.5 wms-svc（仓储物流服务）

**数据库**：xly_erp_wms_db
**表前缀**：wms_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | wms_inbound | 入库单表 | 入库单主表 | 22 | 6 |
| 2 | wms_inbound_item | 入库单明细表 | 入库商品明细 | 22 | 4 |
| 3 | wms_outbound | 出库单表 | 出库单主表 | 22 | 6 |
| 4 | wms_outbound_item | 出库单明细表 | 出库商品明细 | 20 | 4 |
| 5 | wms_inventory | 库存表 | 实时库存 | 18 | 5 |
| 6 | wms_inventory_reserve | 库存预留表 | 订单库存预留 | 14 | 5 |
| 7 | wms_delivery | 配送单表 | 配送计划 | 23 | 6 |
| 8 | wms_stock_check | 库存盘点表 | 库存盘点单 | 18 | 5 |

**小计**：8张表

---

### 2.6 finance-svc（财务服务）

**数据库**：xly_erp_finance_db
**表前缀**：fin_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | fin_receivable | 应收账款表 | 销售应收 | 21 | 7 |
| 2 | fin_payable | 应付账款表 | 采购应付 | 21 | 7 |
| 3 | fin_receipt | 收款单表 | 收款登记 | 19 | 5 |
| 4 | fin_payment | 付款单表 | 付款登记 | 19 | 5 |
| 5 | fin_voucher | 会计凭证表 | 凭证记录 | 18 | 5 |
| 6 | fin_voucher_entry | 凭证分录表 | 凭证明细 | 15 | 4 |
| 7 | fin_account | 财务账户表 | 银行/现金账户 | 16 | 4 |
| 8 | fin_settlement_log | 核销日志表 | 核销流水记录 | 15 | 5 |

**小计**：8张表

---

### 2.7 marketing-svc（营销服务）

**数据库**：xly_erp_marketing_db
**表前缀**：mkt_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | mkt_promotion | 促销方案表 | 促销规则配置 | 21 | 6 |
| 2 | mkt_coupon | 优惠券模板表 | 优惠券模板 | 18 | 5 |
| 3 | mkt_coupon_record | 优惠券记录表 | 优惠券发放核销 | 16 | 5 |
| 4 | mkt_activity | 活动表 | 营销活动配置 | 17 | 4 |

**小计**：4张表

---

### 2.8 report-svc（报表服务）

**数据库**：xly_erp_system_db（复用）
**表前缀**：rpt_

| 序号 | 表名 | 中文名称 | 说明 | 字段数 | 索引数 |
|------|------|----------|------|--------|--------|
| 1 | rpt_report_template | 报表模板表 | 报表模板定义 | 16 | 4 |
| 2 | rpt_data_cache | 报表数据缓存表 | 预计算报表数据 | 12 | 4 |
| 3 | rpt_report_config | 报表配置表 | 用户报表配置 | 11 | 3 |
| 4 | rpt_export_record | 导出记录表 | 报表导出历史 | 14 | 4 |

**小计**：4张表

---

## 三、全部表清单

| 序号 | 表名 | 中文名称 | 数据库 | 服务 |
|------|------|----------|--------|------|
| 1 | sys_user | 用户表 | xly_erp_system_db | system-svc |
| 2 | sys_role | 角色表 | xly_erp_system_db | system-svc |
| 3 | sys_permission | 权限表 | xly_erp_system_db | system-svc |
| 4 | sys_menu | 菜单表 | xly_erp_system_db | system-svc |
| 5 | sys_user_role | 用户角色关联表 | xly_erp_system_db | system-svc |
| 6 | sys_role_permission | 角色权限关联表 | xly_erp_system_db | system-svc |
| 7 | sys_operation_log | 操作日志表 | xly_erp_system_db | system-svc |
| 8 | mst_organization | 组织架构表 | xly_erp_basics_db | basics-svc |
| 9 | mst_product_category | 商品分类表 | xly_erp_basics_db | basics-svc |
| 10 | mst_product | 商品主表 | xly_erp_basics_db | basics-svc |
| 11 | mst_product_sku | 商品SKU表 | xly_erp_basics_db | basics-svc |
| 12 | mst_supplier | 供应商表 | xly_erp_basics_db | basics-svc |
| 13 | mst_warehouse | 仓库表 | xly_erp_basics_db | basics-svc |
| 14 | mst_vehicle | 车辆表 | xly_erp_basics_db | basics-svc |
| 15 | crm_customer | 客户档案表 | xly_erp_crm_db | crm-svc |
| 16 | crm_contact | 联系人表 | xly_erp_crm_db | crm-svc |
| 17 | crm_visit | 拜访记录表 | xly_erp_crm_db | crm-svc |
| 18 | crm_complaint | 投诉建议表 | xly_erp_crm_db | crm-svc |
| 19 | ord_sales_order | 销售订单表 | xly_erp_order_db | order-svc |
| 20 | ord_sales_order_item | 销售订单明细表 | xly_erp_order_db | order-svc |
| 21 | ord_purchase_order | 采购订单表 | xly_erp_order_db | order-svc |
| 22 | ord_purchase_order_item | 采购订单明细表 | xly_erp_order_db | order-svc |
| 23 | ord_return_order | 退换货订单表 | xly_erp_order_db | order-svc |
| 24 | wms_inbound | 入库单表 | xly_erp_wms_db | wms-svc |
| 25 | wms_inbound_item | 入库单明细表 | xly_erp_wms_db | wms-svc |
| 26 | wms_outbound | 出库单表 | xly_erp_wms_db | wms-svc |
| 27 | wms_outbound_item | 出库单明细表 | xly_erp_wms_db | wms-svc |
| 28 | wms_inventory | 库存表 | xly_erp_wms_db | wms-svc |
| 29 | wms_inventory_reserve | 库存预留表 | xly_erp_wms_db | wms-svc |
| 30 | wms_delivery | 配送单表 | xly_erp_wms_db | wms-svc |
| 31 | wms_stock_check | 库存盘点表 | xly_erp_wms_db | wms-svc |
| 32 | fin_receivable | 应收账款表 | xly_erp_finance_db | finance-svc |
| 33 | fin_payable | 应付账款表 | xly_erp_finance_db | finance-svc |
| 34 | fin_receipt | 收款单表 | xly_erp_finance_db | finance-svc |
| 35 | fin_payment | 付款单表 | xly_erp_finance_db | finance-svc |
| 36 | fin_voucher | 会计凭证表 | xly_erp_finance_db | finance-svc |
| 37 | fin_voucher_entry | 凭证分录表 | xly_erp_finance_db | finance-svc |
| 38 | fin_account | 财务账户表 | xly_erp_finance_db | finance-svc |
| 39 | fin_settlement_log | 核销日志表 | xly_erp_finance_db | finance-svc |
| 40 | mkt_promotion | 促销方案表 | xly_erp_marketing_db | marketing-svc |
| 41 | mkt_coupon | 优惠券模板表 | xly_erp_marketing_db | marketing-svc |
| 42 | mkt_coupon_record | 优惠券记录表 | xly_erp_marketing_db | marketing-svc |
| 43 | mkt_activity | 活动表 | xly_erp_marketing_db | marketing-svc |
| 44 | rpt_report_template | 报表模板表 | xly_erp_system_db | report-svc |
| 45 | rpt_data_cache | 报表数据缓存表 | xly_erp_system_db | report-svc |
| 46 | rpt_report_config | 报表配置表 | xly_erp_system_db | report-svc |
| 47 | rpt_export_record | 导出记录表 | xly_erp_system_db | report-svc |

---

## 四、表间关系

### 4.1 跨服务引用关系

> 以下为逻辑引用关系，实际通过API调用，非数据库外键约束。

| 引用方表 | 被引用表 | 引用字段 | 关系 |
|----------|----------|----------|------|
| sys_user | mst_organization | org_id | N:1 |
| mst_vehicle | mst_warehouse | warehouse_id | N:1 |
| crm_customer | sys_user | salesperson_id | N:1 |
| crm_visit | crm_customer | customer_id | N:1 |
| crm_visit | sys_user | salesperson_id | N:1 |
| crm_complaint | crm_customer | customer_id | N:1 |
| ord_sales_order | crm_customer | customer_id | N:1 |
| ord_sales_order | sys_user | salesperson_id | N:1 |
| ord_sales_order | mst_warehouse | warehouse_id | N:1 |
| ord_sales_order_item | mst_product_sku | sku_id | N:1 |
| ord_purchase_order | mst_supplier | supplier_id | N:1 |
| ord_purchase_order | mst_warehouse | warehouse_id | N:1 |
| wms_inbound | mst_warehouse | warehouse_id | N:1 |
| wms_inbound | mst_supplier | supplier_id | N:1 |
| wms_inbound_item | mst_product_sku | sku_id | N:1 |
| wms_outbound | mst_warehouse | warehouse_id | N:1 |
| wms_outbound_item | mst_product_sku | sku_id | N:1 |
| wms_inventory | mst_warehouse | warehouse_id | N:1 |
| wms_inventory | mst_product_sku | sku_id | N:1 |
| wms_delivery | mst_warehouse | warehouse_id | N:1 |
| wms_delivery | mst_vehicle | vehicle_id | N:1 |
| fin_receivable | crm_customer | customer_id | N:1 |
| fin_payable | mst_supplier | supplier_id | N:1 |

### 4.2 服务内部关系

#### system-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| sys_user | sys_user_role | 1:N |
| sys_role | sys_user_role | 1:N |
| sys_role | sys_role_permission | 1:N |
| sys_permission | sys_role_permission | 1:N |
| sys_menu | sys_menu | 自关联(树形) |
| sys_permission | sys_permission | 自关联(树形) |

#### basics-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| mst_organization | mst_organization | 自关联(树形) |
| mst_product_category | mst_product_category | 自关联(树形) |
| mst_product_category | mst_product | 1:N |
| mst_product | mst_product_sku | 1:N |
| mst_warehouse | mst_vehicle | 1:N |

#### crm-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| crm_customer | crm_contact | 1:N |
| crm_customer | crm_visit | 1:N |
| crm_customer | crm_complaint | 1:N |

#### order-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| ord_sales_order | ord_sales_order_item | 1:N |
| ord_sales_order | ord_return_order | 1:N |
| ord_purchase_order | ord_purchase_order_item | 1:N |

#### wms-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| wms_inbound | wms_inbound_item | 1:N |
| wms_outbound | wms_outbound_item | 1:N |

#### finance-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| fin_voucher | fin_voucher_entry | 1:N |

#### marketing-svc

| 主表 | 从表 | 关系 |
|------|------|------|
| mkt_activity | mkt_promotion | 1:N |
| mkt_promotion | mkt_coupon | 1:N |
| mkt_coupon | mkt_coupon_record | 1:N |

---

## 五、公共字段规范

### 5.1 必选公共字段

所有业务表必须包含以下字段：

```sql
id              BIGINT          NOT NULL,   -- 主键，Snowflake ID
created_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- 创建时间
created_by      BIGINT          NULL,       -- 创建人ID
updated_at      TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,  -- 更新时间
updated_by      BIGINT          NULL,       -- 更新人ID
is_deleted      SMALLINT        NOT NULL DEFAULT 0,  -- 删除标记
version         BIGINT          NOT NULL DEFAULT 0   -- 乐观锁版本号
```

### 5.2 可选公共字段

| 字段名 | 类型 | 说明 |
|--------|------|------|
| tenant_id | BIGINT | 租户ID（多租户系统） |
| company_id | BIGINT | 公司ID |
| remark | VARCHAR(500) | 备注 |
| ext_json | JSONB | 扩展字段 |

---

## 六、数据类型规范

| 数据类型 | 使用场景 | 示例 |
|----------|----------|------|
| BIGINT | 主键、外键、数量 | id, customer_id, quantity |
| VARCHAR(n) | 短文本 | 编码、名称、电话 |
| TEXT | 长文本 | 描述、内容、参数 |
| DECIMAL(18,4) | 金额、单价 | amount, price |
| DECIMAL(18,2) | 大额金额 | 总金额 |
| DECIMAL(10,2) | 小额金额、面积 | 运费、面积 |
| DECIMAL(10,7) | 经纬度 | latitude, longitude |
| SMALLINT | 状态、类型、标记 | status, type, is_deleted |
| INT | 数量、排序 | count, sort_order |
| DATE | 日期 | order_date, delivery_date |
| TIMESTAMP | 时间 | created_at, operation_time |
| JSONB | JSON数据 | rule_config, photos |

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-31 | Qoder | 初始版本 |
