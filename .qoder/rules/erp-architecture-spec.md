---
trigger: always_on
---
# 快消品供应链ERP系统架构设计规范

> **文档版本**：V1.0（初稿）
> **编制日期**：2026-03-29
> **适用范围**：快消品供应链ERP系统全栈开发团队

## 规范执行要求

**【强制要求】**

1. **文档先行原则**：所有开发工作必须遵循本文档中的设计、架构和规范。当实际开发需求与本文档不一致时，必须先与需求方确认并更新文档，禁止在未完善文档的情况下直接开发。

2. **文档覆盖检查**：开发前需确认相关设计已在文档中存在。若文档中无相关内容（如新功能模块、新接口规范、新技术方案等），必须先提出并与用户沟通，确认后再将相关内容补充到文档中，方可进行开发。

3. **文档同步更新**：确认后的变更需及时更新本文档，确保文档与实际开发保持同步。文档更新应早于或同步于代码开发。

4. **创新例外处理**：如遇特殊业务场景需要突破现有规范，需先与用户沟通说明原因，经确认后方可调整规范并执行开发。

> **注意**：规范的目的是指导开发而非限制创新，但任何突破规范的行为都必须是经过沟通确认的。

---

## 一、项目概述

### 1.1 项目背景
为快消品供应链公司设计一套完整的ERP系统，当前处于设计阶段，目标输出架构规范文档。

### 1.2 功能模块
| 序号 | 模块名称 | 功能说明 |
|------|----------|----------|
| 1 | 基础资料管理 | 仓库资料、供应商资料、商品资料、车辆资料、财务资料 |
| 2 | 客户关系管理 | 客户资料、客户档案、联系人、拜访记录、投诉建议 |
| 3 | 订单管理 | 销售订单、采购订单、退换货、订单跟踪 |
| 4 | 仓储物流管理 | 入库管理、出库管理、库存管理、配送管理 |
| 5 | 财务管理 | 应收管理、应付管理、凭证管理、成本核算 |
| 6 | 营销管理 | 促销方案、优惠券、活动管理 |
| 7 | 数据报表 | 销售报表、库存报表、财务报表、运营报表 |
| 8 | 系统管理 | 权限管理、用户管理、系统配置、操作日志 |

### 1.3 项目约束
- **部署环境**：单台服务器
- **团队规模**：单人开发（使用 Qoder AI 辅助）
- **架构模式**：微服务架构
- **开发方式**：Qoder AI 驱动开发（Qoder 编写代码 + Qoder 代码审查）

> **说明**：本项目由单人使用 Qoder AI 工具进行全栈开发，涵盖需求分析、架构设计、代码编写、代码审查、测试部署等全流程工作。所有代码和文档均由 Qoder 生成并审核。

---

## 二、技术栈确认

| 层级 | 技术选型 | 版本 | 说明 |
|------|----------|------|------|
| **前端框架** | React 18 + TypeScript | 18.x / 5.x | 组件化开发，类型安全 |
| **UI组件库** | Ant Design | 5.x | 企业级UI组件 |
| **状态管理** | Redux Toolkit | 2.x | 状态管理 |
| **路由管理** | React Router | 6.x | 前端路由 |
| **构建工具** | Vite | 5.x | 极速构建 |
| **后端框架** | Spring Boot 3.x | 3.2+ | 主流框架 |
| **微服务框架** | Spring Cloud Alibaba | 2023.x | 阿里生态 |
| **服务注册/配置** | Nacos | 2.2.x | 注册+配置中心 |
| **数据库** | PostgreSQL | 15+ | 功能强大，复用现有实例 |
| **缓存** | Redis | 7.x | 高性能缓存 |
| **消息队列** | RocketMQ | 5.x | 事务消息 |
| **部署方式** | Docker + Nginx | 最新版 | 容器化部署 |
| **小程序** | 原生微信小程序 | - | 客户下单商城 |
| **移动端APP** | React Native | 0.73.x | 仓库PDA/配送员APP |

---

## 三、系统架构设计

### 3.1 系统架构图

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              客户端层 (Client Layer)                            │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────────────────────┐ │
│  │   Web 管理端    │  │   移动端 App    │  │   客户下单小程序商城              │ │
│  │   (React 18)    │  │ (React Native) │  │   (小程序/uni-app)              │ │
│  │   PC端管理后台   │  │  仓库PDA/配送   │  │   客户自助下单/对账              │ │
│  └────────┬────────┘  └────────┬────────┘  └───────────────┬─────────────────┘ │
└───────────┼────────────────────┼───────────────────────────┼───────────────────┘
            │                    │                           │
            └────────────────────┼───────────────────────────┘
                                 │ HTTP/HTTPS + RESTful API
                                 ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              网关层 (Gateway Layer)                              │
│  ┌───────────────────────────────────────────────────────────────────────────┐  │
│  │                         Spring Cloud Gateway                                │  │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────────┐ │  │
│  │  │路由转发   │ │鉴权认证   │ │限流熔断   │ │链路追踪   │ │请求日志记录   │ │  │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────────┘ │  │
│  └───────────────────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────────────┘
                                    │
        ┌───────────────────────────┼───────────────────────────┐
        │                           │                           │
        ▼                           ▼                           ▼
