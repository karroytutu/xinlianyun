# finance-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统财务服务

---

## 1. 数据库概述

### 1.1 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_finance_db |
| Schema | public（生产）/ dev（开发） |
| 表数量 | 8张 |
| ORM框架 | MyBatis-Plus |

### 1.2 表清单

| 序号 | 表名 | 中文名称 | 说明 |
|------|------|----------|------|
| 1 | fin_receivable | 应收账款表 | 应收账款主表 |
| 2 | fin_payable | 应付账款表 | 应付账款主表 |
| 3 | fin_receipt | 收款单表 | 收款单主表 |
| 4 | fin_payment | 付款单表 | 付款单主表 |
| 5 | fin_voucher | 会计凭证表 | 会计凭证主表 |
| 6 | fin_voucher_entry | 凭证分录表 | 凭证明细 |
| 7 | fin_account | 财务账户表 | 银行/现金账户 |
| 8 | fin_settlement_log | 核销日志表 | 核销流水记录 |

### 1.3 表关系图

```
                              ┌─────────────────────┐
                              │     crm-svc         │
                              │  (crm_customer)     │
                              └──────────┬──────────┘
                                         │
                                         ▼
┌──────────────────┐           ┌──────────────────┐
│ fin_receivable   │◀──────────│   fin_receipt    │
│   (应收账款)      │  核销     │    (收款单)       │
└──────────────────┘           └──────────────────┘
                                        │
                                        │ 核销记录
                                        ▼
                              ┌──────────────────┐
                              │fin_settlement_log│
                              │   (核销日志)      │
                              └──────────────────┘
                                        │
                              ┌──────────────────┐
                              │   fin_voucher    │◀─────────────────────┐
                              │   (会计凭证)      │                      │
                              └────────┬─────────┘                      │
                                       │ 1:N                            │
                                       ▼                                │
                              ┌──────────────────┐                      │
                              │fin_voucher_entry │                      │
                              │   (凭证分录)      │                      │
                              └──────────────────┘                      │
                                                                       │
┌──────────────────┐           ┌──────────────────┐                    │
│ fin_payable      │◀──────────│   fin_payment    │────────────────────┘
│   (应付账款)      │  核销     │    (付款单)       │
└──────────────────┘           └──────────────────┘
                                        │
                                        │ 关联账户
                                        ▼
                              ┌──────────────────┐
                              │   fin_account    │
                              │   (财务账户)      │
                              └──────────────────┘
                                        ▲
                                        │
                              ┌──────────────────┐
                              │   basics-svc     │
                              │ (mst_supplier)   │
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

### 3.1 fin_receivable 应收账款表

**表说明**：应收账款主表，记录客户应收账款信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| receivable_no | VARCHAR(30) | NO | - | 应收编号，唯一 |
| customer_id | BIGINT | NO | - | 客户ID（关联crm_customer） |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| order_id | BIGINT | NO | - | 来源订单ID |
| order_no | VARCHAR(30) | NO | - | 来源订单编号 |
| outbound_id | BIGINT | YES | NULL | 出库单ID |
| outbound_no | VARCHAR(30) | YES | NULL | 出库单编号 |
| receivable_type | SMALLINT | NO | - | 应收类型：1-销售应收 2-退货冲抵 3-其他应收 |
| original_amount | DECIMAL(18,2) | NO | - | 原始金额 |
| received_amount | DECIMAL(18,2) | NO | 0 | 已收金额 |
| remaining_amount | DECIMAL(18,2) | NO | - | 剩余金额 |
| discount_amount | DECIMAL(18,2) | NO | 0 | 优惠/减免金额 |
| status | SMALLINT | NO | 1 | 状态：1-待收款 2-部分收款 3-已完成 4-已逾期 5-已核销 |
| billing_date | DATE | NO | - | 开票日期 |
| due_date | DATE | NO | - | 到期日期 |
| overdue_days | INT | NO | 0 | 逾期天数 |
| settled_at | TIMESTAMP | YES | NULL | 结清时间 |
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
| pk_fin_receivable | PRIMARY | id | 主键索引 |
| uk_fin_receivable_no | UNIQUE | receivable_no | 应收编号唯一索引 |
| idx_fin_receivable_customer_id | INDEX | customer_id | 客户ID索引 |
| idx_fin_receivable_order_id | INDEX | order_id | 订单ID索引 |
| idx_fin_receivable_status | INDEX | status | 状态索引 |
| idx_fin_receivable_due_date | INDEX | due_date | 到期日索引 |
| idx_fin_receivable_billing_date | INDEX | billing_date | 开票日期索引 |

**应收类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 销售应收 |
| 2 | 退货冲抵 |
| 3 | 其他应收 |

**应收状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 待收款 |
| 2 | 部分收款 |
| 3 | 已完成 |
| 4 | 已逾期 |
| 5 | 已核销 |

---

### 3.2 fin_payable 应付账款表

**表说明**：应付账款主表，记录供应商应付账款信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| payable_no | VARCHAR(30) | NO | - | 应付编号，唯一 |
| supplier_id | BIGINT | NO | - | 供应商ID（关联mst_supplier） |
| supplier_name | VARCHAR(200) | YES | NULL | 供应商名称（冗余） |
| order_id | BIGINT | NO | - | 来源采购订单ID |
| order_no | VARCHAR(30) | NO | - | 来源订单编号 |
| inbound_id | BIGINT | YES | NULL | 入库单ID |
| inbound_no | VARCHAR(30) | YES | NULL | 入库单编号 |
| payable_type | SMALLINT | NO | - | 应付类型：1-采购应付 2-退货冲抵 3-其他应付 |
| original_amount | DECIMAL(18,2) | NO | - | 原始金额 |
| paid_amount | DECIMAL(18,2) | NO | 0 | 已付金额 |
| remaining_amount | DECIMAL(18,2) | NO | - | 剩余金额 |
| discount_amount | DECIMAL(18,2) | NO | 0 | 优惠/减免金额 |
| status | SMALLINT | NO | 1 | 状态：1-待付款 2-部分付款 3-已完成 4-已逾期 5-已核销 |
| billing_date | DATE | NO | - | 入账日期 |
| due_date | DATE | NO | - | 到期日期 |
| overdue_days | INT | NO | 0 | 逾期天数 |
| settled_at | TIMESTAMP | YES | NULL | 结清时间 |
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
| pk_fin_payable | PRIMARY | id | 主键索引 |
| uk_fin_payable_no | UNIQUE | payable_no | 应付编号唯一索引 |
| idx_fin_payable_supplier_id | INDEX | supplier_id | 供应商ID索引 |
| idx_fin_payable_order_id | INDEX | order_id | 订单ID索引 |
| idx_fin_payable_status | INDEX | status | 状态索引 |
| idx_fin_payable_due_date | INDEX | due_date | 到期日索引 |

**应付类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 采购应付 |
| 2 | 退货冲抵 |
| 3 | 其他应付 |

**应付状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 待付款 |
| 2 | 部分付款 |
| 3 | 已完成 |
| 4 | 已逾期 |
| 5 | 已核销 |

---

### 3.3 fin_receipt 收款单表

**表说明**：收款单主表，记录客户收款信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| receipt_no | VARCHAR(30) | NO | - | 收款单号，唯一 |
| customer_id | BIGINT | NO | - | 客户ID |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| receipt_type | SMALLINT | NO | - | 收款类型：1-正常收款 2-预收款 3-保证金 |
| receipt_method | SMALLINT | NO | - | 收款方式：1-现金 2-银行转账 3-微信 4-支付宝 5-支票 |
| account_id | BIGINT | YES | NULL | 收款账户ID（关联fin_account） |
| account_name | VARCHAR(100) | YES | NULL | 收款账户名称 |
| total_amount | DECIMAL(18,2) | NO | - | 收款总金额 |
| settled_amount | DECIMAL(18,2) | NO | 0 | 已核销金额 |
| unsettled_amount | DECIMAL(18,2) | NO | - | 未核销金额 |
| status | SMALLINT | NO | 1 | 状态：1-待审核 2-已审核 3-已核销 4-已取消 |
| receipt_date | DATE | NO | - | 收款日期 |
| voucher_id | BIGINT | YES | NULL | 关联凭证ID |
| voucher_no | VARCHAR(30) | YES | NULL | 关联凭证编号 |
| approved_at | TIMESTAMP | YES | NULL | 审核时间 |
| approved_by | BIGINT | YES | NULL | 审核人ID |
| settled_at | TIMESTAMP | YES | NULL | 核销完成时间 |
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
| pk_fin_receipt | PRIMARY | id | 主键索引 |
| uk_fin_receipt_no | UNIQUE | receipt_no | 收款单号唯一索引 |
| idx_fin_receipt_customer_id | INDEX | customer_id | 客户ID索引 |
| idx_fin_receipt_status | INDEX | status | 状态索引 |
| idx_fin_receipt_date | INDEX | receipt_date | 收款日期索引 |

**收款类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 正常收款 |
| 2 | 预收款 |
| 3 | 保证金 |

**收款方式枚举**：

| 值 | 说明 |
|----|------|
| 1 | 现金 |
| 2 | 银行转账 |
| 3 | 微信支付 |
| 4 | 支付宝 |
| 5 | 支票 |

**收款单状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 待审核 |
| 2 | 已审核 |
| 3 | 已核销 |
| 4 | 已取消 |

---

### 3.4 fin_payment 付款单表

**表说明**：付款单主表，记录供应商付款信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| payment_no | VARCHAR(30) | NO | - | 付款单号，唯一 |
| supplier_id | BIGINT | NO | - | 供应商ID |
| supplier_name | VARCHAR(200) | YES | NULL | 供应商名称（冗余） |
| payment_type | SMALLINT | NO | - | 付款类型：1-正常付款 2-预付款 3-保证金 |
| payment_method | SMALLINT | NO | - | 付款方式：1-现金 2-银行转账 3-支票 |
| account_id | BIGINT | YES | NULL | 付款账户ID（关联fin_account） |
| account_name | VARCHAR(100) | YES | NULL | 付款账户名称 |
| total_amount | DECIMAL(18,2) | NO | - | 付款总金额 |
| settled_amount | DECIMAL(18,2) | NO | 0 | 已核销金额 |
| unsettled_amount | DECIMAL(18,2) | NO | - | 未核销金额 |
| status | SMALLINT | NO | 1 | 状态：1-草稿 2-待审批 3-已审批 4-已付款 5-已核销 6-已取消 |
| payment_date | DATE | YES | NULL | 付款日期 |
| voucher_id | BIGINT | YES | NULL | 关联凭证ID |
| voucher_no | VARCHAR(30) | YES | NULL | 关联凭证编号 |
| submitted_at | TIMESTAMP | YES | NULL | 提交审批时间 |
| approved_at | TIMESTAMP | YES | NULL | 审批时间 |
| approved_by | BIGINT | YES | NULL | 审批人ID |
| paid_at | TIMESTAMP | YES | NULL | 付款时间 |
| settled_at | TIMESTAMP | YES | NULL | 核销完成时间 |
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
| pk_fin_payment | PRIMARY | id | 主键索引 |
| uk_fin_payment_no | UNIQUE | payment_no | 付款单号唯一索引 |
| idx_fin_payment_supplier_id | INDEX | supplier_id | 供应商ID索引 |
| idx_fin_payment_status | INDEX | status | 状态索引 |
| idx_fin_payment_date | INDEX | payment_date | 付款日期索引 |

**付款类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 正常付款 |
| 2 | 预付款 |
| 3 | 保证金 |

**付款方式枚举**：

| 值 | 说明 |
|----|------|
| 1 | 现金 |
| 2 | 银行转账 |
| 3 | 支票 |

**付款单状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 草稿 |
| 2 | 待审批 |
| 3 | 已审批 |
| 4 | 已付款 |
| 5 | 已核销 |
| 6 | 已取消 |

---

### 3.5 fin_voucher 会计凭证表

**表说明**：会计凭证主表，记录财务凭证信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| voucher_no | VARCHAR(30) | NO | - | 凭证编号，唯一 |
| voucher_type | SMALLINT | NO | - | 凭证类型：1-收款凭证 2-付款凭证 3-转账凭证 4-销售凭证 5-采购凭证 |
| voucher_date | DATE | NO | - | 凭证日期 |
| accounting_period | VARCHAR(7) | NO | - | 会计期间，格式YYYY-MM |
| source_type | VARCHAR(50) | YES | NULL | 来源类型（RECEIPT/PAYMENT/OUTBOUND/INBOUND等） |
| source_id | BIGINT | YES | NULL | 来源单据ID |
| source_no | VARCHAR(30) | YES | NULL | 来源单据编号 |
| total_debit | DECIMAL(18,2) | NO | 0 | 借方合计 |
| total_credit | DECIMAL(18,2) | NO | 0 | 贷方合计 |
| entry_count | INT | NO | 0 | 分录数量 |
| status | SMALLINT | NO | 1 | 状态：1-待审核 2-已审核 3-已过账 4-已作废 |
| description | VARCHAR(500) | YES | NULL | 摘要 |
| approved_at | TIMESTAMP | YES | NULL | 审核时间 |
| approved_by | BIGINT | YES | NULL | 审核人ID |
| posted_at | TIMESTAMP | YES | NULL | 过账时间 |
| voided_at | TIMESTAMP | YES | NULL | 作废时间 |
| voided_by | BIGINT | YES | NULL | 作废人ID |
| void_reason | VARCHAR(200) | YES | NULL | 作废原因 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_fin_voucher | PRIMARY | id | 主键索引 |
| uk_fin_voucher_no | UNIQUE | voucher_no | 凭证编号唯一索引 |
| idx_fin_voucher_type | INDEX | voucher_type | 凭证类型索引 |
| idx_fin_voucher_date | INDEX | voucher_date | 凭证日期索引 |
| idx_fin_voucher_period | INDEX | accounting_period | 会计期间索引 |
| idx_fin_voucher_source | INDEX | source_type, source_id | 来源索引 |
| idx_fin_voucher_status | INDEX | status | 状态索引 |

**凭证类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 收款凭证 |
| 2 | 付款凭证 |
| 3 | 转账凭证 |
| 4 | 销售凭证 |
| 5 | 采购凭证 |

**凭证状态枚举**：

| 值 | 说明 |
|----|------|
| 1 | 待审核 |
| 2 | 已审核 |
| 3 | 已过账 |
| 4 | 已作废 |

---

### 3.6 fin_voucher_entry 凭证分录表

**表说明**：凭证分录明细表，记录每条凭证的借贷分录。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| voucher_id | BIGINT | NO | - | 凭证ID（关联fin_voucher） |
| voucher_no | VARCHAR(30) | NO | - | 凭证编号（冗余） |
| entry_no | INT | NO | - | 分录序号 |
| account_code | VARCHAR(50) | NO | - | 科目编码 |
| account_name | VARCHAR(100) | NO | - | 科目名称 |
| debit_amount | DECIMAL(18,2) | NO | 0 | 借方金额 |
| credit_amount | DECIMAL(18,2) | NO | 0 | 贷方金额 |
| currency | VARCHAR(10) | NO | CNY | 币种 |
| exchange_rate | DECIMAL(18,6) | NO | 1 | 汇率 |
| original_amount | DECIMAL(18,2) | NO | 0 | 原币金额 |
| customer_id | BIGINT | YES | NULL | 往来客户ID |
| supplier_id | BIGINT | YES | NULL | 往来供应商ID |
| description | VARCHAR(200) | YES | NULL | 摘要 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_fin_voucher_entry | PRIMARY | id | 主键索引 |
| idx_fin_voucher_entry_voucher_id | INDEX | voucher_id | 凭证ID索引 |
| idx_fin_voucher_entry_account | INDEX | account_code | 科目编码索引 |

---

### 3.7 fin_account 财务账户表

**表说明**：财务账户表，记录公司的银行账户和现金账户。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| account_code | VARCHAR(30) | NO | - | 账户编码，唯一 |
| account_name | VARCHAR(100) | NO | - | 账户名称 |
| account_type | SMALLINT | NO | - | 账户类型：1-银行账户 2-现金账户 3-第三方支付 |
| bank_name | VARCHAR(100) | YES | NULL | 银行名称 |
| bank_account | VARCHAR(50) | YES | NULL | 银行账号 |
| currency | VARCHAR(10) | NO | CNY | 币种 |
| balance | DECIMAL(18,2) | NO | 0 | 当前余额 |
| status | SMALLINT | NO | 1 | 状态：1-启用 0-禁用 |
| is_default | SMALLINT | NO | 0 | 是否默认账户：1-是 0-否 |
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
| pk_fin_account | PRIMARY | id | 主键索引 |
| uk_fin_account_code | UNIQUE | account_code | 账户编码唯一索引 |
| idx_fin_account_type | INDEX | account_type | 账户类型索引 |
| idx_fin_account_status | INDEX | status | 状态索引 |

**账户类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 银行账户 |
| 2 | 现金账户 |
| 3 | 第三方支付 |

---

### 3.8 fin_settlement_log 核销日志表

**表说明**：核销日志表，记录应收应付核销记录。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| settlement_no | VARCHAR(30) | NO | - | 核销流水号 |
| settlement_type | SMALLINT | NO | - | 核销类型：1-收款核销 2-付款核销 3-冲抵核销 |
| receivable_id | BIGINT | YES | NULL | 应收账款ID |
| payable_id | BIGINT | YES | NULL | 应付账款ID |
| receipt_id | BIGINT | YES | NULL | 收款单ID |
| payment_id | BIGINT | YES | NULL | 付款单ID |
| settlement_amount | DECIMAL(18,2) | NO | - | 核销金额 |
| before_amount | DECIMAL(18,2) | NO | - | 核销前余额 |
| after_amount | DECIMAL(18,2) | NO | - | 核销后余额 |
| settlement_date | DATE | NO | - | 核销日期 |
| remark | VARCHAR(500) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_fin_settlement_log | PRIMARY | id | 主键索引 |
| uk_fin_settlement_log_no | UNIQUE | settlement_no | 核销流水号唯一索引 |
| idx_fin_settlement_receivable | INDEX | receivable_id | 应收ID索引 |
| idx_fin_settlement_payable | INDEX | payable_id | 应付ID索引 |
| idx_fin_settlement_date | INDEX | settlement_date | 核销日期索引 |

**核销类型枚举**：

| 值 | 说明 |
|----|------|
| 1 | 收款核销 |
| 2 | 付款核销 |
| 3 | 冲抵核销 |

---

## 4. DDL脚本

### 4.1 创建表语句

```sql
-- ============================================
-- 财务服务表结构
-- 数据库：xly_erp_finance_db
-- 创建日期：2026-03-30
-- ============================================

