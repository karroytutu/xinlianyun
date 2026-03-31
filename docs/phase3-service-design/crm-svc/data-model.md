# crm-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统客户关系管理模块

---

## 1. 数据库概述

### 1.1 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_crm_db |
| Schema | public（生产）/ dev（开发） |
| 表数量 | 4张 |
| ORM框架 | MyBatis-Plus |

### 1.2 表清单

| 序号 | 表名 | 中文名称 | 说明 |
|------|------|----------|------|
| 1 | crm_customer | 客户档案表 | 客户基本信息、信用额度 |
| 2 | crm_contact | 联系人表 | 客户联系人信息 |
| 3 | crm_visit | 拜访记录表 | 销售拜访记录 |
| 4 | crm_complaint | 投诉建议表 | 客户投诉、建议 |

### 1.3 表关系图

```
                    ┌──────────────────┐
                    │  crm_customer    │
                    │   (客户档案)      │
                    │                  │
                    │ id               │
                    │ customer_code    │
                    │ customer_name    │
                    │ customer_type    │
                    │ credit_limit     │
                    │ salesperson_id   │
                    └────────┬─────────┘
                             │
              ┌──────────────┼──────────────┐
              │ 1:N          │ 1:N          │ 1:N
              ▼              ▼              ▼
     ┌────────────────┐ ┌────────────────┐ ┌────────────────┐
     │  crm_contact   │ │   crm_visit    │ │ crm_complaint  │
     │   (联系人)     │ │  (拜访记录)    │ │  (投诉建议)    │
     │                │ │                │ │                │
     │ customer_id    │ │ customer_id    │ │ customer_id    │
     │ contact_name   │ │ visit_time     │ │ complaint_type │
     │ phone          │ │ salesperson_id │ │ status         │
     └────────────────┘ └────────────────┘ └────────────────┘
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

### 3.1 crm_customer 客户档案表

**表说明**：存储客户基本信息、分类、信用额度、负责销售员等核心数据。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| customer_code | VARCHAR(50) | NO | - | 客户编码，唯一 |
| customer_name | VARCHAR(200) | NO | - | 客户名称 |
| customer_type | SMALLINT | NO | - | 客户类型：1-超市 2-便利店 3-二批商 4-KA客户 |
| status | SMALLINT | NO | 1 | 状态：1-潜在 2-正式 3-停用 4-黑名单 |
| credit_limit | DECIMAL(18,4) | NO | 0 | 信用额度 |
| credit_used | DECIMAL(18,4) | NO | 0 | 已用额度 |
| payment_days | INT | NO | 30 | 账期（天），默认30天 |
| salesperson_id | BIGINT | YES | NULL | 负责销售员ID（关联sys_user） |
| salesperson_name | VARCHAR(50) | YES | NULL | 负责销售员姓名（冗余） |
| province | VARCHAR(50) | YES | NULL | 省份 |
| city | VARCHAR(50) | YES | NULL | 城市 |
| district | VARCHAR(50) | YES | NULL | 区/县 |
| address | VARCHAR(500) | YES | NULL | 详细地址 |
| phone | VARCHAR(20) | YES | NULL | 联系电话 |
| fax | VARCHAR(20) | YES | NULL | 传真 |
| email | VARCHAR(100) | YES | NULL | 邮箱 |
| business_license | VARCHAR(50) | YES | NULL | 营业执照号 |
| tax_number | VARCHAR(50) | YES | NULL | 税号 |
| bank_name | VARCHAR(100) | YES | NULL | 开户银行 |
| bank_account | VARCHAR(50) | YES | NULL | 银行账号 |
| total_order_count | INT | NO | 0 | 累计订单数 |
| total_order_amount | DECIMAL(18,4) | NO | 0 | 累计订单金额 |
| total_paid_amount | DECIMAL(18,4) | NO | 0 | 累计已付金额 |
| last_order_time | TIMESTAMP | YES | NULL | 最后下单时间 |
| last_payment_time | TIMESTAMP | YES | NULL | 最后收款时间 |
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
| pk_crm_customer | PRIMARY | id | 主键索引 |
| uk_crm_customer_code | UNIQUE | customer_code | 客户编码唯一索引 |
| idx_crm_customer_name | INDEX | customer_name | 客户名称索引 |
| idx_crm_customer_type | INDEX | customer_type | 客户类型索引 |
| idx_crm_customer_status | INDEX | status | 状态索引 |
| idx_crm_customer_salesperson | INDEX | salesperson_id | 销售员ID索引 |
| idx_crm_customer_city | INDEX | city | 城市索引 |

**客户类型枚举**：

| 值 | 名称 | 说明 | 特点 |
|----|------|------|------|
| 1 | 超市 | 中小型超市 | 订单量中等，要求配送 |
| 2 | 便利店 | 便利店、小卖部 | 订单量小，频率高，现金结算 |
| 3 | 二批商 | 二级批发商 | 订单量大，自提为主，账期要求 |
| 4 | KA客户 | 重点大客户 | 订单量大，账期长，需特殊维护 |

**客户状态枚举**：

| 值 | 名称 | 说明 | 允许操作 |
|----|------|------|----------|
| 1 | 潜在客户 | 未正式合作 | 转正式、编辑、删除 |
| 2 | 正式客户 | 正常合作中 | 停用、编辑、下单 |
| 3 | 停用客户 | 暂停合作 | 启用、编辑 |
| 4 | 黑名单 | 禁止合作 | 无 |

---

### 3.2 crm_contact 联系人表

**表说明**：存储客户联系人信息，一个客户可以有多个联系人。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| customer_id | BIGINT | NO | - | 客户ID |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| contact_name | VARCHAR(50) | NO | - | 联系人姓名 |
| position | VARCHAR(50) | YES | NULL | 职位 |
| phone | VARCHAR(20) | YES | NULL | 联系电话 |
| mobile | VARCHAR(20) | YES | NULL | 手机号 |
| email | VARCHAR(100) | YES | NULL | 邮箱 |
| wechat | VARCHAR(50) | YES | NULL | 微信号 |
| is_default | SMALLINT | NO | 0 | 是否默认联系人：0-否 1-是 |
| is_decision_maker | SMALLINT | NO | 0 | 是否决策人：0-否 1-是 |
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
| pk_crm_contact | PRIMARY | id | 主键索引 |
| idx_crm_contact_customer | INDEX | customer_id | 客户ID索引 |
| idx_crm_contact_name | INDEX | contact_name | 联系人姓名索引 |
| idx_crm_contact_phone | INDEX | phone | 电话索引 |

---

### 3.3 crm_visit 拜访记录表

**表说明**：存储销售人员拜访客户的记录，用于跟踪客户关系维护情况。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| customer_id | BIGINT | NO | - | 客户ID |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| salesperson_id | BIGINT | NO | - | 拜访人ID（销售员） |
| salesperson_name | VARCHAR(50) | YES | NULL | 拜访人姓名（冗余） |
| visit_type | SMALLINT | NO | - | 拜访类型：1-上门拜访 2-电话沟通 3-微信沟通 |
| visit_time | TIMESTAMP | NO | - | 拜访时间 |
| visit_duration | INT | YES | NULL | 拜访时长（分钟） |
| visit_purpose | SMALLINT | YES | NULL | 拜访目的：1-日常维护 2-新品推广 3-问题跟进 4-收款 5-其他 |
| content | TEXT | YES | NULL | 拜访内容 |
| result | TEXT | YES | NULL | 拜访结果 |
| next_action | VARCHAR(500) | YES | NULL | 下一步行动 |
| next_visit_time | TIMESTAMP | YES | NULL | 下次计划拜访时间 |
| photos | JSONB | YES | NULL | 拜访照片URL列表（JSON数组） |
| location | VARCHAR(100) | YES | NULL | 拜访地点/签到位置 |
| latitude | DECIMAL(10,7) | YES | NULL | 纬度 |
| longitude | DECIMAL(10,7) | YES | NULL | 经度 |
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
| pk_crm_visit | PRIMARY | id | 主键索引 |
| idx_crm_visit_customer | INDEX | customer_id | 客户ID索引 |
| idx_crm_visit_salesperson | INDEX | salesperson_id | 拜访人ID索引 |
| idx_crm_visit_time | INDEX | visit_time | 拜访时间索引 |
| idx_crm_visit_type | INDEX | visit_type | 拜访类型索引 |

**拜访类型枚举**：

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 上门拜访 | 到客户现场拜访 |
| 2 | 电话沟通 | 通过电话与客户沟通 |
| 3 | 微信沟通 | 通过微信与客户沟通 |

**拜访目的枚举**：

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 日常维护 | 定期客户关系维护 |
| 2 | 新品推广 | 介绍推广新产品 |
| 3 | 问题跟进 | 跟进处理客户问题 |
| 4 | 收款 | 上门催收货款 |
| 5 | 其他 | 其他目的 |

---

### 3.4 crm_complaint 投诉建议表

**表说明**：存储客户投诉和建议记录，跟踪处理过程。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| complaint_no | VARCHAR(50) | NO | - | 投诉单号，唯一 |
| customer_id | BIGINT | NO | - | 客户ID |
| customer_name | VARCHAR(200) | YES | NULL | 客户名称（冗余） |
| contact_name | VARCHAR(50) | YES | NULL | 联系人姓名 |
| contact_phone | VARCHAR(20) | YES | NULL | 联系电话 |
| complaint_type | SMALLINT | NO | - | 投诉类型：1-投诉 2-建议 |
| complaint_category | SMALLINT | YES | NULL | 投诉分类：1-产品质量 2-配送服务 3-价格问题 4-售后服务 5-其他 |
| priority | SMALLINT | NO | 2 | 优先级：1-紧急 2-普通 3-低优先级 |
| status | SMALLINT | NO | 1 | 状态：1-待处理 2-处理中 3-已处理 4-已关闭 |
| title | VARCHAR(200) | NO | - | 投诉标题 |
| content | TEXT | NO | - | 投诉/建议内容 |
| order_no | VARCHAR(50) | YES | NULL | 关联订单号 |
| order_id | BIGINT | YES | NULL | 关联订单ID |
| product_id | BIGINT | YES | NULL | 关联商品ID |
| product_name | VARCHAR(200) | YES | NULL | 关联商品名称 |
| attachments | JSONB | YES | NULL | 附件URL列表（JSON数组） |
| handler_id | BIGINT | YES | NULL | 处理人ID |
| handler_name | VARCHAR(50) | YES | NULL | 处理人姓名 |
| handle_time | TIMESTAMP | YES | NULL | 处理时间 |
| handle_result | TEXT | YES | NULL | 处理结果 |
| handle_attachments | JSONB | YES | NULL | 处理附件URL列表 |
| satisfaction | SMALLINT | YES | NULL | 满意度评价：1-非常不满意 2-不满意 3-一般 4-满意 5-非常满意 |
| feedback | VARCHAR(500) | YES | NULL | 客户反馈 |
| remark | VARCHAR(500) | YES | NULL | 内部备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_crm_complaint | PRIMARY | id | 主键索引 |
| uk_crm_complaint_no | UNIQUE | complaint_no | 投诉单号唯一索引 |
| idx_crm_complaint_customer | INDEX | customer_id | 客户ID索引 |
| idx_crm_complaint_type | INDEX | complaint_type | 投诉类型索引 |
| idx_crm_complaint_status | INDEX | status | 状态索引 |
| idx_crm_complaint_handler | INDEX | handler_id | 处理人索引 |
| idx_crm_complaint_time | INDEX | created_at | 创建时间索引 |

**投诉类型枚举**：

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 投诉 | 客户不满的投诉 |
| 2 | 建议 | 客户的建议意见 |

**投诉分类枚举**：

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 产品质量 | 商品质量问题 |
| 2 | 配送服务 | 配送时效、态度等 |
| 3 | 价格问题 | 价格争议 |
| 4 | 售后服务 | 售后响应、处理等 |
| 5 | 其他 | 其他类型 |

**优先级枚举**：

| 值 | 名称 | 说明 | 处理时限 |
|----|------|------|----------|
| 1 | 紧急 | 需立即处理 | 2小时内 |
| 2 | 普通 | 常规处理 | 24小时内 |
| 3 | 低优先级 | 可延后处理 | 72小时内 |

**投诉状态枚举**：

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 待处理 | 新建未分配 |
| 2 | 处理中 | 已分配处理中 |
| 3 | 已处理 | 处理完成待确认 |
| 4 | 已关闭 | 客户确认关闭 |

---

## 4. Flyway 迁移脚本

### 4.1 迁移脚本规划

| 版本 | 文件名 | 说明 |
|------|--------|------|
| V1.0.0 | V1.0.0__init_schema.sql | Schema初始化（已存在） |
| V1.0.1 | V1.0.1__create_crm_customer.sql | 创建客户档案表 |
| V1.0.2 | V1.0.2__create_crm_contact.sql | 创建联系人表 |
| V1.0.3 | V1.0.3__create_crm_visit.sql | 创建拜访记录表 |
| V1.0.4 | V1.0.4__create_crm_complaint.sql | 创建投诉建议表 |

### 4.2 迁移脚本示例

**V1.0.1__create_crm_customer.sql**：

```sql
-- ============================================
-- 客户档案表
-- ============================================
CREATE TABLE IF NOT EXISTS crm_customer (
    id                  BIGINT          NOT NULL,
    customer_code       VARCHAR(50)     NOT NULL,
    customer_name       VARCHAR(200)    NOT NULL,
    customer_type       SMALLINT        NOT NULL,
    status              SMALLINT        NOT NULL DEFAULT 1,
    credit_limit        DECIMAL(18,4)   NOT NULL DEFAULT 0,
    credit_used         DECIMAL(18,4)   NOT NULL DEFAULT 0,
    payment_days        INT             NOT NULL DEFAULT 30,
    salesperson_id      BIGINT          NULL,
    salesperson_name    VARCHAR(50)     NULL,
    province            VARCHAR(50)     NULL,
    city                VARCHAR(50)     NULL,
    district            VARCHAR(50)     NULL,
    address             VARCHAR(500)    NULL,
    phone               VARCHAR(20)     NULL,
    fax                 VARCHAR(20)     NULL,
    email               VARCHAR(100)    NULL,
    business_license    VARCHAR(50)     NULL,
    tax_number          VARCHAR(50)     NULL,
    bank_name           VARCHAR(100)    NULL,
    bank_account        VARCHAR(50)     NULL,
    total_order_count   INT             NOT NULL DEFAULT 0,
    total_order_amount  DECIMAL(18,4)   NOT NULL DEFAULT 0,
    total_paid_amount   DECIMAL(18,4)   NOT NULL DEFAULT 0,
    last_order_time     TIMESTAMP       NULL,
    last_payment_time   TIMESTAMP       NULL,
    remark              VARCHAR(500)    NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          BIGINT          NULL,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          BIGINT          NULL,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    version             BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_crm_customer PRIMARY KEY (id),
    CONSTRAINT uk_crm_customer_code UNIQUE (customer_code)
);

