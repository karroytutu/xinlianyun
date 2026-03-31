# report-svc 数据模型设计

> **文档版本**：V1.0
> **编制日期**：2026-03-31
> **适用范围**：快消品供应链ERP系统报表服务

---

## 1. 数据库概述

### 1.1 数据库设计原则

报表服务采用**缓存表方案**，复用 `xly_erp_system_db` 数据库，不创建独立数据库。

**设计原则**：
1. **轻量化存储**：仅存储必要的缓存数据和配置信息
2. **JSONB灵活存储**：报表数据使用JSONB格式，适应多变的数据结构
3. **定时预计算**：通过定时任务预计算复杂报表，减少实时查询压力
4. **最终一致性**：接受分钟级数据延迟，换取查询性能

### 1.2 数据库信息

| 项目 | 值 |
|------|------|
| 数据库名 | xly_erp_system_db（复用） |
| 表数量 | 4张 |
| Schema | public（生产）/ dev（开发） |
| 表前缀 | rpt_ |

---

## 2. 公共字段规范

所有表必须包含以下公共字段：

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | Snowflake ID | 主键 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记(0/1) |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

---

## 3. 表结构定义

### 3.1 报表模板表（rpt_report_template）

**表说明**：定义各类报表的模板信息，包括报表类型、数据来源、缓存策略等。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 (Snowflake) |
| template_code | VARCHAR(50) | NO | - | 模板编码，唯一标识 |
| template_name | VARCHAR(100) | NO | - | 模板名称 |
| report_type | VARCHAR(20) | NO | - | 报表类型（SALES/INVENTORY/FINANCE/OPERATION/PURCHASE/CUSTOMER/SUPPLIER/DELIVERY） |
| report_category | VARCHAR(20) | NO | 'DAILY' | 报表分类（DAILY/WEEKLY/MONTHLY/REALTIME） |
| description | VARCHAR(500) | YES | - | 报表描述 |
| data_source | VARCHAR(500) | YES | - | 数据来源服务配置（JSON格式） |
| cache_strategy | VARCHAR(20) | NO | 'SCHEDULED' | 缓存策略（REALTIME/SCHEDULED/MANUAL） |
| cache_expire_minutes | INT | NO | 60 | 缓存过期时间（分钟） |
| schedule_cron | VARCHAR(100) | YES | - | 定时调度表达式 |
| is_active | SMALLINT | NO | 1 | 是否启用（0禁用/1启用） |
| remark | VARCHAR(500) | YES | - | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_rpt_report_template | 主键 | id | 主键索引 |
| uk_template_code | 唯一 | template_code | 模板编码唯一索引 |
| idx_report_type | 普通 | report_type | 按类型查询 |
| idx_is_active | 普通 | is_active | 启用状态查询 |

**data_source 字段 JSON 格式示例**：

```json
{
  "services": [
    {
      "name": "order-svc",
      "endpoint": "/order/internal/v1/sales-orders/statistics",
      "method": "GET",
      "params": ["startDate", "endDate"]
    },
    {
      "name": "crm-svc",
      "endpoint": "/crm/internal/v1/customers/statistics",
      "method": "GET"
    }
  ],
  "aggregation": "merge",
  "timeout": 5000
}
```

---

### 3.2 报表数据缓存表（rpt_data_cache）

**表说明**：存储预计算的报表数据，支持快速查询。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 (Snowflake) |
| template_id | BIGINT | NO | - | 模板ID，关联rpt_report_template |
| cache_key | VARCHAR(200) | NO | - | 缓存键（由查询参数生成） |
| cache_data | JSONB | NO | - | 缓存数据（JSON格式） |
| data_count | INT | NO | 0 | 数据条数 |
| data_size_bytes | BIGINT | YES | - | 数据大小（字节） |
| cache_time | TIMESTAMP | NO | - | 缓存生成时间 |
| expire_time | TIMESTAMP | NO | - | 缓存过期时间 |
| is_valid | SMALLINT | NO | 1 | 是否有效（0无效/1有效） |
| error_message | TEXT | YES | - | 生成失败时的错误信息 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_rpt_data_cache | 主键 | id | 主键索引 |
| idx_template_cache_key | 普通 | template_id, cache_key | 按模板和键查询 |
| idx_expire_time | 普通 | expire_time | 过期数据清理 |
| idx_is_valid | 普通 | is_valid | 有效数据查询 |