-- 1. 应收账款表
CREATE TABLE fin_receivable (
    id BIGINT NOT NULL,
    receivable_no VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    order_id BIGINT NOT NULL,
    order_no VARCHAR(30) NOT NULL,
    outbound_id BIGINT,
    outbound_no VARCHAR(30),
    receivable_type SMALLINT NOT NULL,
    original_amount DECIMAL(18,2) NOT NULL,
    received_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    remaining_amount DECIMAL(18,2) NOT NULL,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    billing_date DATE NOT NULL,
    due_date DATE NOT NULL,
    overdue_days INT NOT NULL DEFAULT 0,
    settled_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_receivable PRIMARY KEY (id),
    CONSTRAINT uk_fin_receivable_no UNIQUE (receivable_no)
);

CREATE INDEX idx_fin_receivable_customer_id ON fin_receivable (customer_id);
CREATE INDEX idx_fin_receivable_order_id ON fin_receivable (order_id);
CREATE INDEX idx_fin_receivable_status ON fin_receivable (status);
CREATE INDEX idx_fin_receivable_due_date ON fin_receivable (due_date);
CREATE INDEX idx_fin_receivable_billing_date ON fin_receivable (billing_date);

COMMENT ON TABLE fin_receivable IS '应收账款表';
COMMENT ON COLUMN fin_receivable.id IS '主键ID';
COMMENT ON COLUMN fin_receivable.receivable_no IS '应收编号';
COMMENT ON COLUMN fin_receivable.customer_id IS '客户ID';
COMMENT ON COLUMN fin_receivable.customer_name IS '客户名称';
COMMENT ON COLUMN fin_receivable.order_id IS '来源订单ID';
COMMENT ON COLUMN fin_receivable.order_no IS '来源订单编号';
COMMENT ON COLUMN fin_receivable.outbound_id IS '出库单ID';
COMMENT ON COLUMN fin_receivable.outbound_no IS '出库单编号';
COMMENT ON COLUMN fin_receivable.receivable_type IS '应收类型：1-销售应收 2-退货冲抵 3-其他应收';
COMMENT ON COLUMN fin_receivable.original_amount IS '原始金额';
COMMENT ON COLUMN fin_receivable.received_amount IS '已收金额';
COMMENT ON COLUMN fin_receivable.remaining_amount IS '剩余金额';
COMMENT ON COLUMN fin_receivable.discount_amount IS '优惠/减免金额';
COMMENT ON COLUMN fin_receivable.status IS '状态：1-待收款 2-部分收款 3-已完成 4-已逾期 5-已核销';
COMMENT ON COLUMN fin_receivable.billing_date IS '开票日期';
COMMENT ON COLUMN fin_receivable.due_date IS '到期日期';
COMMENT ON COLUMN fin_receivable.overdue_days IS '逾期天数';
COMMENT ON COLUMN fin_receivable.settled_at IS '结清时间';
COMMENT ON COLUMN fin_receivable.remark IS '备注';