┌───────────────────┐   ┌───────────────────┐   ┌───────────────────┐
│   业务服务层       │   │   基础设施层       │   │   消息中间件       │
│ (Business Layer)  │   │ (Infrastructure)  │   │ (Message Broker)  │
│                   │   │                   │   │                   │
│ ┌───────────────┐ │   │ ┌───────────────┐ │   │ ┌───────────────┐ │
│ │basics-svc     │ │   │ │Nacos注册/配置  │ │   │ │  RocketMQ     │ │
│ │ 基础资料服务   │ │   │ │nacos-server   │ │   │ │  (消息队列)   │ │
│ └───────────────┘ │   │ └───────────────┘ │   │ └───────────────┘ │
│ ┌───────────────┐ │   │ ┌───────────────┐ │   │                   │
│ │crm-svc        │ │   │ │Seata分布式事务│ │   │ ┌───────────────┐ │
│ │ 客户关系服务   │ │   │ │seata-server   │ │   │ │  定时任务调度 │ │
│ └───────────────┘ │   │ └───────────────┘ │   │ └───────────────┘ │
│ ┌───────────────┐ │   │ ┌───────────────┐ │   │                   │
│ │order-svc      │ │   │ │Redis集群      │ │   │                   │
│ │ 订单服务       │ │   │ │redis          │ │   │                   │
│ └───────────────┘ │   │ └───────────────┘ │   │                   │
│ ┌───────────────┐ │   │                   │   │                   │
│ │wms-svc        │ │   │                   │   │                   │
│ │ 仓储物流服务   │ │   │                   │   │                   │
│ └───────────────┘ │   │                   │   │                   │
│ ┌───────────────┐ │   │                   │   │                   │
│ │finance-svc    │ │   │                   │   │                   │
│ │ 财务服务       │ │   │                   │   │                   │
│ └───────────────┘ │   │                   │   │                   │
│ ┌───────────────┐ │   │                   │   │                   │
│ │marketing-svc  │ │   │                   │   │                   │
│ │ 营销服务       │ │   │                   │   │                   │
│ └───────────────┘ │   │                   │   │                   │
│ ┌───────────────┐ │   │                   │   │                   │
│ │report-svc     │ │   │                   │   │                   │
│ │ 报表服务       │ │   │                   │   │                   │
│ └───────────────┘ │   │                   │   │                   │
│ ┌───────────────┐ │   │                   │   │                   │
│ │system-svc     │ │   │                   │   │                   │
│ │ 系统管理服务   │ │   │                   │   │                   │
│ └───────────────┘ │   │                   │   │                   │
└───────────────────┘   └───────────────────┘   └───────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              数据层 (Data Layer)                                 │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐  ┌───────────────┐ │
│  │  PostgreSQL     │  │  PostgreSQL     │  │  PostgreSQL     │  │   Redis       │ │
│  │  basics_db      │  │  order_db       │  │  wms_db         │  │   缓存        │ │
│  │  基础资料库      │  │  订单库         │  │  仓储库         │  │               │ │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘  └───────────────┘ │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐                  │
│  │  PostgreSQL     │  │  PostgreSQL     │  │  PostgreSQL     │                  │
│  │  finance_db     │  │  marketing_db   │  │  system_db      │                  │
│  │  财务库         │  │  营销库         │  │  系统库         │                  │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘                  │
└─────────────────────────────────────────────────────────────────────────────────┘
```

### 3.2 微服务模块划分（9个服务）

> **服务粒度说明**：当前采用9个服务的划分粒度是考虑到单台服务器部署的限制。随着业务复杂度增加或团队规模扩大，basics-svc可进一步拆分为独立的服务（product-svc、customer-svc、supplier-svc、warehouse-svc）。

> **环境端口隔离**：由于开发与生产部署在同一服务器，采用端口偏移策略：**开发端口 = 生产端口 + 1000**

| 服务名称 | 生产端口 | 开发端口 | 职责说明 | 主要功能 |
|----------|----------|----------|----------|----------|
| gateway-svc | 8001 | 9001 | API网关 | 路由转发、鉴权、限流、日志 |
| basics-svc | 8010 | 9010 | 基础资料服务 | 组织、商品、供应商、仓库、车辆 |
| crm-svc | 8020 | 9020 | 客户关系服务 | 客户档案、联系人、拜访、投诉 |
| order-svc | 8030 | 9030 | 订单服务 | 销售订单、采购订单、退换货 |
| wms-svc | 8040 | 9040 | 仓储物流服务 | 入库、出库、库存、配送 |
| finance-svc | 8050 | 9050 | 财务服务 | 应收、应付、凭证、成本 |
| marketing-svc | 8060 | 9060 | 营销服务 | 促销、优惠券、活动 |
| report-svc | 8070 | 9070 | 报表服务 | 销售报表、库存报表、财务报表 |
| system-svc | 8080 | 9080 | 系统管理服务 | 权限、用户、配置、日志 |

### 3.3 基础设施端口规范

| 服务名称 | 端口 | 说明 |
|----------|------|------|
| PostgreSQL | 5432 | 主数据库 |
| Redis | 6379 | 缓存服务 |
| Nacos | 8848 | 注册/配置中心 |
| Seata | 8091 | 分布式事务 |
| RocketMQ NameServer | 9876 | 消息队列名称服务 |
| RocketMQ Broker | 10911 | 消息队列代理服务 |
| Nginx HTTP | 80 | Web服务器/反向代理 |
| Nginx HTTPS | 443 | Web服务器/反向代理(SSL) |

### 3.4 端口管理规范

**【强制要求】**

1. **固定端口原则**：每个服务使用固定的端口，禁止使用未在规范中定义的端口。

2. **端口独占原则**：生产端口和开发端口各自独立，互不占用。禁止开发环境使用生产端口，反之亦然。

3. **端口冲突处理**：开发或部署过程中，如果发现规范中定义的端口被其他进程占用，必须先清理占用端口的进程，再启动服务。禁止随意更改服务端口。

4. **端口清理方法**：
   ```bash
   # 查看端口占用情况
   ss -tlnp | grep <端口号>
   
   # 查找占用端口的进程
   lsof -i :<端口号>
   
   # 终止占用端口的进程
   kill -9 <PID>
   ```

5. **端口检查流程**：在启动任何服务前，必须先检查端口是否可用：
   ```bash
   # 检查端口是否空闲
   ss -tlnp | grep <端口号> || echo "端口空闲"
   ```

6. **环境切换规则**：
   - 生产环境服务使用 8xxx 端口
   - 开发环境服务使用 9xxx 端口
   - 开发端口 = 生产端口 + 1000
   - 基础设施端口共用

**当前环境端口占用状态（2026-03-29 检查）：**

| 端口 | 状态 | 占用方 | 说明 |
|------|------|--------|------|
| 8000 | 已占用 | xly-backend | 非ERP系统 |
| 8006 | 已占用 | zhoupu-token-manager | 非ERP系统 |
| 5432 | 已占用 | PostgreSQL (Docker) | ERP基础设施，可复用 |
| 6379 | 已占用 | Redis (Docker) | ERP基础设施，可复用 |
| 80/443 | 已占用 | Nginx | ERP基础设施，可复用 |

**ERP端口可用性（2026-03-29 检查）：**

| 环境 | 端口段 | 状态 |
|------|--------|------|
| 生产环境 | 8001, 8010, 8020, 8030, 8040, 8050, 8060, 8070, 8080 | ✅ 全部空闲 |
| 开发环境 | 9001, 9010, 9020, 9030, 9040, 9050, 9060, 9070, 9080 | ✅ 全部空闲 |
| 基础设施 | 8848, 8091, 9876, 10911 | ✅ 全部空闲 |

### 3.5 服务依赖关系

```
                        ┌─────────────┐
                        │ gateway-svc │
                        └──────┬──────┘
                               │
         ┌─────────────────────┼─────────────────────┐
         │                     │                     │
         ▼                     ▼                     ▼
   ┌───────────┐        ┌───────────┐        ┌───────────┐
   │ basics-svc│        │  system-svc│        │ report-svc│
   │  (核心基础) │        │  (系统支撑) │        │  (数据聚合) │
   └─────┬─────┘        └─────┬─────┘        └─────┬─────┘
         │                    │                    │
         │      ┌─────────────┼─────────────┐      │
         │      │             │             │      │
         ▼      ▼             │             │      │
   ┌───────────┐  ┌───────────┐│             │      │
   │   crm-svc │  │ order-svc ││             │      │
   └─────┬─────┘  └─────┬─────┘             │      │
         │              │   ┌───────────────┘      │
         │              │   │                      │
         │              ▼   ▼                      │
         │        ┌───────────┐                   │
         │        │   wms-svc  │                   │
         │        └─────┬─────┘                   │
         │              │   ┌─────────────────────┘
         │              ▼   ▼
         │        ┌───────────┐     ┌───────────┐
         │        │ finance-svc│────▶│marketing-svc│
         │        └───────────┘     └───────────┘
         │
         └──────────────────────────────────────┐
                                                │
                                         ┌───────┴───────┐
                                         │  基础设施服务  │
                                         │ nacos/redis/  │
                                         │ seata/rocketmq│
                                         └───────────────┘
```

---

## 四、数据库设计规范

### 4.1 库划分策略

| 数据库名 | 用途 | 主要表 |
|----------|------|--------|
| xly_erp_basics_db | 基础资料库 | mst_organization, mst_product, mst_product_sku, mst_supplier, mst_warehouse, mst_vehicle |
| xly_erp_crm_db | 客户关系库 | crm_customer, crm_contact, crm_visit, crm_complaint |
| xly_erp_order_db | 订单业务库 | ord_sales_order, ord_order_item, ord_return_order |
| xly_erp_wms_db | 仓储物流库 | wms_inbound, wms_outbound, wms_inventory, wms_delivery |
| xly_erp_finance_db | 财务库 | fin_receivable, fin_payable, fin_voucher, fin_invoice |
| xly_erp_marketing_db | 营销库 | mkt_promotion, mkt_coupon, mkt_activity |
| xly_erp_system_db | 系统库 | sys_user, sys_role, sys_permission, sys_menu, sys_log |

> **说明**：CRM服务独立使用 crm_db 数据库，统一管理客户档案、联系人、拜访记录、投诉建议等数据。客户主数据（crm_customer）归属CRM服务，与订单、营销等服务通过API交互。

### 4.2 表命名规范

```
命名格式: {模块前缀}_{业务实体}

规则:
1. 使用小写字母，可使用下划线分隔
2. 模块前缀: mst(主数据), crm(客户关系), ord(订单), wms(仓储), fin(财务), mkt(营销), sys(系统)
3. 表名体现业务含义，不超过30个字符
4. 避免使用复数形式
5. 临时表使用 tmp_ 前缀
6. 历史表使用 _history 后缀
```

**示例：**
| 业务含义 | 表名 |
|----------|------|
| 商品主表 | mst_product |
| SKU表 | mst_product_sku |
| 销售订单 | ord_sales_order |
| 销售订单明细 | ord_sales_order_item |
| 库存表 | wms_inventory |
| 系统用户 | sys_user |

### 4.3 字段命名规范

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| 主键 | {实体简称}_id | product_id, order_id |
| 外键 | {实体简称}_id | customer_id, warehouse_id |
| 业务编码 | {类型}_code | product_code, order_no |
| 业务名称 | {类型}_name | product_name, customer_name |
| 状态字段 | status | order_status, inventory_status |
| 数量字段 | {类型}_quantity 或 qty | order_quantity, inventory_qty |
| 金额字段 | {类型}_amount | order_amount, payment_amount |
| 时间字段 | {类型}_time 或 {类型}_at | create_time, expired_at |
| 布尔字段 | is_{描述} 或 has_{描述} | is_deleted, is_active |
| 备注字段 | remark 或 description | remark |

### 4.4 主键策略

**采用 Snowflake 算法生成分布式唯一ID**

```
64位 Snowflake ID 结构:
├── 符号位 (1位): 0
├── 时间戳 (41位): 毫秒级时间差
├── 机器ID (10位): datacenter + workerId
└── 序列号 (12位): 每毫秒递增，最大4096/ms