**cache_data 字段 JSON 格式示例**：

```json
{
  "summary": {
    "totalAmount": 1500000.00,
    "totalQuantity": 10000,
    "orderCount": 500
  },
  "details": [
    {
      "date": "2026-03-31",
      "amount": 50000.00,
      "quantity": 333
    }
  ],
  "generatedAt": "2026-03-31T06:00:00Z",
  "dataSource": "order-svc,crm-svc"
}
```

---

### 3.3 报表任务调度表（rpt_report_task）

**表说明**：定义报表定时任务的调度配置。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 (Snowflake) |
| task_name | VARCHAR(100) | NO | - | 任务名称 |
| template_id | BIGINT | NO | - | 模板ID，关联rpt_report_template |
| task_type | VARCHAR(20) | NO | - | 任务类型（FULL_REFRESH/INCREMENTAL） |
| schedule_cron | VARCHAR(100) | NO | - | 调度表达式 |
| last_execute_time | TIMESTAMP | YES | - | 上次执行时间 |
| next_execute_time | TIMESTAMP | YES | - | 下次执行时间 |
| execute_status | VARCHAR(20) | NO | 'PENDING' | 执行状态（PENDING/RUNNING/SUCCESS/FAILED） |
| last_execute_duration | INT | YES | - | 上次执行耗时（毫秒） |
| execute_count | INT | NO | 0 | 累计执行次数 |
| success_count | INT | NO | 0 | 累计成功次数 |
| fail_count | INT | NO | 0 | 累计失败次数 |
| error_message | TEXT | YES | - | 最近一次错误信息 |
| is_active | SMALLINT | NO | 1 | 是否启用 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_rpt_report_task | 主键 | id | 主键索引 |
| idx_template_id | 普通 | template_id | 按模板查询 |
| idx_next_execute_time | 普通 | next_execute_time | 定时任务调度 |
| idx_is_active | 普通 | is_active | 启用状态查询 |

**执行状态说明**：

| 状态值 | 状态名称 | 说明 |
|--------|----------|------|
| PENDING | 待执行 | 任务等待执行 |
| RUNNING | 执行中 | 任务正在执行 |
| SUCCESS | 执行成功 | 任务执行成功 |
| FAILED | 执行失败 | 任务执行失败 |

---

### 3.4 报表历史数据表（rpt_report_history）

**表说明**：存储报表的历史数据，用于趋势分析和历史查询。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 (Snowflake) |
| template_id | BIGINT | NO | - | 模板ID，关联rpt_report_template |
| report_date | DATE | NO | - | 报表日期 |
| report_period | VARCHAR(20) | NO | - | 报表周期（DAILY/WEEKLY/MONTHLY） |
| summary_data | JSONB | NO | - | 汇总数据（JSON格式） |
| detail_data | JSONB | YES | - | 明细数据（可选，大数据量时分表存储） |
| generate_time | TIMESTAMP | NO | - | 生成时间 |
| data_version | INT | NO | 1 | 数据版本号 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_rpt_report_history | 主键 | id | 主键索引 |
| uk_template_date | 唯一 | template_id, report_date | 防止重复数据 |
| idx_report_date | 普通 | report_date | 按日期查询 |

**summary_data 字段 JSON 格式示例**：

```json
{
  "salesAmount": 1500000.00,
  "orderCount": 500,
  "customerCount": 200,
  "avgOrderAmount": 3000.00,
  "topProducts": [
    {"productId": 1001, "productName": "商品A", "salesAmount": 200000.00},
    {"productId": 1002, "productName": "商品B", "salesAmount": 150000.00}
  ],
  "topCustomers": [
    {"customerId": 2001, "customerName": "客户A", "salesAmount": 100000.00}
  ]
}
```

---

## 4. 表关系图