-- 2. 应付账款表
CREATE TABLE fin_payable (
    id BIGINT NOT NULL,
    payable_no VARCHAR(30) NOT NULL,
    supplier_id BIGINT NOT NULL,
    supplier_name VARCHAR(200),
    order_id BIGINT NOT NULL,
    order_no VARCHAR(30) NOT NULL,
    inbound_id BIGINT,
    inbound_no VARCHAR(30),
    payable_type SMALLINT NOT NULL,
    original_amount DECIMAL(18,2) NOT NULL,
    paid_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    remaining_amount DECIMAL(18,2) NOT NULL,
    discount_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    billing_date DATE NOT NULL,
    due_date DATE NOT NULL,
    overdue_days INT NOT NULL DEFAULT 0,
    settled_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_payable PRIMARY KEY (id),
    CONSTRAINT uk_fin_payable_no UNIQUE (payable_no)
);

CREATE INDEX idx_fin_payable_supplier_id ON fin_payable (supplier_id);
CREATE INDEX idx_fin_payable_order_id ON fin_payable (order_id);
CREATE INDEX idx_fin_payable_status ON fin_payable (status);
CREATE INDEX idx_fin_payable_due_date ON fin_payable (due_date);

COMMENT ON TABLE fin_payable IS '应付账款表';
COMMENT ON COLUMN fin_payable.id IS '主键ID';
COMMENT ON COLUMN fin_payable.payable_no IS '应付编号';
COMMENT ON COLUMN fin_payable.supplier_id IS '供应商ID';
COMMENT ON COLUMN fin_payable.supplier_name IS '供应商名称';
COMMENT ON COLUMN fin_payable.order_id IS '来源采购订单ID';
COMMENT ON COLUMN fin_payable.order_no IS '来源订单编号';
COMMENT ON COLUMN fin_payable.inbound_id IS '入库单ID';
COMMENT ON COLUMN fin_payable.inbound_no IS '入库单编号';
COMMENT ON COLUMN fin_payable.payable_type IS '应付类型：1-采购应付 2-退货冲抵 3-其他应付';
COMMENT ON COLUMN fin_payable.original_amount IS '原始金额';
COMMENT ON COLUMN fin_payable.paid_amount IS '已付金额';
COMMENT ON COLUMN fin_payable.remaining_amount IS '剩余金额';
COMMENT ON COLUMN fin_payable.discount_amount IS '优惠/减免金额';
COMMENT ON COLUMN fin_payable.status IS '状态：1-待付款 2-部分付款 3-已完成 4-已逾期 5-已核销';
COMMENT ON COLUMN fin_payable.billing_date IS '入账日期';
COMMENT ON COLUMN fin_payable.due_date IS '到期日期';
COMMENT ON COLUMN fin_payable.overdue_days IS '逾期天数';
COMMENT ON COLUMN fin_payable.settled_at IS '结清时间';
COMMENT ON COLUMN fin_payable.remark IS '备注';