-- 创建索引
CREATE INDEX idx_crm_customer_name ON crm_customer (customer_name);
CREATE INDEX idx_crm_customer_type ON crm_customer (customer_type);
CREATE INDEX idx_crm_customer_status ON crm_customer (status);
CREATE INDEX idx_crm_customer_salesperson ON crm_customer (salesperson_id);
CREATE INDEX idx_crm_customer_city ON crm_customer (city);

-- 添加注释
COMMENT ON TABLE crm_customer IS '客户档案表';
COMMENT ON COLUMN crm_customer.id IS '主键';
COMMENT ON COLUMN crm_customer.customer_code IS '客户编码';
COMMENT ON COLUMN crm_customer.customer_name IS '客户名称';
COMMENT ON COLUMN crm_customer.customer_type IS '客户类型：1-超市 2-便利店 3-二批商 4-KA客户';
COMMENT ON COLUMN crm_customer.status IS '状态：1-潜在 2-正式 3-停用 4-黑名单';
COMMENT ON COLUMN crm_customer.credit_limit IS '信用额度';
COMMENT ON COLUMN crm_customer.credit_used IS '已用额度';
COMMENT ON COLUMN crm_customer.payment_days IS '账期（天）';
```

---

## 5. 实体类设计

### 5.1 CustomerEntity

```java
@Data
@TableName("crm_customer")
public class CustomerEntity extends BaseEntity {

    @TableField("customer_code")
    private String customerCode;

    @TableField("customer_name")
    private String customerName;

    @TableField("customer_type")
    private Integer customerType;

    @TableField("status")
    private Integer status;

    @TableField("credit_limit")
    private BigDecimal creditLimit;

    @TableField("credit_used")
    private BigDecimal creditUsed;

    @TableField("payment_days")
    private Integer paymentDays;

    @TableField("salesperson_id")
    private Long salespersonId;

    @TableField("salesperson_name")
    private String salespersonName;

    @TableField("province")
    private String province;

    @TableField("city")
    private String city;

    @TableField("district")
    private String district;

    @TableField("address")
    private String address;

    @TableField("phone")
    private String phone;

    @TableField("email")
    private String email;

    // ... 其他字段
}
```

### 5.2 计算字段

**可用信用额度**（不存数据库，动态计算）：

```java
public BigDecimal getAvailableCredit() {
    return this.creditLimit.subtract(this.creditUsed);
}
```

---

## 6. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