ID格式: Long类型，JSON中转为String避免精度丢失
```

### 4.5 软删除策略

**【强制要求】所有业务表必须使用软删除**

| 字段 | 类型 | 说明 |
|------|------|------|
| is_deleted | SMALLINT | 0-未删除，1-已删除 |
| deleted_at | TIMESTAMP | 删除时间（可选） |
| deleted_by | BIGINT | 删除人ID（可选） |

### 4.6 公共字段规范

**【所有业务表必须包含】**

| 字段名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| id | BIGINT | next_id() | 主键 (Snowflake) |
| created_at | TIMESTAMP | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | NULL | 创建人ID |
| updated_at | TIMESTAMP | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | NULL | 更新人ID |
| is_deleted | SMALLINT | 0 | 删除标记(0/1) |
| version | BIGINT | 0 | 乐观锁版本号 |

**【特定表可选字段】**

| 字段名 | 类型 | 说明 |
|--------|------|------|
| tenant_id | BIGINT | 租户ID (多租户系统) |
| company_id | BIGINT | 公司ID |
| remark | VARCHAR(500) | 备注 |
| ext_json | JSONB | 扩展字段 |

### 4.7 Redis Key 命名规范

**Key格式：** `erp:{module}:{entity}:{id}`

**示例：**
```
erp:basics:product:123456789      # 商品缓存
erp:order:order:987654321         # 订单缓存
erp:wms:inventory:warehouse:001   # 库存缓存
erp:system:user:token:abc123      # 用户Token
```

### 4.8 Flyway 版本化管理策略

**采用 Flyway 进行数据库版本化管理：**

**迁移脚本目录结构：**
```
script/sql/migration/
├── xly_erp_system_db/
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_sys_user.sql
│   └── ...
├── xly_erp_basics_db/
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_mst_organization.sql
│   └── ...
├── xly_erp_crm_db/
│   ├── V1.0.0__init_schema.sql
│   ├── V1.0.1__create_crm_customer.sql
│   └── ...
├── xly_erp_order_db/
├── xly_erp_wms_db/
├── xly_erp_finance_db/
└── xly_erp_marketing_db/
```

**迁移脚本命名规则：**
- 格式：`V{版本号}__{描述}.sql`
- 示例：`V1.0.1__create_sys_user.sql`
- 版本号递增，不可重复
- 开发时按需创建迁移脚本

---

## 五、API接口规范

### 5.1 RESTful API 设计规范

**URL 设计规范：**

| 规则 | 说明 | 示例 |
|------|------|------|
| 使用小写字母 | URL 不区分大小写 | /basics/product |
| 用 - 分隔 | 多单词用连字符 | /order/sales-order |
| 用 / 分层 | 层级反映资源关系 | /order/orders/123/items |
| 用复数名词 | 资源使用复数形式 | /basics/products |
| 避免动词 | 用 HTTP 方法表示操作 | GET /order/orders/123 |
| 用 query 参数 | 过滤、排序、分页用参数 | /order/orders?status=PENDING |

**HTTP 方法映射：**

| 方法 | 语义 | 路径示例 | 说明 |
|------|------|----------|------|
| GET | 查询 | GET /basics/products | 查询列表 |
| GET | 查询 | GET /basics/products/123 | 查询详情 |
| POST | 创建 | POST /basics/products | 创建资源 |
| PUT | 完整更新 | PUT /basics/products/123 | 提交完整资源 |
| PATCH | 部分更新 | PATCH /basics/products/123 | 更新部分字段 |
| DELETE | 删除 | DELETE /basics/products/123 | 软删除资源 |

### 5.2 请求/响应格式

**请求头要求：**
```
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}
```

**成功响应格式 - 单条数据：**
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 123,
    "code": "P001",
    "name": "可口可乐500ml"
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

**成功响应格式 - 分页数据：**
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [...],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": "2024-01-15T10:30:00Z"
}
```

### 5.3 错误码规范

**错误码结构：6位数字错误码**
```
├── 系统码 (2位): 10-网关 20-基础资料 30-订单 40-仓储 50-财务 60-营销 90-系统
├── 业务域 (2位): 01-商品 02-客户 03-供应商 04-组织 等
└── 序号 (2位): 每类错误的具体序号
```

**全局错误码（所有服务通用）：**

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 100000 | 请求成功 | 200 |
| 100001 | 系统繁忙，请稍后重试 | 500 |
| 100002 | 参数校验失败 | 400 |
| 100003 | 认证失败 | 401 |
| 100004 | 权限不足 | 403 |
| 100005 | 资源不存在 | 404 |
| 100006 | 资源已存在 | 409 |
| 100007 | 请求过于频繁 | 429 |

**业务错误码示例：**

| 错误码 | 说明 | 业务场景 |
|--------|------|----------|
| 200101 | 商品编码已存在 | 创建商品时编码重复 |
| 200102 | 商品分类不存在 | 设置商品分类时分类ID无效 |
| 300101 | 订单不存在 | 查询/修改订单时ID无效 |
| 300102 | 订单状态不允许操作 | 已取消订单不允许审核 |
| 400101 | 库存不足 | 出库时库存不够 |
| 500101 | 客户信用额度不足 | 下单时超出信用额度 |
| 900101 | 登录令牌无效 | Token过期或被篡改 |

### 5.4 分页规范

**分页请求参数：**
```
GET /basics/products?page=1&size=10&sort=createdAt,desc
```

| 参数 | 类型 | 说明 |
|------|------|------|
| page | int | 页码，从1开始，默认1 |
| size | int | 每页条数，默认10，最大100 |
| sort | string | 排序字段和方向 |

---

## 六、代码目录结构

### 6.1 后端Java项目结构

> **环境隔离说明**：由于开发与生产环境部署在同一台服务器，项目结构需支持多环境配置隔离。

```
erp-system/
├── erp-parent/                        # 父工程 (POM)
│   ├── pom.xml
│   │
│   ├── erp-common/                    # 公共模块
│   │   └── src/main/java/com/fmc/erp/common/
│   │       ├── annotation/            # 自定义注解
│   │       ├── aspect/                # AOP切面
│   │       ├── config/                # 通用配置
│   │       ├── constant/              # 常量定义
│   │       ├── domain/                # DO/DTO/VO
│   │       │   ├── entity/            # 实体类
│   │       │   ├── dto/               # 数据传输对象
│   │       │   └── vo/                # 视图对象
│   │       ├── enums/                 # 枚举类
│   │       ├── exception/             # 异常定义
│   │       ├── id/                    # ID生成器
│   │       └── util/                  # 工具类
│   │
│   ├── erp-gateway/                   # 网关服务
│   │   └── src/main/resources/
│   │       ├── application.yml        # 公共配置
│   │       ├── application-dev.yml    # 开发环境配置（端口9001）
│   │       ├── application-prod.yml   # 生产环境配置（端口8001）
│   │       └── bootstrap.yml          # Nacos引导配置
│   │
│   ├── erp-basics/                    # 基础资料服务
│   │   └── src/main/
│   │       ├── java/com/fmc/erp/basics/
│   │       │   ├── controller/        # 控制器层
│   │       │   ├── service/           # 服务层
│   │       │   ├── mapper/            # 数据访问层
│   │       │   ├── entity/            # 实体类
│   │       │   ├── dto/               # 数据传输对象
│   │       │   └── vo/                # 视图对象
│   │       └── resources/
│   │           ├── application.yml    # 公共配置
│   │           ├── application-dev.yml # 开发环境配置（端口9010）
│   │           ├── application-prod.yml # 生产环境配置（端口8010）
│   │           └── bootstrap.yml      # Nacos引导配置
│   │
│   ├── erp-crm/                       # 客户关系服务
│   ├── erp-order/                     # 订单服务
│   ├── erp-wms/                       # 仓储物流服务
│   ├── erp-finance/                   # 财务服务
│   ├── erp-marketing/                 # 营销服务
│   ├── erp-report/                    # 报表服务
│   └── erp-system/                    # 系统管理服务
│
├── config/                            # 配置文件目录
│   ├── nacos/                         # Nacos配置
│   │   ├── dev/                       # 开发环境配置
│   │   │   ├── shared-configs.yaml    # 公共配置
│   │   │   ├── gateway-svc.yaml       # 网关服务配置
│   │   │   ├── basics-svc.yaml        # 基础资料服务配置
│   │   │   ├── crm-svc.yaml           # 客户关系服务配置
│   │   │   ├── order-svc.yaml         # 订单服务配置
│   │   │   ├── wms-svc.yaml           # 仓储服务配置
│   │   │   ├── finance-svc.yaml       # 财务服务配置
│   │   │   ├── marketing-svc.yaml     # 营销服务配置
│   │   │   ├── report-svc.yaml        # 报表服务配置
│   │   │   └── system-svc.yaml        # 系统服务配置
│   │   └── prod/                      # 生产环境配置
│   │       ├── shared-configs.yaml    # 公共配置
│   │       ├── gateway-svc.yaml
│   │       ├── basics-svc.yaml
│   │       ├── crm-svc.yaml
│   │       ├── order-svc.yaml
│   │       ├── wms-svc.yaml
│   │       ├── finance-svc.yaml
│   │       ├── marketing-svc.yaml
│   │       ├── report-svc.yaml
│   │       └── system-svc.yaml
│   └── seata/                         # Seata配置
│       └── application.yml
│
├── script/                            # 脚本目录
│   ├── sql/                           # SQL脚本
│   │   └── migration/                 # Flyway迁移脚本
│   └── shell/                         # Shell脚本
│       ├── start-middleware.sh        # 启动基础设施服务
│       ├── start-dev.sh               # 启动开发环境
│       ├── start-prod.sh              # 启动生产环境
│       ├── stop-dev.sh                # 停止开发环境
│       ├── stop-prod.sh               # 停止生产环境
│       └── switch-env.sh              # 环境切换脚本
│
└── docker/                            # Docker配置
    ├── docker-compose.middleware.yml  # 基础设施服务（开发生产共用）
    ├── docker-compose.dev.yml         # 开发环境微服务
    ├── docker-compose.prod.yml        # 生产环境微服务
    ├── .env.dev                       # 开发环境变量
    ├── .env.prod                      # 生产环境变量
    ├── nginx/                         # Nginx配置
    │   ├── nginx.dev.conf             # 开发环境Nginx配置
    │   └── nginx.prod.conf            # 生产环境Nginx配置
    └── dockerfiles/                   # Dockerfile目录
        ├── Dockerfile.service         # 通用服务镜像
        ├── Dockerfile.gateway         # 网关镜像
        └── Dockerfile.nginx           # Nginx镜像
```