-- 3. 收款单表
CREATE TABLE fin_receipt (
    id BIGINT NOT NULL,
    receipt_no VARCHAR(30) NOT NULL,
    customer_id BIGINT NOT NULL,
    customer_name VARCHAR(200),
    receipt_type SMALLINT NOT NULL,
    receipt_method SMALLINT NOT NULL,
    account_id BIGINT,
    account_name VARCHAR(100),
    total_amount DECIMAL(18,2) NOT NULL,
    settled_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    unsettled_amount DECIMAL(18,2) NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    receipt_date DATE NOT NULL,
    voucher_id BIGINT,
    voucher_no VARCHAR(30),
    approved_at TIMESTAMP,
    approved_by BIGINT,
    settled_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_receipt PRIMARY KEY (id),
    CONSTRAINT uk_fin_receipt_no UNIQUE (receipt_no)
);

CREATE INDEX idx_fin_receipt_customer_id ON fin_receipt (customer_id);
CREATE INDEX idx_fin_receipt_status ON fin_receipt (status);
CREATE INDEX idx_fin_receipt_date ON fin_receipt (receipt_date);

COMMENT ON TABLE fin_receipt IS '收款单表';
COMMENT ON COLUMN fin_receipt.id IS '主键ID';
COMMENT ON COLUMN fin_receipt.receipt_no IS '收款单号';
COMMENT ON COLUMN fin_receipt.customer_id IS '客户ID';
COMMENT ON COLUMN fin_receipt.customer_name IS '客户名称';
COMMENT ON COLUMN fin_receipt.receipt_type IS '收款类型：1-正常收款 2-预收款 3-保证金';
COMMENT ON COLUMN fin_receipt.receipt_method IS '收款方式：1-现金 2-银行转账 3-微信 4-支付宝 5-支票';
COMMENT ON COLUMN fin_receipt.account_id IS '收款账户ID';
COMMENT ON COLUMN fin_receipt.account_name IS '收款账户名称';
COMMENT ON COLUMN fin_receipt.total_amount IS '收款总金额';
COMMENT ON COLUMN fin_receipt.settled_amount IS '已核销金额';
COMMENT ON COLUMN fin_receipt.unsettled_amount IS '未核销金额';
COMMENT ON COLUMN fin_receipt.status IS '状态：1-待审核 2-已审核 3-已核销 4-已取消';
COMMENT ON COLUMN fin_receipt.receipt_date IS '收款日期';
COMMENT ON COLUMN fin_receipt.voucher_id IS '关联凭证ID';
COMMENT ON COLUMN fin_receipt.voucher_no IS '关联凭证编号';
COMMENT ON COLUMN fin_receipt.approved_at IS '审核时间';
COMMENT ON COLUMN fin_receipt.approved_by IS '审核人ID';
COMMENT ON COLUMN fin_receipt.settled_at IS '核销完成时间';
COMMENT ON COLUMN fin_receipt.remark IS '备注';