```
┌─────────────────────┐
│ rpt_report_template │
│   (报表模板表)       │
│                     │
│ - id (PK)           │
│ - template_code     │
│ - template_name     │
│ - report_type       │
│ - cache_strategy    │
└──────────┬──────────┘
           │
           │ 1:N
           │
           ├────────────────────────────┐
           │                            │
           ▼                            ▼
┌─────────────────────┐     ┌─────────────────────┐
│   rpt_data_cache    │     │  rpt_report_task    │
│  (报表数据缓存表)    │     │  (报表任务调度表)   │
│                     │     │                     │
│ - id (PK)           │     │ - id (PK)           │
│ - template_id (FK)  │     │ - template_id (FK)  │
│ - cache_key         │     │ - schedule_cron     │
│ - cache_data        │     │ - execute_status    │
│ - expire_time       │     │ - last_execute_time │
└─────────────────────┘     └─────────────────────┘

┌─────────────────────┐
│ rpt_report_history  │
│  (报表历史数据表)    │
│                     │
│ - id (PK)           │
│ - template_id (FK)  │
│ - report_date       │
│ - summary_data      │
└─────────────────────┘
           ▲
           │
           │ N:1
           │
┌──────────┴──────────┐
│ rpt_report_template │
└─────────────────────┘
```

---

## 5. 枚举值定义

### 5.1 报表类型（report_type）

| 枚举值 | 中文名称 | 说明 |
|--------|----------|------|
| SALES | 销售报表 | 销售相关报表 |
| INVENTORY | 库存报表 | 库存相关报表 |
| FINANCE | 财务报表 | 财务相关报表 |
| OPERATION | 运营报表 | 运营相关报表 |
| PURCHASE | 采购报表 | 采购相关报表 |
| CUSTOMER | 客户分析报表 | 客户分析报表 |
| SUPPLIER | 供应商分析报表 | 供应商分析报表 |
| DELIVERY | 车辆配送报表 | 车辆配送报表 |

### 5.2 报表分类（report_category）

| 枚举值 | 中文名称 | 说明 |
|--------|----------|------|
| DAILY | 日报 | 每日生成的报表 |
| WEEKLY | 周报 | 每周生成的报表 |
| MONTHLY | 月报 | 每月生成的报表 |
| REALTIME | 实时报表 | 实时查询的报表 |

### 5.3 缓存策略（cache_strategy）

| 枚举值 | 中文名称 | 说明 |
|--------|----------|------|
| REALTIME | 实时查询 | 每次请求实时查询数据源 |
| SCHEDULED | 定时预计算 | 通过定时任务预计算并缓存 |
| MANUAL | 手动刷新 | 需要手动触发刷新 |

### 5.4 任务类型（task_type）

| 枚举值 | 中文名称 | 说明 |
|--------|----------|------|
| FULL_REFRESH | 全量刷新 | 删除旧数据，重新计算 |
| INCREMENTAL | 增量更新 | 基于上次数据增量更新 |

### 5.5 执行状态（execute_status）

| 枚举值 | 中文名称 | 说明 |
|--------|----------|------|
| PENDING | 待执行 | 任务等待执行 |
| RUNNING | 执行中 | 任务正在执行 |
| SUCCESS | 执行成功 | 任务执行成功 |
| FAILED | 执行失败 | 任务执行失败 |

---

## 6. Flyway 迁移脚本

### 6.1 迁移脚本规划

| 版本号 | 脚本文件 | 说明 |
|--------|----------|------|
| V1.0.8 | V1.0.8__create_rpt_report_template.sql | 创建报表模板表 |
| V1.0.9 | V1.0.9__create_rpt_data_cache.sql | 创建报表数据缓存表 |
| V1.0.10 | V1.0.10__create_rpt_report_task.sql | 创建报表任务调度表 |
| V1.0.11 | V1.0.11__create_rpt_report_history.sql | 创建报表历史数据表 |
| V1.0.12 | V1.0.12__init_report_templates.sql | 初始化报表模板数据 |

### 6.2 迁移脚本示例

**V1.0.8__create_rpt_report_template.sql**

