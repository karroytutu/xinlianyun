# SQL 设计文档

> **文档版本**：V1.0
> **编制日期**：2026-03-31
> **适用范围**：快消品供应链ERP系统数据库设计

---

## 一、文档概述

本目录包含ERP系统所有数据库表的设计文档，汇总各服务数据模型设计中定义的表结构，并规划Flyway迁移脚本的执行计划。

### 1.1 文档清单

| 文档名称 | 说明 |
|----------|------|
| [README.md](./README.md) | 文档索引和说明（本文档） |
| [table-summary.md](./table-summary.md) | 全部表汇总清单 |
| [migration-plan.md](./migration-plan.md) | Flyway迁移计划 |

### 1.2 相关文档

| 文档 | 路径 | 说明 |
|------|------|------|
| 架构规范 | [.qoder/rules/erp-architecture-spec.md](../../.qoder/rules/erp-architecture-spec.md) | 系统架构设计规范 |
| 业务流程总览 | [phase3-service-design/01-business-process-overview.md](../phase3-service-design/01-business-process-overview.md) | 业务流程设计 |
| 服务接口契约 | [phase3-service-design/00-service-interface-contract.md](../phase3-service-design/00-service-interface-contract.md) | 服务间接口定义 |

---

## 二、数据库概览

### 2.1 数据库清单

| 序号 | 数据库名 | 服务 | 表数量 | 说明 |
|------|----------|------|--------|------|
| 1 | xly_erp_system_db | system-svc, report-svc | 11 | 系统管理 + 报表缓存 |
| 2 | xly_erp_basics_db | basics-svc | 7 | 基础资料 |
| 3 | xly_erp_crm_db | crm-svc | 4 | 客户关系管理 |
| 4 | xly_erp_order_db | order-svc | 5 | 订单管理 |
| 5 | xly_erp_wms_db | wms-svc | 8 | 仓储物流 |
| 6 | xly_erp_finance_db | finance-svc | 8 | 财务管理 |
| 7 | xly_erp_marketing_db | marketing-svc | 4 | 营销管理 |
| **合计** | **7个数据库** | **8个服务** | **47张表** | |

### 2.2 数据库关系图

```
                                    ┌─────────────────────────────────────────────────────────────┐
                                    │                      xly_erp_system_db                      │
                                    │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐   │
                                    │  │ sys_user │ │ sys_role │ │sys_menu  │ │rpt_report_   │   │
                                    │  │ sys_user │ │sys_      │ │sys_      │ │template      │   │
                                    │  │ _role    │ │permission│ │operation │ │rpt_data_cache│   │
                                    │  │          │ │          │ │_log      │ │              │   │
                                    │  └──────────┘ └──────────┘ └──────────┘ └──────────────┘   │
                                    └───────────────────────────┬─────────────────────────────────┘
                                                                │
                    ┌───────────────────────────────────────────┼───────────────────────────────────────────┐
                    │                                           │                                           │
                    ▼                                           ▼                                           ▼
    ┌───────────────────────────────┐       ┌───────────────────────────────┐       ┌───────────────────────────────┐
    │     xly_erp_basics_db         │       │       xly_erp_crm_db           │       │     xly_erp_marketing_db       │
    │  ┌────────────────────────┐   │       │  ┌────────────────────────┐   │       │  ┌────────────────────────┐   │
    │  │ mst_organization       │   │       │  │ crm_customer           │   │       │  │ mkt_promotion          │   │
    │  │ mst_product_category   │   │       │  │ crm_contact            │   │       │  │ mkt_coupon             │   │
    │  │ mst_product            │   │       │  │ crm_visit              │   │       │  │ mkt_coupon_record      │   │
    │  │ mst_product_sku        │   │       │  │ crm_complaint          │   │       │  │ mkt_activity           │   │
    │  │ mst_supplier           │   │       │  └────────────────────────┘   │       │  └────────────────────────┘   │
    │  │ mst_warehouse          │   │       └───────────────────────────────┘       └───────────────────────────────┘
    │  │ mst_vehicle            │   │
    │  └────────────────────────┘   │
    └───────────────┬───────────────┘
                    │
        ┌───────────┼───────────┐
        │           │           │
        ▼           ▼           ▼
┌───────────────┐ ┌───────────────┐ ┌───────────────┐
│xly_erp_order_db│ │ xly_erp_wms_db │ │xly_erp_finance_db│
│ ┌───────────┐ │ │ ┌───────────┐ │ │ ┌───────────────┐ │
│ │ord_sales_ │ │ │ │wms_inbound│ │ │ │fin_receivable │ │
│ │order      │ │ │ │wms_outbound│ │ │fin_payable    │ │
│ │ord_sales_ │ │ │ │wms_inventory│ │ │fin_receipt    │ │
│ │order_item │ │ │ │wms_delivery│ │ │fin_payment    │ │
│ │ord_purchase│ │ │ │...        │ │ │fin_voucher    │ │
│ │_order     │ │ │ └───────────┘ │ │ │fin_voucher_   │ │
│ │ord_return_│ │ └───────────────┘ │ │entry          │ │
│ │order      │ │                   │ │fin_account    │ │
│ └───────────┘ │                   │ │fin_settlement_│ │
└───────────────┘                   │ │log            │ │
                                    │ └───────────────┘ │
                                    └───────────────────┘
```