-- 4. 付款单表
CREATE TABLE fin_payment (
    id BIGINT NOT NULL,
    payment_no VARCHAR(30) NOT NULL,
    supplier_id BIGINT NOT NULL,
    supplier_name VARCHAR(200),
    payment_type SMALLINT NOT NULL,
    payment_method SMALLINT NOT NULL,
    account_id BIGINT,
    account_name VARCHAR(100),
    total_amount DECIMAL(18,2) NOT NULL,
    settled_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    unsettled_amount DECIMAL(18,2) NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    payment_date DATE,
    voucher_id BIGINT,
    voucher_no VARCHAR(30),
    submitted_at TIMESTAMP,
    approved_at TIMESTAMP,
    approved_by BIGINT,
    paid_at TIMESTAMP,
    settled_at TIMESTAMP,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_payment PRIMARY KEY (id),
    CONSTRAINT uk_fin_payment_no UNIQUE (payment_no)
);

CREATE INDEX idx_fin_payment_supplier_id ON fin_payment (supplier_id);
CREATE INDEX idx_fin_payment_status ON fin_payment (status);
CREATE INDEX idx_fin_payment_date ON fin_payment (payment_date);

COMMENT ON TABLE fin_payment IS '付款单表';
COMMENT ON COLUMN fin_payment.id IS '主键ID';
COMMENT ON COLUMN fin_payment.payment_no IS '付款单号';
COMMENT ON COLUMN fin_payment.supplier_id IS '供应商ID';
COMMENT ON COLUMN fin_payment.supplier_name IS '供应商名称';
COMMENT ON COLUMN fin_payment.payment_type IS '付款类型：1-正常付款 2-预付款 3-保证金';
COMMENT ON COLUMN fin_payment.payment_method IS '付款方式：1-现金 2-银行转账 3-支票';
COMMENT ON COLUMN fin_payment.account_id IS '付款账户ID';
COMMENT ON COLUMN fin_payment.account_name IS '付款账户名称';
COMMENT ON COLUMN fin_payment.total_amount IS '付款总金额';
COMMENT ON COLUMN fin_payment.settled_amount IS '已核销金额';
COMMENT ON COLUMN fin_payment.unsettled_amount IS '未核销金额';
COMMENT ON COLUMN fin_payment.status IS '状态：1-草稿 2-待审批 3-已审批 4-已付款 5-已核销 6-已取消';
COMMENT ON COLUMN fin_payment.payment_date IS '付款日期';
COMMENT ON COLUMN fin_payment.voucher_id IS '关联凭证ID';
COMMENT ON COLUMN fin_payment.voucher_no IS '关联凭证编号';
COMMENT ON COLUMN fin_payment.submitted_at IS '提交审批时间';
COMMENT ON COLUMN fin_payment.approved_at IS '审批时间';
COMMENT ON COLUMN fin_payment.approved_by IS '审批人ID';
COMMENT ON COLUMN fin_payment.paid_at IS '付款时间';
COMMENT ON COLUMN fin_payment.settled_at IS '核销完成时间';
COMMENT ON COLUMN fin_payment.remark IS '备注';