```sql
-- ============================================
-- 报表模板表
-- ============================================
CREATE TABLE IF NOT EXISTS rpt_report_template (
    id                  BIGINT          NOT NULL,
    template_code       VARCHAR(50)     NOT NULL,
    template_name       VARCHAR(100)    NOT NULL,
    report_type         VARCHAR(20)     NOT NULL,
    report_category     VARCHAR(20)     NOT NULL DEFAULT 'DAILY',
    description         VARCHAR(500),
    data_source         VARCHAR(500),
    cache_strategy      VARCHAR(20)     NOT NULL DEFAULT 'SCHEDULED',
    cache_expire_minutes INT            NOT NULL DEFAULT 60,
    schedule_cron       VARCHAR(100),
    is_active           SMALLINT        NOT NULL DEFAULT 1,
    remark              VARCHAR(500),
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          BIGINT,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          BIGINT,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    version             BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_rpt_report_template PRIMARY KEY (id),
    CONSTRAINT uk_template_code UNIQUE (template_code)
);

-- 创建索引
CREATE INDEX idx_report_type ON rpt_report_template(report_type);
CREATE INDEX idx_is_active ON rpt_report_template(is_active);

-- 添加注释
COMMENT ON TABLE rpt_report_template IS '报表模板表';
COMMENT ON COLUMN rpt_report_template.id IS '主键';
COMMENT ON COLUMN rpt_report_template.template_code IS '模板编码';
COMMENT ON COLUMN rpt_report_template.template_name IS '模板名称';
COMMENT ON COLUMN rpt_report_template.report_type IS '报表类型';
COMMENT ON COLUMN rpt_report_template.report_category IS '报表分类';
COMMENT ON COLUMN rpt_report_template.cache_strategy IS '缓存策略';
COMMENT ON COLUMN rpt_report_template.cache_expire_minutes IS '缓存过期时间(分钟)';
```

---

## 7. 初始化数据

### 7.1 报表模板初始数据

**V1.0.12__init_report_templates.sql** （部分示例）

```sql
-- ============================================
-- 初始化报表模板数据
-- ============================================

-- 销售日报
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800101, 'SALES_DAILY', '销售日报', 'SALES', 'DAILY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/sales-orders/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 60, '0 6 * * *', 1);

-- 销售月报
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800102, 'SALES_MONTHLY', '销售月报', 'SALES', 'MONTHLY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/sales-orders/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 120, '0 6 1 * *', 1);

-- 库存统计表
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800201, 'INVENTORY_STAT', '库存统计表', 'INVENTORY', 'DAILY',
    '{"services":[{"name":"wms-svc","endpoint":"/wms/internal/v1/inventory/statistics"}],"aggregation":"single"}',
    'SCHEDULED', 30, '0 */30 * * * ?', 1);

-- 库存预警报表（实时）
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, is_active)
VALUES (800202, 'INVENTORY_ALERT', '库存预警报表', 'INVENTORY', 'REALTIME',
    '{"services":[{"name":"wms-svc","endpoint":"/wms/internal/v1/inventory/alerts"}],"aggregation":"single"}',
    'REALTIME', 0, 1);

-- 运营概览Dashboard
INSERT INTO rpt_report_template (id, template_code, template_name, report_type, report_category, 
    data_source, cache_strategy, cache_expire_minutes, schedule_cron, is_active)
VALUES (800401, 'OPERATION_DASHBOARD', '运营概览Dashboard', 'OPERATION', 'DAILY',
    '{"services":[{"name":"order-svc","endpoint":"/order/internal/v1/statistics"},{"name":"wms-svc","endpoint":"/wms/internal/v1/statistics"},{"name":"finance-svc","endpoint":"/finance/internal/v1/statistics"}],"aggregation":"merge"}',
    'SCHEDULED', 5, '0 */5 * * * ?', 1);
```

---

## 8. 数据访问规范

### 8.1 查询优化建议

1. **优先使用索引字段查询**
   ```sql
   -- 推荐
   SELECT * FROM rpt_data_cache WHERE template_id = ? AND cache_key = ?;
   
   -- 不推荐
   SELECT * FROM rpt_data_cache WHERE cache_data::text LIKE '%keyword%';
   ```

2. **定期清理过期缓存**
   ```sql
   DELETE FROM rpt_data_cache 
   WHERE expire_time < CURRENT_TIMESTAMP OR is_valid = 0;
   ```

3. **历史数据归档**
   ```sql
   -- 将超过一年的历史数据归档
   INSERT INTO rpt_report_history_archive 
   SELECT * FROM rpt_report_history WHERE report_date < CURRENT_DATE - INTERVAL '1 year';
   
   DELETE FROM rpt_report_history WHERE report_date < CURRENT_DATE - INTERVAL '1 year';
   ```

### 8.2 缓存键生成规则

```
格式: {template_code}:{param1}:{param2}:...

示例:
├── SALES_DAILY:20260331
├── INVENTORY_STAT:WH001
├── SALES_BY_CUSTOMER:202603:TOP10
└── OPERATION_DASHBOARD:LATEST
```

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-31 | Qoder | 初始版本 |