**后端服务资源配置文件说明：**

| 文件 | 用途 | 说明 |
|------|------|------|
| application.yml | 公共配置 | 所有环境共享的基础配置 |
| application-dev.yml | 开发配置 | 开发环境特有配置，端口9xxx，数据库schema添加dev_前缀 |
| application-prod.yml | 生产配置 | 生产环境特有配置，端口8xxx |
| bootstrap.yml | Nacos引导 | 配置Nacos地址和命名空间ID |

### 6.2 前端React项目结构

> **环境隔离说明**：前端需区分开发/生产环境的API地址和构建产物。

```
erp-web/
├── public/                           # 静态资源
├── src/
│   ├── api/                          # API接口层
│   │   ├── http.ts                   # axios封装
│   │   ├── basics/                   # 基础资料接口
│   │   ├── order/                    # 订单接口
│   │   ├── wms/                      # 仓储接口
│   │   ├── finance/                  # 财务接口
│   │   └── system/                   # 系统接口
│   │
│   ├── assets/                       # 静态资源
│   │   ├── images/
│   │   └── styles/
│   │
│   ├── components/                   # 公共组件
│   │   ├── common/                   # 通用组件
│   │   ├── form/                     # 表单组件
│   │   └── table/                    # 表格组件
│   │
│   ├── composables/                  # 组合式函数 (Hooks)
│   │   ├── useTable.ts
│   │   ├── useForm.ts
│   │   └── useAuth.ts
│   │
│   ├── layouts/                      # 布局组件
│   │   └── MainLayout.tsx
│   │
│   ├── pages/                        # 页面组件
│   │   ├── basics/                   # 基础资料模块
│   │   │   ├── product/
│   │   │   ├── customer/
│   │   │   └── supplier/
│   │   ├── order/                    # 订单模块
│   │   ├── wms/                      # 仓储物流模块
│   │   ├── finance/                  # 财务模块
│   │   ├── marketing/                # 营销模块
│   │   ├── report/                   # 报表模块
│   │   └── system/                   # 系统模块
│   │
│   ├── router/                       # 路由配置
│   │   ├── index.ts
│   │   └── guards/
│   │
│   ├── store/                        # 状态管理
│   │   └── modules/
│   │
│   ├── types/                        # TypeScript类型定义
│   ├── utils/                        # 工具函数
│   │
│   ├── App.tsx
│   └── main.tsx
│
├── .env                              # 公共环境变量
├── .env.development                  # 开发环境变量（API: localhost:9001）
├── .env.production                   # 生产环境变量（API: localhost:8001）
├── .env.development.local            # 本地开发覆盖（gitignore）
├── .env.production.local             # 本地生产覆盖（gitignore）
│
├── dist/                             # 生产构建产物
│   ├── index.html
│   └── assets/
├── dist-dev/                         # 开发构建产物（用于测试）
│   ├── index.html
│   └── assets/
│
├── package.json
├── tsconfig.json
├── vite.config.ts                    # Vite配置
└── README.md
```

**前端环境变量文件说明：**

| 文件 | 用途 | 示例内容 |
|------|------|----------|
| .env | 公共变量 | `VITE_APP_TITLE=ERP系统` |
| .env.development | 开发环境 | `VITE_API_BASE_URL=http://localhost:9001` |
| .env.production | 生产环境 | `VITE_API_BASE_URL=http://localhost:8001` |
| .env.*.local | 本地覆盖 | 敏感配置，不提交到Git |

**package.json 构建脚本示例：**

```json
{
  "scripts": {
    "dev": "vite --mode development",
    "build": "vite build --mode production",
    "build:dev": "vite build --mode development --outDir dist-dev",
    "build:prod": "vite build --mode production --outDir dist",
    "preview": "vite preview",
    "preview:dev": "vite preview --outDir dist-dev"
  }
}
```

### 6.3 配置文件管理规范

> **核心原则**：开发环境与生产环境的配置必须分离，避免配置混淆导致的生产事故。

#### 6.3.1 后端配置分层策略

| 配置层级 | 文件位置 | 优先级 | 说明 |
|----------|----------|--------|------|
| Nacos配置中心 | `config/nacos/{env}/` | 最高 | 动态配置，支持热更新 |
| 环境配置文件 | `application-{profile}.yml` | 中 | 环境特定配置 |
| 公共配置文件 | `application.yml` | 最低 | 默认配置 |

**Nacos 命名空间规划：**

| 环境 | 命名空间ID | 说明 |
|------|------------|------|
| 开发环境 | `dev` | 开发调试使用 |
| 生产环境 | `prod` | 生产部署使用 |

**后端配置文件示例（application-dev.yml）：**

```yaml
server:
  port: 9010  # 开发端口 = 生产端口 + 1000

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/xly_erp_basics_db?currentSchema=dev
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  
  cloud:
    nacos:
      discovery:
        namespace: dev
      config:
        namespace: dev
```

#### 6.3.2 前端环境变量规范

| 文件 | 用途 | 示例内容 |
|------|------|----------|
| `.env` | 公共变量 | `VITE_APP_TITLE=ERP系统` |
| `.env.development` | 开发环境 | `VITE_API_BASE_URL=http://localhost:9001` |
| `.env.production` | 生产环境 | `VITE_API_BASE_URL=http://localhost:8001` |
| `.env.*.local` | 本地覆盖 | 敏感配置，不提交到Git |

**前端环境变量命名规范：**

- 必须以 `VITE_` 前缀开头（Vite 要求）
- 使用大写字母和下划线分隔
- 命名应体现变量用途

#### 6.3.3 Docker 环境隔离

| 文件 | 用途 | 说明 |
|------|------|------|
| `docker-compose.middleware.yml` | 基础设施 | 开发生产共用，包含 PostgreSQL、Redis、Nacos、Seata、RocketMQ |
| `docker-compose.dev.yml` | 开发服务 | 端口9xxx，挂载本地代码，支持热重载 |
| `docker-compose.prod.yml` | 生产服务 | 端口8xxx，使用生产镜像，资源限制 |
| `.env.dev` | 开发环境变量 | 开发环境的敏感配置 |
| `.env.prod` | 生产环境变量 | 生产环境的敏感配置 |

**Docker Compose 环境变量文件示例：**

```bash
# .env.dev
COMPOSE_PROJECT_NAME=erp-dev
POSTGRES_DB=erp_dev
POSTGRES_USER=erp_dev
POSTGRES_PASSWORD=dev_password_123
REDIS_PASSWORD=dev_redis_123

# .env.prod
COMPOSE_PROJECT_NAME=erp-prod
POSTGRES_DB=erp_prod
POSTGRES_USER=erp_prod
POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
REDIS_PASSWORD=${REDIS_PASSWORD}
```

#### 6.3.4 敏感配置管理

**【强制要求】**