-- 5. 会计凭证表
CREATE TABLE fin_voucher (
    id BIGINT NOT NULL,
    voucher_no VARCHAR(30) NOT NULL,
    voucher_type SMALLINT NOT NULL,
    voucher_date DATE NOT NULL,
    accounting_period VARCHAR(7) NOT NULL,
    source_type VARCHAR(50),
    source_id BIGINT,
    source_no VARCHAR(30),
    total_debit DECIMAL(18,2) NOT NULL DEFAULT 0,
    total_credit DECIMAL(18,2) NOT NULL DEFAULT 0,
    entry_count INT NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    description VARCHAR(500),
    approved_at TIMESTAMP,
    approved_by BIGINT,
    posted_at TIMESTAMP,
    voided_at TIMESTAMP,
    voided_by BIGINT,
    void_reason VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_voucher PRIMARY KEY (id),
    CONSTRAINT uk_fin_voucher_no UNIQUE (voucher_no)
);

CREATE INDEX idx_fin_voucher_type ON fin_voucher (voucher_type);
CREATE INDEX idx_fin_voucher_date ON fin_voucher (voucher_date);
CREATE INDEX idx_fin_voucher_period ON fin_voucher (accounting_period);
CREATE INDEX idx_fin_voucher_source ON fin_voucher (source_type, source_id);
CREATE INDEX idx_fin_voucher_status ON fin_voucher (status);

COMMENT ON TABLE fin_voucher IS '会计凭证表';
COMMENT ON COLUMN fin_voucher.id IS '主键ID';
COMMENT ON COLUMN fin_voucher.voucher_no IS '凭证编号';
COMMENT ON COLUMN fin_voucher.voucher_type IS '凭证类型：1-收款凭证 2-付款凭证 3-转账凭证 4-销售凭证 5-采购凭证';
COMMENT ON COLUMN fin_voucher.voucher_date IS '凭证日期';
COMMENT ON COLUMN fin_voucher.accounting_period IS '会计期间';
COMMENT ON COLUMN fin_voucher.source_type IS '来源类型';
COMMENT ON COLUMN fin_voucher.source_id IS '来源单据ID';
COMMENT ON COLUMN fin_voucher.source_no IS '来源单据编号';
COMMENT ON COLUMN fin_voucher.total_debit IS '借方合计';
COMMENT ON COLUMN fin_voucher.total_credit IS '贷方合计';
COMMENT ON COLUMN fin_voucher.entry_count IS '分录数量';
COMMENT ON COLUMN fin_voucher.status IS '状态：1-待审核 2-已审核 3-已过账 4-已作废';
COMMENT ON COLUMN fin_voucher.description IS '摘要';
COMMENT ON COLUMN fin_voucher.approved_at IS '审核时间';
COMMENT ON COLUMN fin_voucher.approved_by IS '审核人ID';
COMMENT ON COLUMN fin_voucher.posted_at IS '过账时间';
COMMENT ON COLUMN fin_voucher.voided_at IS '作废时间';
COMMENT ON COLUMN fin_voucher.voided_by IS '作废人ID';
COMMENT ON COLUMN fin_voucher.void_reason IS '作废原因';

-- 6. 凭证分录表
CREATE TABLE fin_voucher_entry (
    id BIGINT NOT NULL,
    voucher_id BIGINT NOT NULL,
    voucher_no VARCHAR(30) NOT NULL,
    entry_no INT NOT NULL,
    account_code VARCHAR(50) NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    debit_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    credit_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    exchange_rate DECIMAL(18,6) NOT NULL DEFAULT 1,
    original_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    customer_id BIGINT,
    supplier_id BIGINT,
    description VARCHAR(200),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_fin_voucher_entry PRIMARY KEY (id)
);

CREATE INDEX idx_fin_voucher_entry_voucher_id ON fin_voucher_entry (voucher_id);
CREATE INDEX idx_fin_voucher_entry_account ON fin_voucher_entry (account_code);

COMMENT ON TABLE fin_voucher_entry IS '凭证分录表';
COMMENT ON COLUMN fin_voucher_entry.id IS '主键ID';
COMMENT ON COLUMN fin_voucher_entry.voucher_id IS '凭证ID';
COMMENT ON COLUMN fin_voucher_entry.voucher_no IS '凭证编号';
COMMENT ON COLUMN fin_voucher_entry.entry_no IS '分录序号';
COMMENT ON COLUMN fin_voucher_entry.account_code IS '科目编码';
COMMENT ON COLUMN fin_voucher_entry.account_name IS '科目名称';
COMMENT ON COLUMN fin_voucher_entry.debit_amount IS '借方金额';
COMMENT ON COLUMN fin_voucher_entry.credit_amount IS '贷方金额';
COMMENT ON COLUMN fin_voucher_entry.currency IS '币种';
COMMENT ON COLUMN fin_voucher_entry.exchange_rate IS '汇率';
COMMENT ON COLUMN fin_voucher_entry.original_amount IS '原币金额';
COMMENT ON COLUMN fin_voucher_entry.customer_id IS '往来客户ID';
COMMENT ON COLUMN fin_voucher_entry.supplier_id IS '往来供应商ID';
COMMENT ON COLUMN fin_voucher_entry.description IS '摘要';