---

## 三、设计规范

### 3.1 表命名规范

```
命名格式: {模块前缀}_{业务实体}

模块前缀:
- sys_: 系统管理
- mst_: 主数据/基础资料
- crm_: 客户关系管理
- ord_: 订单管理
- wms_: 仓储物流
- fin_: 财务管理
- mkt_: 营销管理
- rpt_: 报表服务
```

### 3.2 主键策略

采用 **Snowflake 算法** 生成分布式唯一ID：

| 属性 | 值 |
|------|-----|
| 类型 | BIGINT |
| 长度 | 64位 |
| 结构 | 符号位(1) + 时间戳(41) + 机器ID(10) + 序列号(12) |

### 3.3 公共字段

所有业务表必须包含以下公共字段：

| 字段名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| id | BIGINT | Snowflake ID | 主键 |
| created_at | TIMESTAMP | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | 创建人ID |
| updated_at | TIMESTAMP | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | 更新人ID |
| is_deleted | SMALLINT | 0 | 删除标记(0/1) |
| version | BIGINT | 0 | 乐观锁版本号 |

### 3.4 软删除策略

所有业务表采用软删除机制：
- `is_deleted = 0`：未删除
- `is_deleted = 1`：已删除

---

## 四、服务数据模型文档索引

| 服务 | 数据模型文档 | 数据库 |
|------|-------------|--------|
| system-svc | [data-model.md](../phase3-service-design/system-svc/data-model.md) | xly_erp_system_db |
| basics-svc | [data-model.md](../phase3-service-design/basics-svc/data-model.md) | xly_erp_basics_db |
| crm-svc | [data-model.md](../phase3-service-design/crm-svc/data-model.md) | xly_erp_crm_db |
| order-svc | [data-model.md](../phase3-service-design/order-svc/data-model.md) | xly_erp_order_db |
| wms-svc | [data-model.md](../phase3-service-design/wms-svc/data-model.md) | xly_erp_wms_db |
| finance-svc | [data-model.md](../phase3-service-design/finance-svc/data-model.md) | xly_erp_finance_db |
| marketing-svc | [data-model.md](../phase3-service-design/marketing-svc/data-model.md) | xly_erp_marketing_db |
| report-svc | [data-model.md](../phase3-service-design/report-svc/data-model.md) | xly_erp_system_db |

---

## 五、快速导航

- [表汇总清单](./table-summary.md) - 查看全部47张表的详细信息
- [Flyway迁移计划](./migration-plan.md) - 数据库迁移脚本规划

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-31 | Qoder | 初始版本 |