1. **禁止明文存储**：敏感配置（数据库密码、API密钥、Token等）禁止明文写入配置文件
2. **环境变量注入**：使用 `.env.local` 或系统环境变量方式管理
3. **Git 忽略**：`.env.*.local` 文件必须加入 `.gitignore`
4. **Nacos 加密**：生产环境敏感配置通过 Nacos 加密存储
5. **权限控制**：生产环境配置仅限管理员访问

**.gitignore 配置示例：**

```gitignore
# 环境变量
.env.*.local
.env.dev
.env.prod

# 本地配置覆盖
*.local.yml
*.local.yaml
```

### 6.4 环境操作指南

#### 6.4.1 环境启动命令

**启动基础设施（开发生产共用）：**

```bash
# 启动所有基础设施服务
docker-compose -f docker/docker-compose.middleware.yml up -d

# 查看基础设施状态
docker-compose -f docker/docker-compose.middleware.yml ps

# 停止基础设施
docker-compose -f docker/docker-compose.middleware.yml down
```

**启动开发环境：**

```bash
# 方式一：Docker Compose 启动所有开发服务
docker-compose -f docker/docker-compose.dev.yml up -d

# 方式二：使用脚本启动
./script/shell/start-dev.sh

# 仅启动特定服务
docker-compose -f docker/docker-compose.dev.yml up -d basics-svc order-svc

# 查看开发服务日志
docker-compose -f docker/docker-compose.dev.yml logs -f basics-svc
```

**启动生产环境：**

```bash
# 方式一：Docker Compose 启动所有生产服务
docker-compose -f docker/docker-compose.prod.yml up -d

# 方式二：使用脚本启动
./script/shell/start-prod.sh

# 仅启动特定服务
docker-compose -f docker/docker-compose.prod.yml up -d basics-svc order-svc
```

**启动前端：**

```bash
# 开发模式
npm run dev                    # 启动开发服务器，访问 http://localhost:5173

# 构建产物
npm run build:dev              # 构建开发环境产物到 dist-dev/
npm run build:prod             # 构建生产环境产物到 dist/

# 预览构建产物
npm run preview:dev            # 预览开发构建产物
npm run preview                # 预览生产构建产物
```

#### 6.4.2 环境切换流程

**后端服务切换：**

```bash
# 方式一：修改 JVM 启动参数
java -jar erp-basics.jar --spring.profiles.active=dev

# 方式二：设置环境变量
export SPRING_PROFILES_ACTIVE=dev
java -jar erp-basics.jar

# 方式三：使用 Nacos 命名空间
# 在 bootstrap.yml 中配置 spring.cloud.nacos.config.namespace=dev
```

**前端构建切换：**

```bash
# 开发环境构建
npm run build:dev              # 使用 .env.development 配置

# 生产环境构建
npm run build:prod             # 使用 .env.production 配置
```

**一键切换脚本：**

```bash
# 切换到开发环境
./script/shell/switch-env.sh dev

# 切换到生产环境
./script/shell/switch-env.sh prod
```

#### 6.4.3 注意事项

**【重要提醒】**

1. **环境同时运行**：开发环境和生产环境可以**同时运行**，通过端口区分
2. **基础设施共用**：PostgreSQL、Redis、Nacos 等基础设施服务**共用**
3. **数据库隔离**：开发环境使用 `dev_` 前缀的 Schema，生产环境使用默认 Schema
4. **缓存隔离**：Redis Key 使用不同前缀区分环境（`erp:dev:` vs `erp:prod:`）
5. **Nacos 隔离**：使用不同命名空间隔离配置
6. **端口规则**：开发端口 = 生产端口 + 1000

**数据库 Schema 规划：**

| 环境 | Schema 前缀 | 示例 |
|------|-------------|------|
| 开发环境 | `dev_` | `dev.mst_product` |
| 生产环境 | 无前缀 | `public.mst_product` |

**Redis Key 前缀规划：**

| 环境 | Key 前缀 | 示例 |
|------|----------|------|
| 开发环境 | `erp:dev:` | `erp:dev:basics:product:123` |
| 生产环境 | `erp:prod:` | `erp:prod:basics:product:123` |

#### 6.4.4 常见问题排查

| 问题 | 可能原因 | 解决方案 |
|------|----------|----------|
| 端口被占用 | 其他进程占用端口 | 检查端口占用：`ss -tlnp \| grep <端口>` |
| 服务无法注册到 Nacos | 命名空间配置错误 | 检查 bootstrap.yml 中的 namespace 配置 |
| 数据库连接失败 | Schema 不存在 | 确保创建了对应的开发 Schema |
| 前端 API 请求失败 | 环境变量配置错误 | 检查 .env 文件中的 API 地址 |
| Redis 数据冲突 | 环境未隔离 | 使用不同 Key 前缀区分环境 |

### 6.5 Nginx 路由规则

> **核心问题**：开发与生产环境共用同一 Nginx 服务（端口 80/443），需通过路由规则区分环境请求。

#### 6.5.1 访问地址规划

**方案A：路径前缀区分（推荐）**

```
访问地址规划：
├── https://erp.example.com/           → 生产环境前端
├── https://erp.example.com/api/       → 生产环境API（转发到 gateway:8001）
├── https://erp.example.com/dev/       → 开发环境前端（仅内网访问）
└── https://erp.example.com/dev-api/   → 开发环境API（仅内网访问，转发到 gateway:9001）
```

**方案B：域名区分（可选）**

```
访问地址规划：
├── https://erp.example.com/           → 生产环境前端
├── https://erp.example.com/api/       → 生产环境API
├── https://dev.erp.example.com/       → 开发环境前端
└── https://dev.erp.example.com/api/   → 开发环境API
```

#### 6.5.2 Nginx 配置示例

**统一配置文件（nginx.conf）：**

```nginx
server {
    listen 80;
    server_name erp.example.com;
    
    # 强制 HTTPS（生产环境启用）
    # return 301 https://$host$request_uri;

    # ========== 生产环境 ==========
    
    # 生产环境前端
    location / {
        root /usr/share/nginx/html/dist;
        try_files $uri $uri/ /index.html;
        
        # 生产环境缓存策略
        location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
            expires 1y;
            add_header Cache-Control "public, immutable";
        }
    }

    # 生产环境 API
    location /api/ {
        proxy_pass http://gateway-svc:8001/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # API 超时设置
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
    }

    # ========== 开发环境（仅内网访问） ==========
    
    # 开发环境前端
    location /dev/ {
        alias /usr/share/nginx/html/dist-dev/;
        try_files $uri $uri/ /dev/index.html;
        
        # 仅允许内网访问
        allow 10.0.0.0/8;
        allow 172.16.0.0/12;
        allow 192.168.0.0/16;
        allow 127.0.0.1;
        deny all;
    }

    # 开发环境 API
    location /dev-api/ {
        proxy_pass http://gateway-svc:9001/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # 仅允许内网访问
        allow 10.0.0.0/8;
        allow 172.16.0.0/12;
        allow 192.168.0.0/16;
        allow 127.0.0.1;
        deny all;
        
        # 开发环境不限制超时
        proxy_connect_timeout 300s;
        proxy_send_timeout 300s;
        proxy_read_timeout 300s;
    }

    # ========== 健康检查 ==========
    location /health {
        access_log off;
        return 200 "OK";
        add_header Content-Type text/plain;
    }
}
```

#### 6.5.3 前端适配调整

**开发环境前端路由配置（vite.config.ts）：**

```typescript
// 开发环境需要设置 base 路径
export default defineConfig(({ mode }) => ({
  base: mode === 'development' ? '/dev/' : '/',
  // ...其他配置
}));
```

**前端 API 请求配置：**

```typescript
// src/api/http.ts
const getBaseURL = () => {
  if (import.meta.env.MODE === 'development') {
    // 开发环境使用 /dev-api/ 前缀
    return '/dev-api';
  }
  return '/api';
};

const http = axios.create({
  baseURL: getBaseURL(),
  timeout: 60000,
});
```

#### 6.5.4 访问权限控制

**【强制要求】**

1. **生产环境**：对外公开，允许所有 IP 访问
2. **开发环境**：仅限内网访问，禁止公网访问
3. **访问控制方式**：
   - 使用 Nginx `allow/deny` 指令限制 IP
   - 或在网关层添加 IP 白名单过滤器

### 6.6 日志隔离规范

> **核心问题**：开发与生产环境日志混合会导致排查困难、磁盘空间浪费。

#### 6.6.1 日志目录规划