-- 7. 财务账户表
CREATE TABLE fin_account (
    id BIGINT NOT NULL,
    account_code VARCHAR(30) NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    account_type SMALLINT NOT NULL,
    bank_name VARCHAR(100),
    bank_account VARCHAR(50),
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    balance DECIMAL(18,2) NOT NULL DEFAULT 0,
    status SMALLINT NOT NULL DEFAULT 1,
    is_default SMALLINT NOT NULL DEFAULT 0,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    is_deleted SMALLINT NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_fin_account PRIMARY KEY (id),
    CONSTRAINT uk_fin_account_code UNIQUE (account_code)
);

CREATE INDEX idx_fin_account_type ON fin_account (account_type);
CREATE INDEX idx_fin_account_status ON fin_account (status);

COMMENT ON TABLE fin_account IS '财务账户表';
COMMENT ON COLUMN fin_account.id IS '主键ID';
COMMENT ON COLUMN fin_account.account_code IS '账户编码';
COMMENT ON COLUMN fin_account.account_name IS '账户名称';
COMMENT ON COLUMN fin_account.account_type IS '账户类型：1-银行账户 2-现金账户 3-第三方支付';
COMMENT ON COLUMN fin_account.bank_name IS '银行名称';
COMMENT ON COLUMN fin_account.bank_account IS '银行账号';
COMMENT ON COLUMN fin_account.currency IS '币种';
COMMENT ON COLUMN fin_account.balance IS '当前余额';
COMMENT ON COLUMN fin_account.status IS '状态：1-启用 0-禁用';
COMMENT ON COLUMN fin_account.is_default IS '是否默认账户';
COMMENT ON COLUMN fin_account.remark IS '备注';

-- 8. 核销日志表
CREATE TABLE fin_settlement_log (
    id BIGINT NOT NULL,
    settlement_no VARCHAR(30) NOT NULL,
    settlement_type SMALLINT NOT NULL,
    receivable_id BIGINT,
    payable_id BIGINT,
    receipt_id BIGINT,
    payment_id BIGINT,
    settlement_amount DECIMAL(18,2) NOT NULL,
    before_amount DECIMAL(18,2) NOT NULL,
    after_amount DECIMAL(18,2) NOT NULL,
    settlement_date DATE NOT NULL,
    remark VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    CONSTRAINT pk_fin_settlement_log PRIMARY KEY (id),
    CONSTRAINT uk_fin_settlement_log_no UNIQUE (settlement_no)
);

CREATE INDEX idx_fin_settlement_receivable ON fin_settlement_log (receivable_id);
CREATE INDEX idx_fin_settlement_payable ON fin_settlement_log (payable_id);
CREATE INDEX idx_fin_settlement_date ON fin_settlement_log (settlement_date);

COMMENT ON TABLE fin_settlement_log IS '核销日志表';
COMMENT ON COLUMN fin_settlement_log.id IS '主键ID';
COMMENT ON COLUMN fin_settlement_log.settlement_no IS '核销流水号';
COMMENT ON COLUMN fin_settlement_log.settlement_type IS '核销类型：1-收款核销 2-付款核销 3-冲抵核销';
COMMENT ON COLUMN fin_settlement_log.receivable_id IS '应收账款ID';
COMMENT ON COLUMN fin_settlement_log.payable_id IS '应付账款ID';
COMMENT ON COLUMN fin_settlement_log.receipt_id IS '收款单ID';
COMMENT ON COLUMN fin_settlement_log.payment_id IS '付款单ID';
COMMENT ON COLUMN fin_settlement_log.settlement_amount IS '核销金额';
COMMENT ON COLUMN fin_settlement_log.before_amount IS '核销前余额';
COMMENT ON COLUMN fin_settlement_log.after_amount IS '核销后余额';
COMMENT ON COLUMN fin_settlement_log.settlement_date IS '核销日期';
COMMENT ON COLUMN fin_settlement_log.remark IS '备注';
```

---

## 5. 实体类定义

### 5.1 ReceivableEntity

```java
package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应收账款实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_receivable")
public class ReceivableEntity extends BaseEntity {

    /** 应收编号 */
    private String receivableNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 来源订单ID */
    private Long orderId;

    /** 来源订单编号 */
    private String orderNo;

    /** 出库单ID */
    private Long outboundId;

    /** 出库单编号 */
    private String outboundNo;

    /** 应收类型：1-销售应收 2-退货冲抵 3-其他应收 */
    private Integer receivableType;

    /** 原始金额 */
    private BigDecimal originalAmount;

    /** 已收金额 */
    private BigDecimal receivedAmount;

    /** 剩余金额 */
    private BigDecimal remainingAmount;

    /** 优惠/减免金额 */
    private BigDecimal discountAmount;

    /** 状态：1-待收款 2-部分收款 3-已完成 4-已逾期 5-已核销 */
    private Integer status;

    /** 开票日期 */
    private LocalDate billingDate;

    /** 到期日期 */
    private LocalDate dueDate;

    /** 逾期天数 */
    private Integer overdueDays;

    /** 结清时间 */
    private LocalDateTime settledAt;

    /** 备注 */
    private String remark;
}
```

### 5.2 PayableEntity

```java
package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应付账款实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_payable")
public class PayableEntity extends BaseEntity {

    /** 应付编号 */
    private String payableNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 来源采购订单ID */
    private Long orderId;

    /** 来源订单编号 */
    private String orderNo;