```
/var/log/erp/
├── dev/                           # 开发环境日志
│   ├── gateway/
│   │   ├── gateway.log            # 应用日志
│   │   └── gateway-error.log      # 错误日志
│   ├── basics/
│   │   ├── basics.log
│   │   └── basics-error.log
│   ├── crm/
│   ├── order/
│   ├── wms/
│   ├── finance/
│   ├── marketing/
│   ├── report/
│   └── system/
│
└── prod/                          # 生产环境日志
    ├── gateway/
    │   ├── gateway.log
    │   └── gateway-error.log
    ├── basics/
    ├── crm/
    ├── order/
    ├── wms/
    ├── finance/
    ├── marketing/
    ├── report/
    └── system/
```

#### 6.6.2 日志配置示例

**application-dev.yml：**

```yaml
logging:
  file:
    path: /var/log/erp/dev
    name: ${logging.file.path}/${spring.application.name}/${spring.application.name}.log
  level:
    root: DEBUG
    com.fmc.erp: DEBUG
  logback:
    rollingpolicy:
      max-file-size: 100MB
      max-history: 7
      total-size-cap: 1GB
```

**application-prod.yml：**

```yaml
logging:
  file:
    path: /var/log/erp/prod
    name: ${logging.file.path}/${spring.application.name}/${spring.application.name}.log
  level:
    root: INFO
    com.fmc.erp: INFO
  logback:
    rollingpolicy:
      max-file-size: 500MB
      max-history: 30
      total-size-cap: 10GB
```

#### 6.6.3 日志保留策略

| 环境 | 保留天数 | 单文件大小 | 总大小限制 | 日志级别 |
|------|----------|------------|------------|----------|
| 开发环境 | 7天 | 100MB | 1GB | DEBUG |
| 生产环境 | 30天 | 500MB | 10GB | INFO |

#### 6.6.4 Docker 挂载配置

**docker-compose.dev.yml 示例：**

```yaml
services:
  basics-svc:
    volumes:
      - /var/log/erp/dev/basics:/var/log/erp/dev/basics
```

**docker-compose.prod.yml 示例：**

```yaml
services:
  basics-svc:
    volumes:
      - /var/log/erp/prod/basics:/var/log/erp/prod/basics
```

### 6.7 Docker 资源限制

> **核心问题**：开发与生产环境共用服务器，需防止资源争抢影响生产环境。

#### 6.7.1 资源分配原则

1. **生产优先**：生产环境资源分配优先于开发环境
2. **资源隔离**：通过 Docker 资源限制防止单个服务占用过多资源
3. **弹性预留**：为突发流量预留一定资源余量

#### 6.7.2 资源分配表

| 服务 | 生产CPU | 生产内存 | 开发CPU | 开发内存 | 说明 |
|------|---------|----------|---------|----------|------|
| gateway | 1核 | 1GB | 0.5核 | 512MB | 网关轻量级 |
| basics | 2核 | 2GB | 1核 | 1GB | 核心服务 |
| crm | 1核 | 1GB | 0.5核 | 512MB | 客户关系 |
| order | 2核 | 2GB | 1核 | 1GB | 订单核心 |
| wms | 2核 | 2GB | 1核 | 1GB | 仓储核心 |
| finance | 1核 | 1GB | 0.5核 | 512MB | 财务服务 |
| marketing | 1核 | 1GB | 0.5核 | 512MB | 营销服务 |
| report | 1核 | 2GB | 0.5核 | 1GB | 报表内存较大 |
| system | 1核 | 1GB | 0.5核 | 512MB | 系统服务 |
| **总计** | **12核** | **13GB** | **6核** | **7GB** | |

> **注意**：总资源需小于服务器实际配置，建议预留 30% 余量。

#### 6.7.3 Docker Compose 配置

**docker-compose.prod.yml 示例：**

```yaml
services:
  gateway-svc:
    image: erp/gateway:latest
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
    restart: always
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8001/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  basics-svc:
    image: erp/basics:latest
    deploy:
      resources:
        limits:
          cpus: '2.0'
          memory: 2G
        reservations:
          cpus: '1.0'
          memory: 1G
    restart: always

  # ...其他生产服务配置类似
```

**docker-compose.dev.yml 示例：**

```yaml
services:
  gateway-svc:
    image: erp/gateway:dev
    deploy:
      resources:
        limits:
          cpus: '0.5'
          memory: 512M
        reservations:
          cpus: '0.25'
          memory: 256M
    volumes:
      # 开发环境挂载本地代码，支持热重载
      - ../erp-parent/erp-gateway/target:/app
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - JAVA_OPTS=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005

  basics-svc:
    image: erp/basics:dev
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
    volumes:
      - ../erp-parent/erp-basics/target:/app

  # ...其他开发服务配置类似
```

### 6.8 数据库用户权限隔离

> **核心问题**：开发环境误操作生产数据的风险，需通过数据库用户权限隔离保护生产数据。

#### 6.8.1 数据库用户规划

| 用户名 | 用途 | 权限 | 可访问Schema |
|--------|------|------|--------------|
| `xly_erp_dev` | 开发环境应用 | SELECT, INSERT, UPDATE, DELETE | `dev` |
| `xly_erp_prod` | 生产环境应用 | SELECT, INSERT, UPDATE, DELETE | `public` |
| `xly_erp_admin` | 数据库管理员 | ALL PRIVILEGES | 所有Schema |
| `xly_erp_readonly` | 只读查询 | SELECT | `public`（用于报表/审计） |

#### 6.8.2 PostgreSQL 用户创建脚本

```sql
-- ============================================
-- 创建开发环境用户
-- ============================================
CREATE USER xly_erp_dev WITH PASSWORD '${DEV_DB_PASSWORD}';

-- 授予开发Schema权限
GRANT USAGE ON SCHEMA dev TO xly_erp_dev;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA dev TO xly_erp_dev;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA dev TO xly_erp_dev;
ALTER DEFAULT PRIVILEGES IN SCHEMA dev 
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO xly_erp_dev;
ALTER DEFAULT PRIVILEGES IN SCHEMA dev 
    GRANT USAGE, SELECT ON SEQUENCES TO xly_erp_dev;

-- 禁止开发用户访问生产Schema
REVOKE ALL ON SCHEMA public FROM xly_erp_dev;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM xly_erp_dev;

-- ============================================
-- 创建生产环境用户
-- ============================================
CREATE USER xly_erp_prod WITH PASSWORD '${PROD_DB_PASSWORD}';

-- 授予生产Schema权限
GRANT USAGE ON SCHEMA public TO xly_erp_prod;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO xly_erp_prod;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO xly_erp_prod;
ALTER DEFAULT PRIVILEGES IN SCHEMA public 
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO xly_erp_prod;
ALTER DEFAULT PRIVILEGES IN SCHEMA public 
    GRANT USAGE, SELECT ON SEQUENCES TO xly_erp_prod;

-- 禁止生产用户访问开发Schema
REVOKE ALL ON SCHEMA dev FROM xly_erp_prod;

-- ============================================
-- 创建只读用户（用于报表/审计）
-- ============================================
CREATE USER xly_erp_readonly WITH PASSWORD '${READONLY_DB_PASSWORD}';
GRANT USAGE ON SCHEMA public TO xly_erp_readonly;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO xly_erp_readonly;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT ON TABLES TO xly_erp_readonly;

-- ============================================
-- 创建管理员用户（谨慎使用）
-- ============================================
CREATE USER xly_erp_admin WITH PASSWORD '${ADMIN_DB_PASSWORD}' SUPERUSER;
```

#### 6.8.3 应用配置调整

**application-dev.yml：**

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/xly_erp_basics_db?currentSchema=dev
    username: xly_erp_dev
    password: ${DB_DEV_PASSWORD}
```

**application-prod.yml：**

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/xly_erp_basics_db?currentSchema=public
    username: xly_erp_prod
    password: ${DB_PROD_PASSWORD}
```

#### 6.8.4 安全建议

**【强制要求】**

1. **密码管理**：数据库密码通过环境变量注入，禁止硬编码
2. **权限最小化**：应用用户仅授予必要权限，禁止授予 DDL 权限
3. **管理员管控**：`xly_erp_admin` 用户仅由数据库管理员掌握
4. **审计日志**：生产环境开启数据库审计日志

### 6.9 消息队列 Topic 隔离

> **核心问题**：RocketMQ 消息如果不隔离，开发环境消息可能被生产环境消费，造成数据混乱。

#### 6.9.1 Topic 命名规范

```
Topic格式: {环境}_{业务模块}_{消息类型}

示例：
├── dev_order_created          # 开发环境-订单创建消息
├── dev_order_cancelled        # 开发环境-订单取消消息
├── dev_inventory_updated      # 开发环境-库存更新消息
├── dev_payment_completed      # 开发环境-支付完成消息
├── prod_order_created         # 生产环境-订单创建消息
├── prod_order_cancelled       # 生产环境-订单取消消息
├── prod_inventory_updated     # 生产环境-库存更新消息
└── prod_payment_completed     # 生产环境-支付完成消息
```

#### 6.9.2 消费者组命名规范

```
消费者组格式: {环境}_{服务名}_{消费者名称}

示例：
├── dev_order_service_order_consumer    # 开发环境-订单服务消费者
├── dev_wms_service_inventory_consumer  # 开发环境-仓储服务消费者
├── prod_order_service_order_consumer   # 生产环境-订单服务消费者
└── prod_wms_service_inventory_consumer # 生产环境-仓储服务消费者
```

#### 6.9.3 配置示例

**application-dev.yml：**

```yaml
rocketmq:
  name-server: localhost:9876
  producer:
    group: dev-erp-producer
    # 发送消息超时时间
    send-message-timeout: 3000
    # 消息最大大小
    max-message-size: 4194304
  consumer:
    # 消费者组前缀
    group-prefix: dev_
  
# Topic 配置（可抽取到公共配置）
erp:
  rocketmq:
    topic-prefix: dev_
    topics:
      order-created: dev_order_created
      order-cancelled: dev_order_cancelled
      inventory-updated: dev_inventory_updated
```

**application-prod.yml：**

```yaml
rocketmq:
  name-server: localhost:9876
  producer:
    group: prod-erp-producer
    send-message-timeout: 3000
    max-message-size: 4194304
  consumer:
    group-prefix: prod_

erp:
  rocketmq:
    topic-prefix: prod_
    topics:
      order-created: prod_order_created
      order-cancelled: prod_order_cancelled
      inventory-updated: prod_inventory_updated
```

#### 6.9.4 代码中使用

**消息发送示例：**

```java
@Service
public class OrderMessageService {
    
    @Value("${erp.rocketmq.topics.order-created}")
    private String orderCreatedTopic;
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    
    public void sendOrderCreatedMessage(OrderDTO order) {
        rocketMQTemplate.asyncSend(orderCreatedTopic, order, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("订单创建消息发送成功: {}", sendResult.getMsgId());
            }
            
            @Override
            public void onException(Throwable e) {
                log.error("订单创建消息发送失败", e);
            }
        });
    }
}
```

#### 6.9.5 Topic 规划表

| Topic 名称 | 生产者 | 消费者 | 说明 |
|------------|--------|--------|------|
| `{env}_order_created` | order-svc | wms-svc, finance-svc | 订单创建通知 |
| `{env}_order_cancelled` | order-svc | wms-svc, finance-svc | 订单取消通知 |
| `{env}_inventory_updated` | wms-svc | order-svc | 库存变更通知 |
| `{env}_payment_completed` | finance-svc | order-svc, crm-svc | 支付完成通知 |
| `{env}_delivery_started` | wms-svc | order-svc, crm-svc | 配送开始通知 |
| `{env}_delivery_completed` | wms-svc | order-svc, crm-svc | 配送完成通知 |

> `{env}` 替换为 `dev` 或 `prod`

---

## 七、Git分支管理规范（GitFlow）

### 7.1 分支类型

| 分支类型 | 命名格式 | 说明 | 保护级别 |
|----------|----------|------|----------|
| 主分支 | main | 生产环境代码 | 最高（禁止直接推送） |
| 开发分支 | develop | 开发主分支 | 高（需要MR审批） |
| 功能分支 | feature/{issue-id}-{描述} | 功能开发 | 中 |
| 发布分支 | release/{版本号} | 发布准备 | 高 |
| 修复分支 | bugfix/{issue-id}-{描述} | Bug修复 | 中 |
| 紧急修复 | hotfix/{issue-id}-{描述} | 紧急修复 | 高 |

### 7.2 分支命名规则

- 使用**小写字母**和**中划线分隔**
- 长度控制在**3-50个字符**
- 描述使用**有意义的英文单词**
- 必须包含**关联的Issue编号**（如适用）

**示例：**
```
feature/ERP-123-order-import
feature/ERP-456-inventory-alert
bugfix/ERP-789-fix-order-null
hotfix/ERP-202-critial-auth-bypass
```

### 7.3 分支操作流程

```bash
# 1. 拉取最新代码
git checkout develop
git pull origin develop

# 2. 创建功能分支
git checkout -b feature/ERP-123-order-import

# 3. 开发完成后，提交代码
git add .
git commit -m "feat(order): 添加订单批量导入功能"

# 4. 推送分支到远程
git push origin feature/ERP-123-order-import

# 5. 定期同步主分支更新
git fetch origin
git rebase origin/develop
```

### 7.4 MR规范

**MR标题格式：**
```
[类型] 简短描述 (#Issue编号)
# 示例
feat(order): 添加订单批量导入功能 (#ERP-123)
```

**MR描述检查清单：**
- [ ] 代码符合命名规范
- [ ] 已添加单元测试
- [ ] 已更新相关文档
- [ ] 测试环境验证通过

---

## 八、代码提交规范

### 8.1 提交格式

```
<type>(<scope>): <subject>

[optional body]

[optional footer]
```

### 8.2 提交类型

| 类型 | 说明 | 使用场景 |
|------|------|----------|
| feat | 新功能 | 添加新的业务功能 |
| fix | Bug修复 | 修复缺陷和问题 |
| docs | 文档更新 | 仅文档变更 |
| style | 代码格式 | 不影响代码逻辑的格式调整 |
| refactor | 重构 | 不修复问题也不添加功能的代码重构 |
| perf | 性能优化 | 提升性能的代码改进 |
| test | 测试相关 | 添加或修改测试代码 |
| chore | 构建/工具 | 构建过程或辅助工具的变更 |
| ci | CI配置 | CI配置文件和脚本变更 |
| revert | 回退 | 回退之前的提交 |

### 8.3 提交示例

**正确示例：**
```
# 基础格式
feat(order): 添加订单批量导入功能

# 详细说明
feat(order): 添加订单批量导入功能

支持CSV格式文件导入，包含数据校验和错误回显功能。
导入过程采用异步处理，支持进度查询。

Closes #ERP-123
```

**错误示例：**
```
❌ 缺少类型
add order import feature

❌ 缺少范围
feat: 添加订单导入功能

❌ 描述不明确
fix bug

❌ 使用中文描述
feat(order): 添加功能
```

---

## 九、Java代码命名规范

### 9.1 类命名

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| 实体类 | `{Entity}Entity` | `OrderEntity`, `ProductEntity` |
| DTO | `{Entity}DTO` | `OrderDTO`, `ProductDTO` |
| VO | `{Entity}VO` | `OrderVO`, `ProductVO` |
| 控制器 | `{Entity}Controller` | `OrderController` |
| 服务接口 | `I{Entity}Service` | `IOrderService` |
| 服务实现 | `{Entity}ServiceImpl` | `OrderServiceImpl` |
| Mapper | `{Entity}Mapper` | `OrderMapper` |
| 配置类 | `{Feature}Config` | `SecurityConfig` |
| 异常类 | `{Feature}Exception` | `OrderException` |
| 枚举类 | `{Feature}Enum` | `OrderStatusEnum` |

### 9.2 方法命名

| 操作 | 命名规则 | 示例 |
|------|----------|------|
| 新增/保存 | `save{Entity}` / `create{Entity}` | `saveOrder`, `createProduct` |
| 修改/更新 | `update{Entity}` | `updateOrder` |
| 删除 | `delete{Entity}` / `remove{Entity}` | `deleteOrder` |
| 查询单个 | `get{Entity}` / `find{Entity}` | `getOrder`, `findProduct` |
| 查询多个 | `list{Entity}s` | `listOrders` |
| 分页查询 | `page{Entity}` | `pageOrders` |
| 批量操作 | `batch{Operation}{Entity}` | `batchImportOrders` |
| 审核操作 | `approve{Entity}` / `reject{Entity}` | `approveOrder` |
| 统计查询 | `count{Entity}` | `countOrders` |
| 校验方法 | `validate{Entity}` | `validateOrder` |
| 转换方法 | `convertTo{Target}` | `convertToDTO` |
| 存在判断 | `exists{Entity}` | `existsOrder` |
| 布尔判断 | `is{Property}` / `has{Property}` | `isValid`, `hasPermission` |

### 9.3 变量命名

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| 普通变量 | camelCase | `orderId`, `productName` |
| 集合变量 | `{entity}List` / `{entity}Map` | `orderList`, `userMap` |
| 布尔变量 | `is/has/can` 前缀 | `isValid`, `hasError` |
| 常量 | UPPER_SNAKE_CASE | `ORDER_STATUS_PENDING` |

### 9.4 包命名

```
com.fmc.erp.{module}

# 示例
com.fmc.erp.order.controller
com.fmc.erp.order.service.impl
com.fmc.erp.order.mapper
com.fmc.erp.order.entity
com.fmc.erp.order.dto
```