    /** 入库单ID */
    private Long inboundId;

    /** 入库单编号 */
    private String inboundNo;

    /** 应付类型：1-采购应付 2-退货冲抵 3-其他应付 */
    private Integer payableType;

    /** 原始金额 */
    private BigDecimal originalAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 剩余金额 */
    private BigDecimal remainingAmount;

    /** 优惠/减免金额 */
    private BigDecimal discountAmount;

    /** 状态：1-待付款 2-部分付款 3-已完成 4-已逾期 5-已核销 */
    private Integer status;

    /** 入账日期 */
    private LocalDate billingDate;

    /** 到期日期 */
    private LocalDate dueDate;

    /** 逾期天数 */
    private Integer overdueDays;

    /** 结清时间 */
    private LocalDateTime settledAt;

    /** 备注 */
    private String remark;
}
```

### 5.3 ReceiptEntity

```java
package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_receipt")
public class ReceiptEntity extends BaseEntity {

    /** 收款单号 */
    private String receiptNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 收款类型：1-正常收款 2-预收款 3-保证金 */
    private Integer receiptType;

    /** 收款方式：1-现金 2-银行转账 3-微信 4-支付宝 5-支票 */
    private Integer receiptMethod;

    /** 收款账户ID */
    private Long accountId;

    /** 收款账户名称 */
    private String accountName;

    /** 收款总金额 */
    private BigDecimal totalAmount;

    /** 已核销金额 */
    private BigDecimal settledAmount;

    /** 未核销金额 */
    private BigDecimal unsettledAmount;

    /** 状态：1-待审核 2-已审核 3-已核销 4-已取消 */
    private Integer status;

    /** 收款日期 */
    private LocalDate receiptDate;

    /** 关联凭证ID */
    private Long voucherId;

    /** 关联凭证编号 */
    private String voucherNo;

    /** 审核时间 */
    private LocalDateTime approvedAt;

    /** 审核人ID */
    private Long approvedBy;

    /** 核销完成时间 */
    private LocalDateTime settledAt;

    /** 备注 */
    private String remark;
}
```

### 5.4 PaymentEntity

```java
package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款单实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_payment")
public class PaymentEntity extends BaseEntity {

    /** 付款单号 */
    private String paymentNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 付款类型：1-正常付款 2-预付款 3-保证金 */
    private Integer paymentType;

    /** 付款方式：1-现金 2-银行转账 3-支票 */
    private Integer paymentMethod;

    /** 付款账户ID */
    private Long accountId;

    /** 付款账户名称 */
    private String accountName;

    /** 付款总金额 */
    private BigDecimal totalAmount;

    /** 已核销金额 */
    private BigDecimal settledAmount;

    /** 未核销金额 */
    private BigDecimal unsettledAmount;

    /** 状态：1-草稿 2-待审批 3-已审批 4-已付款 5-已核销 6-已取消 */
    private Integer status;

    /** 付款日期 */
    private LocalDate paymentDate;

    /** 关联凭证ID */
    private Long voucherId;

    /** 关联凭证编号 */
    private String voucherNo;

    /** 提交审批时间 */
    private LocalDateTime submittedAt;

    /** 审批时间 */
    private LocalDateTime approvedAt;

    /** 审批人ID */
    private Long approvedBy;

    /** 付款时间 */
    private LocalDateTime paidAt;

    /** 核销完成时间 */
    private LocalDateTime settledAt;

    /** 备注 */
    private String remark;
}
```

### 5.5 VoucherEntity

```java
package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会计凭证实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_voucher")
public class VoucherEntity extends BaseEntity {

    /** 凭证编号 */
    private String voucherNo;

    /** 凭证类型：1-收款凭证 2-付款凭证 3-转账凭证 4-销售凭证 5-采购凭证 */
    private Integer voucherType;

    /** 凭证日期 */
    private LocalDate voucherDate;

    /** 会计期间 */
    private String accountingPeriod;

    /** 来源类型 */
    private String sourceType;

    /** 来源单据ID */
    private Long sourceId;

    /** 来源单据编号 */
    private String sourceNo;

    /** 借方合计 */
    private BigDecimal totalDebit;

    /** 贷方合计 */
    private BigDecimal totalCredit;

    /** 分录数量 */
    private Integer entryCount;

    /** 状态：1-待审核 2-已审核 3-已过账 4-已作废 */
    private Integer status;

    /** 摘要 */
    private String description;

    /** 审核时间 */
    private LocalDateTime approvedAt;

    /** 审核人ID */
    private Long approvedBy;

    /** 过账时间 */
    private LocalDateTime postedAt;

    /** 作废时间 */
    private LocalDateTime voidedAt;

    /** 作废人ID */
    private Long voidedBy;

    /** 作废原因 */
    private String voidReason;
}
```

### 5.6 VoucherEntryEntity

```java
package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 凭证分录实体
 */
@Data
@TableName("fin_voucher_entry")
public class VoucherEntryEntity {

    /** 主键 */
    private Long id;

    /** 凭证ID */
    private Long voucherId;

    /** 凭证编号 */
    private String voucherNo;

    /** 分录序号 */
    private Integer entryNo;

    /** 科目编码 */
    private String accountCode;

    /** 科目名称 */
    private String accountName;

    /** 借方金额 */
    private BigDecimal debitAmount;

    /** 贷方金额 */
    private BigDecimal creditAmount;

    /** 币种 */
    private String currency;

    /** 汇率 */
    private BigDecimal exchangeRate;

    /** 原币金额 */
    private BigDecimal originalAmount;

    /** 往来客户ID */
    private Long customerId;

    /** 往来供应商ID */
    private Long supplierId;

    /** 摘要 */
    private String description;

    /** 创建时间 */
    private LocalDateTime createdAt;
}
```

---

## 6. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [业务流程总览](../01-business-process-overview.md)
- [订单数据模型](../order-svc/data-model.md)
- [仓储数据模型](../wms-svc/data-model.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