---

## 十、TypeScript代码命名规范

### 10.1 组件命名

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| 页面组件 | PascalCase | `OrderList.tsx`, `ProductDetail.tsx` |
| 业务组件 | PascalCase | `OrderTable.tsx`, `ProductCard.tsx` |
| 基础组件 | PascalCase | `DataTable.tsx`, `SearchForm.tsx` |
| 布局组件 | `Layout.tsx` | `MainLayout.tsx` |

### 10.2 函数命名

| 场景 | 命名规则 | 示例 |
|------|----------|------|
| 事件处理 | `handle{Action}` | `handleSubmit`, `handleClick` |
| 异步请求 | `{operation}{Entity}` | `fetchOrders`, `createOrder` |
| 数据转换 | `transform{Data}` | `transformOrder` |
| 条件判断 | `is{Property}` / `has{Property}` | `isLoading`, `hasPermission` |
| 格式化 | `format{Data}` | `formatDate`, `formatCurrency` |

### 10.3 类型命名

```typescript
// 接口/类型命名
interface User {
  id: number;
  name: string;
}

// Props类型
interface OrderListProps {
  orderIds: number[];
  onRefresh: () => void;
  loading?: boolean;
}

// 枚举
enum OrderStatus {
  Pending = 'PENDING',
  Confirmed = 'CONFIRMED',
  Completed = 'COMPLETED',
}
```

### 10.4 命名对照表

| 场景 | Java规范 | TypeScript规范 |
|------|----------|----------------|
| 类/类型名 | `PascalCase` | `PascalCase` |
| 方法/函数 | `camelCase` | `camelCase` |
| 变量 | `camelCase` | `camelCase` |
| 常量 | `UPPER_SNAKE_CASE` | `UPPER_SNAKE_CASE` |
| 文件名 | `PascalCase.java` | `camelCase.ts` / `PascalCase.tsx` |

---

## 十一、AI辅助开发规范

### 11.1 AI开发指导原则

1. **明确上下文**：使用AI开发时，需向AI明确项目技术栈、代码规范、架构约束
2. **详细描述需求**：功能需求描述越详细，AI输出质量越高
3. **代码审查**：AI生成的代码必须经过人工或AI审查后方可提交
4. **保持一致性**：AI输出代码风格需符合本规范中的命名和结构要求

### 11.2 AI代码质量标准

**后端代码质量标准：**

| 指标 | 目标值 | 说明 |
|------|--------|------|
| 方法行数 | ≤50行 | 单个方法不超过50行 |
| 类行数 | ≤300行 | 单个类不超过300行 |
| 圈复杂度 | ≤10 | 避免过度嵌套 |
| 参数个数 | ≤3个 | 超过3个应使用DTO |

**前端代码质量标准：**

| 指标 | 目标值 | 说明 |
|------|--------|------|
| 组件行数 | ≤200行 | 单个组件不超过200行 |
| Props个数 | ≤5个 | 超过5个应使用配置对象 |
| 重渲染 | 最小化 | 使用useMemo/useCallback优化 |

### 11.3 AI代码审查要点

| 检查项 | 说明 |
|--------|------|
| 代码质量 | 可读性、可维护性、健壮性 |
| 命名规范 | 是否符合项目命名规范 |
| 性能影响 | 是否有性能问题 |
| 安全风险 | 是否有安全漏洞（SQL注入、XSS等） |
| 测试覆盖 | 是否有适当的测试 |

---

## 十二、测试规范

### 12.1 测试覆盖率要求

| 层级 | 覆盖率目标 | 说明 |
|------|------------|------|
| Service层 | ≥80% | 核心业务逻辑 |
| Controller层 | ≥70% | 主要接口 |
| 全项目 | ≥70% | 综合覆盖率 |

### 12.2 测试命名规范

**Java测试命名：**
```java
// 格式: should{ExpectedBehavior}When{Scenario}
void shouldReturnOrderWhenOrderExists()
void shouldThrowExceptionWhenOrderNotFound()
void shouldSaveOrderSuccessfullyWhenDataIsValid()
```

**TypeScript测试命名：**
```typescript
// 格式: should {expected behavior} when {scenario}
should return order when order exists
should throw error when order not found
should display loading indicator when loading
```

---

## 十三、部署架构

### 13.1 Docker Compose 部署方案

**单节点部署架构：**
```
┌─────────────────────────────────────────────────────────────┐
│                   Docker Network: erp-network                │
│                                                             │
│  Middleware Layer (基础设施，开发生产共用):                   │
│  ├── postgres :5432        (数据库)                          │
│  ├── redis :6379          (缓存)                           │
│  ├── nacos :8848          (注册/配置中心)                   │
│  ├── seata :8091          (分布式事务)                      │
│  └── rocketmq :9876/10911  (消息队列)                       │
│                                                             │
│  Service Layer (生产环境):                                  │
│  ├── gateway :8001                                          │
│  ├── basics :8010                                          │
│  ├── crm :8020                                             │
│  ├── order :8030                                           │
│  ├── wms :8040                                             │
│  ├── finance :8050                                         │
│  ├── marketing :8060                                        │
│  ├── report :8070                                           │
│  └── system :8080                                          │
│                                                             │
│  Service Layer (开发环境):                                  │
│  ├── gateway :9001                                          │
│  ├── basics :9010                                          │
│  ├── crm :9020                                             │
│  ├── order :9030                                           │
│  ├── wms :9040                                             │
│  ├── finance :9050                                         │
│  ├── marketing :9060                                        │
│  ├── report :9070                                           │
│  └── system :9080                                          │
│                                                             │
│  Frontend Layer:                                            │
│  └── nginx :80/443        (反向代理 + 静态资源)              │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 13.2 服务启动顺序

```
[1] 基础设施层（开发生产共用）
├── postgres         启动约 30s    端口: 5432
├── redis            启动约 10s    端口: 6379
├── nacos            启动约 20s    端口: 8848 (依赖 postgres)
├── seata            启动约 15s    端口: 8091 (依赖 postgres)
└── rocketmq         启动约 25s    端口: 9876/10911

[2] 微服务层（生产环境）
├── gateway          启动约 10s    端口: 8001
├── system           启动约 15s    端口: 8080 (基础权限服务)
├── basics           启动约 15s    端口: 8010
├── crm              启动约 15s    端口: 8020
├── order            启动约 15s    端口: 8030
├── wms              启动约 15s    端口: 8040
├── finance          启动约 15s    端口: 8050
├── marketing         启动约 15s    端口: 8060
└── report           启动约 15s    端口: 8070

[2] 微服务层（开发环境）
├── gateway          启动约 10s    端口: 9001
├── system           启动约 15s    端口: 9080 (基础权限服务)
├── basics           启动约 15s    端口: 9010
├── crm              启动约 15s    端口: 9020
├── order            启动约 15s    端口: 9030
├── wms              启动约 15s    端口: 9040
├── finance          启动约 15s    端口: 9050
├── marketing         启动约 15s    端口: 9060
└── report           启动约 15s    端口: 9070

[3] 前端层
└── nginx            启动约 5s     端口: 80/443

总启动时间: 约 3-5 分钟
```

---

## 十四、规范文档清单

| 文档名称 | 说明 | 优先级 |
|----------|------|--------|
| 架构设计文档 | 系统架构、微服务划分、部署方案 | P0 |
| 数据库设计规范 | 表设计、字段规范、索引设计 | P0 |
| API接口规范 | RESTful规范、响应格式、错误码 | P0 |
| 代码命名规范 | Java/TypeScript命名规范 | P0 |
| Git工作流规范 | 分支策略、提交规范、MR流程 | P1 |
| AI开发规范 | Prompt模板、审查规范 | P1 |
| 测试规范 | 单元测试、覆盖率要求 | P1 |
| 部署运维规范 | Docker部署、配置管理 | P2 |

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-29 | AI架构师 | 初始版本 |
| 1.0.1 | 2026-03-29 | Qoder | 更新项目约束：调整为单人使用 Qoder 开发模式 |
| 1.0.2 | 2026-03-29 | Qoder | 完善代码目录结构：增加开发/生产环境共存支持，新增配置文件管理规范（6.3）和环境操作指南（6.4） |
| 1.0.3 | 2026-03-29 | Qoder | 补充环境隔离规范：新增 Nginx 路由规则（6.5）、日志隔离规范（6.6）、Docker 资源限制（6.7）、数据库用户权限隔离（6.8）、消息队列 Topic 隔离（6.9） |
| 1.0.4 | 2026-03-30 | Qoder | 统一数据库命名：所有数据库名加 xly_erp_ 前缀，数据库用户名同步更新 |
