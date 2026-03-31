# 阶段三业务模块开发前置文档实施方案

## 一、背景说明

### 1.1 项目当前状态

**阶段一（基础设施搭建）完成情况：**
- ✅ 7个业务数据库已创建（xly_erp_system_db等）
- ✅ Nacos/Seata/RocketMQ中间件已部署运行
- ✅ Flyway框架配置完成
- ✅ Redis命名空间规划完成

**阶段二（核心框架搭建）完成情况：**
- ✅ Maven父工程完整（11个模块）
- ✅ erp-common公共模块完整（20个Java文件）
- ✅ erp-gateway网关服务完整
- ✅ 各业务服务脚手架已创建
- ✅ erp-web前端骨架完成

**关键缺失内容：**
- ❌ 31张业务表结构未定义
- ❌ 所有业务代码为空（Entity/Service/Controller）
- ❌ 服务间接口未定义

### 1.2 用户确认的方案

| 决策项 | 选择 |
|--------|------|
| 文档方案 | 方案A：完整设计文档 |
| 服务优先级 | system-svc 先行 |
| 服务间接口 | 先行定义所有接口 |

---

## 二、前置文档目录结构

```
docs/
├── phase3-service-design/                    # 阶段三服务设计文档目录
│   ├── README.md                             # 文档索引和说明
│   │
│   ├── 00-service-interface-contract.md      # 服务间接口契约（先行定义）
│   │
│   ├── 01-business-process-overview.md       # 【新增】业务流程总览
│   │
│   ├── system-svc/                           # 系统管理服务设计文档
│   │   ├── README.md                         # 服务概述
│   │   ├── data-model.md                     # 数据模型设计
│   │   ├── api-spec.md                       # API接口规范
│   │   ├── service-interface.md              # 服务间调用接口
│   │   └── business-logic.md                 # 【新增】业务逻辑设计
│   │
│   ├── basics-svc/                           # 基础资料服务设计文档
│   │   ├── README.md
│   │   ├── data-model.md
│   │   ├── api-spec.md
│   │   ├── service-interface.md
│   │   └── business-logic.md                 # 【新增】业务逻辑设计
│   │
│   ├── crm-svc/                              # 客户关系服务
│   │   ├── ...
│   │   └── business-logic.md                 # 【新增】业务逻辑设计
│   │
│   ├── order-svc/                            # 订单服务
│   │   ├── ...
│   │   └── business-logic.md                 # 【新增】业务逻辑设计（核心）
│   │
│   ├── wms-svc/                              # 仓储物流服务
│   │   ├── ...
│   │   └── business-logic.md                 # 【新增】业务逻辑设计（核心）
│   │
│   ├── finance-svc/                          # 财务服务
│   │   ├── ...
│   │   └── business-logic.md                 # 【新增】业务逻辑设计
│   │
│   ├── marketing-svc/                        # 营销服务
│   │   ├── ...
│   │   └── business-logic.md                 # 【新增】业务逻辑设计
│   │
│   └── report-svc/                           # 报表服务
│       ├── ...
│       └── business-logic.md                 # 【新增】业务逻辑设计
│
└── sql-design/                               # SQL设计文档
    ├── README.md
    ├── table-summary.md                      # 全部表汇总
    └── migration-plan.md                     # Flyway迁移计划
```

---

## 三、文档编写计划

### 3.1 文档清单（共30份）

| 序号 | 文档名称 | 优先级 | 依赖 | 编写顺序 |
|------|----------|--------|------|----------|
| **业务流程总览** |
| 1 | 01-business-process-overview.md | P0 | 无 | 1 |
| **服务接口契约** |
| 2 | 00-service-interface-contract.md | P0 | 文档1 | 2 |
| **system-svc（5份）** |
| 3 | system-svc/data-model.md | P0 | 文档2 | 3 |
| 4 | system-svc/api-spec.md | P0 | 文档3 | 4 |
| 5 | system-svc/business-logic.md | P0 | 文档3,4 | 5 |
| 6 | system-svc/service-interface.md | P0 | 文档3,4,5 | 6 |
| **basics-svc（5份）** |
| 7 | basics-svc/data-model.md | P0 | 文档2 | 7 |
| 8 | basics-svc/api-spec.md | P0 | 文档7 | 8 |
| 9 | basics-svc/business-logic.md | P0 | 文档7,8 | 9 |
| 10 | basics-svc/service-interface.md | P0 | 文档7,8,9 | 10 |
| **crm-svc（4份）** |
| 11 | crm-svc/data-model.md | P1 | 文档7 | 11 |
| 12 | crm-svc/api-spec.md | P1 | 文档11 | 12 |
| 13 | crm-svc/business-logic.md | P1 | 文档11,12 | 13 |
| **order-svc（4份）** |
| 14 | order-svc/data-model.md | P1 | 文档7,11 | 14 |
| 15 | order-svc/api-spec.md | P1 | 文档14 | 15 |
| 16 | order-svc/business-logic.md | P1 | 文档14,15 | 16 |
| 17 | order-svc/service-interface.md | P1 | 文档14,15,16 | 17 |
| **wms-svc（4份）** |
| 18 | wms-svc/data-model.md | P1 | 文档7,14 | 18 |
| 19 | wms-svc/api-spec.md | P1 | 文档18 | 19 |
| 20 | wms-svc/business-logic.md | P1 | 文档18,19 | 20 |
| 21 | wms-svc/service-interface.md | P1 | 文档18,19,20 | 21 |
| **finance-svc（4份）** |
| 22 | finance-svc/data-model.md | P2 | 文档7,14,18 | 22 |
| 23 | finance-svc/api-spec.md | P2 | 文档22 | 23 |
| 24 | finance-svc/business-logic.md | P2 | 文档22,23 | 24 |
| **marketing-svc（4份）** |
| 25 | marketing-svc/data-model.md | P2 | 文档7,14 | 25 |
| 26 | marketing-svc/api-spec.md | P2 | 文档25 | 26 |
| 27 | marketing-svc/business-logic.md | P2 | 文档25,26 | 27 |
| **report-svc（3份）** |
| 28 | report-svc/data-model.md | P3 | 所有服务 | 28 |
| 29 | report-svc/api-spec.md | P3 | 文档28 | 29 |
| 30 | report-svc/business-logic.md | P3 | 文档28,29 | 30 |

### 3.2 文档编写顺序图

```
阶段0: 业务流程总览（先行）
└── 01-business-process-overview.md
           ↓
阶段1: 服务契约先行定义
└── 00-service-interface-contract.md
           ↓
阶段2: 无依赖服务文档
├── system-svc/
│   ├── data-model.md
│   ├── api-spec.md
│   ├── business-logic.md    【新增】
│   └── service-interface.md
└── basics-svc/
    ├── data-model.md
    ├── api-spec.md
    ├── business-logic.md    【新增】
    └── service-interface.md
           ↓
阶段3: 依赖服务文档
├── crm-svc/
│   ├── data-model.md
│   ├── api-spec.md
│   └── business-logic.md    【新增】
├── order-svc/
│   ├── data-model.md
│   ├── api-spec.md
│   ├── business-logic.md    【新增】核心
│   └── service-interface.md
└── wms-svc/
    ├── data-model.md
    ├── api-spec.md
    ├── business-logic.md    【新增】核心
    └── service-interface.md
           ↓
阶段4: 后置服务文档
├── finance-svc/
│   ├── data-model.md
│   ├── api-spec.md
│   └── business-logic.md    【新增】
└── marketing-svc/
    ├── data-model.md
    ├── api-spec.md
    └── business-logic.md    【新增】
           ↓
阶段5: 聚合服务文档
└── report-svc/
    ├── data-model.md
    ├── api-spec.md
    └── business-logic.md    【新增】
```

---

## 四、业务逻辑文档内容模板

### 4.1 business-logic.md 文档结构

每份业务逻辑文档应包含以下章节：

```markdown
# {服务名称} 业务逻辑设计

## 1. 业务流程定义
### 1.1 核心业务流程
- 流程名称、触发条件、参与者、步骤说明
- 流程图（Mermaid格式）

## 2. 状态机设计
### 2.1 实体状态定义
- 状态枚举值、状态说明
### 2.2 状态流转规则
- 允许的状态转换、触发条件、转换动作
- 状态机图（Mermaid格式）

## 3. 业务规则
### 3.1 校验规则
- 字段级校验、业务级校验、跨实体校验
### 3.2 业务约束
- 唯一性约束、引用完整性约束、业务逻辑约束

## 4. 计算公式
### 4.1 金额计算
- 公式定义、计算示例
### 4.2 数量计算
- 公式定义、计算示例

## 5. 跨服务编排
### 5.1 分布式事务场景
- Seata AT模式使用场景
### 5.2 消息通知场景
- RocketMQ Topic定义、消息格式、消费逻辑

## 6. 异常处理
### 6.1 业务异常定义
- 错误码、错误信息、处理建议
```

### 4.2 业务流程总览文档内容

**01-business-process-overview.md** 应涵盖：

| 流程名称 | 涉及服务 | 说明 |
|----------|----------|------|
| 销售订单完整流程 | order→wms→finance | 从下单到收款的完整链路 |
| 采购订单完整流程 | order→basics→wms→finance | 从采购到付款的完整链路 |
| 库存管理流程 | wms | 入库、出库、盘点流程 |
| 客户信用管控流程 | crm→order→finance | 信用额度申请、审批、监控 |
| 促销活动执行流程 | marketing→order→crm | 促销规则应用、优惠券核销 |
| 退换货处理流程 | order→wms→finance | 退货申请、审核、退款 |

---

## 五、核心业务逻辑要点

### 5.1 order-svc 业务逻辑（核心）

**销售订单状态机：**
```
DRAFT(草稿) → SUBMITTED(已提交) → CONFIRMED(已确认) → IN_WAREHOUSE(仓库处理中)
    ↓              ↓                    ↓                   ↓
CANCELLED    CANCELLED           CANCELLED           SHIPPED(已发货)
                                                          ↓
                                                    DELIVERED(已送达)
                                                          ↓
                                                    COMPLETED(已完成)
```

**关键业务规则：**
- 订单创建时校验客户信用额度
- 订单确认时预留库存
- 订单取消时释放库存预留
- 退货时生成应收冲抵

### 5.2 wms-svc 业务逻辑（核心）

**库存操作规则：**
- 入库：采购入库、退货入库、调拨入库
- 出库：销售出库、调拨出库、报损出库
- 库存预留：订单确认时预留，发货时扣减
- 库存预警：低于安全库存触发预警

**库存计算公式：**
```
可用库存 = 实际库存 - 预留库存 - 冻结库存
可售数量 = 可用库存 - 在途订单数量
```

### 5.3 finance-svc 业务逻辑

**应收应付计算：**
```
应收账款 = 销售订单金额 - 已收款金额 - 优惠抵扣
应付账款 = 采购订单金额 - 已付款金额
```

**收款核销规则：**
- 支持部分收款、预收款核销
- 支持多订单合并收款
- 核销顺序：按订单日期先进先出

### 5.4 marketing-svc 业务逻辑

**促销规则优先级：**
1. 限时特价（最高优先级）
2. 满减活动
3. 优惠券抵扣
4. 会员折扣

**价格计算公式：**
```
最终价格 = min(商品原价, 限时特价) × 会员折扣 - 满减金额 - 优惠券金额
```

---

## 六、服务间接口先行定义

### 4.1 服务间调用关系

| 服务 | 提供接口 | 消费接口 |
|------|----------|----------|
| system-svc | 用户信息、权限校验、组织信息 | 无 |
| basics-svc | 商品信息、供应商信息、仓库信息、车辆信息 | 组织信息←system |
| crm-svc | 客户信息、信用额度 | 组织信息←basics |
| order-svc | 订单信息、订单状态通知 | 商品←basics, 客户←crm, 库存预留←wms |
| wms-svc | 库存查询、库存预留/释放、出入库记录 | 商品←basics, 仓库←basics, 订单←order |
| finance-svc | 应收应付查询 | 客户←crm, 供应商←basics, 订单←order, 出入库←wms |
| marketing-svc | 促销规则查询 | 商品←basics, 客户←crm |
| report-svc | 无（聚合查询） | 所有服务 |

### 4.2 核心Feign Client接口清单

**system-svc提供：**
- `GET /system/internal/users/{id}` - 根据ID查询用户
- `GET /system/internal/organizations/{id}` - 查询组织信息
- `POST /system/internal/permissions/check` - 权限校验

**basics-svc提供：**
- `GET /basics/internal/products/{id}` - 查询商品信息
- `POST /basics/internal/products/batch` - 批量查询商品
- `GET /basics/internal/suppliers/{id}` - 查询供应商
- `GET /basics/internal/warehouses/{id}` - 查询仓库

**crm-svc提供：**
- `GET /crm/internal/customers/{id}` - 查询客户信息
- `GET /crm/internal/customers/{id}/credit` - 查询信用额度

**order-svc提供：**
- `GET /order/internal/orders/{id}` - 查询订单详情
- `POST /order/internal/orders/batch` - 批量查询订单

**wms-svc提供：**
- `GET /wms/internal/inventory` - 查询库存
- `POST /wms/internal/inventory/reserve` - 预留库存
- `DELETE /wms/internal/inventory/reserve/{id}` - 释放库存预留

---

## 五、各服务表清单

### 5.1 system-svc（6张表）

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| sys_user | 用户表 | 系统用户信息 |
| sys_role | 角色表 | 角色定义 |
| sys_permission | 权限表 | 权限资源定义 |
| sys_user_role | 用户角色关联表 | 用户-角色多对多 |
| sys_role_permission | 角色权限关联表 | 角色-权限多对多 |
| sys_operation_log | 操作日志表 | 操作审计日志 |

### 5.2 basics-svc（7张表）

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| mst_organization | 组织架构表 | 公司、部门、岗位 |
| mst_product_category | 商品分类表 | 分类树形结构 |
| mst_product | 商品主表 | 商品基本信息 |
| mst_product_sku | 商品SKU表 | SKU规格、条码、价格 |
| mst_supplier | 供应商表 | 供应商档案 |
| mst_warehouse | 仓库表 | 仓库信息 |
| mst_vehicle | 车辆表 | 配送车辆信息 |

### 5.3 crm-svc（4张表）

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| crm_customer | 客户档案表 | 客户基本信息、信用额度 |
| crm_contact | 联系人表 | 客户联系人 |
| crm_visit | 拜访记录表 | 销售拜访记录 |
| crm_complaint | 投诉建议表 | 客户投诉、建议 |

### 5.4 order-svc（5张表）✅

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| ord_sales_order | 销售订单表 | 销售订单主表 |
| ord_sales_order_item | 销售订单明细表 | 订单商品明细 |
| ord_purchase_order | 采购订单表 | 采购订单主表 |
| ord_purchase_order_item | 采购订单明细表 | 采购商品明细 |
| ord_return_order | 退换货表 | 退换货申请 |

**已完成文档：**
- ✅ order-svc/README.md - 服务概述
- ✅ order-svc/data-model.md - 数据模型设计
- ✅ order-svc/api-spec.md - API接口规范
- ✅ order-svc/business-logic.md - 业务逻辑设计
- ✅ order-svc/service-interface.md - 服务间调用接口

### 5.5 wms-svc（6张表）

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| wms_inbound | 入库单表 | 入库单主表 |
| wms_inbound_item | 入库单明细表 | 入库商品明细 |
| wms_outbound | 出库单表 | 出库单主表 |
| wms_outbound_item | 出库单明细表 | 出库商品明细 |
| wms_inventory | 库存表 | 实时库存 |
| wms_delivery | 配送单表 | 配送计划 |

### 5.6 finance-svc（8张表）✅

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| fin_receivable | 应收账款表 | 销售应收 |
| fin_payable | 应付账款表 | 采购应付 |
| fin_receipt | 收款单表 | 收款登记 |
| fin_payment | 付款单表 | 付款登记 |
| fin_voucher | 会计凭证表 | 凭证记录 |
| fin_voucher_entry | 凭证分录表 | 凭证明细 |
| fin_account | 财务账户表 | 银行/现金账户 |
| fin_settlement_log | 核销日志表 | 核销流水记录 |

**已完成文档：**
- ✅ finance-svc/README.md - 服务概述
- ✅ finance-svc/data-model.md - 数据模型设计
- ✅ finance-svc/api-spec.md - API接口规范
- ✅ finance-svc/business-logic.md - 业务逻辑设计

### 5.7 marketing-svc（4张表）

| 表名 | 中文名称 | 说明 |
|------|----------|------|
| mkt_promotion | 促销方案表 | 促销规则配置 |
| mkt_coupon | 优惠券表 | 优惠券模板 |
| mkt_coupon_record | 优惠券记录表 | 优惠券发放核销 |
| mkt_activity | 活动表 | 营销活动配置 |

**总计：约36张业务表**

---

## 七、文档质量检查点

### 7.1 数据模型文档检查清单

- [ ] 表名符合命名规范（{模块前缀}_{业务实体}）
- [ ] 包含公共字段（id, created_at, created_by, updated_at, updated_by, is_deleted, version）
- [ ] 主键类型为BIGINT（Snowflake ID）
- [ ] 外键字段命名规范（{实体简称}_id）
- [ ] 索引设计合理
- [ ] 状态字段使用SMALLINT，枚举值明确
- [ ] 金额字段使用DECIMAL(18,4)
- [ ] 软删除字段is_deleted默认值为0

### 7.2 API接口文档检查清单

- [ ] 接口路径符合RESTful规范
- [ ] 使用复数名词（/users, /products）
- [ ] HTTP方法使用正确（GET/POST/PUT/DELETE）
- [ ] 响应格式使用统一的Result<T>或PageResult<T>
- [ ] 错误码符合6位数字规范
- [ ] 分页参数统一
- [ ] 内部接口使用/internal前缀

### 7.3 业务逻辑文档检查清单【新增】

- [ ] 核心业务流程已定义（含流程图）
- [ ] 实体状态机已定义（含状态转换规则）
- [ ] 业务校验规则已明确
- [ ] 金额/数量计算公式已定义
- [ ] 跨服务调用场景已明确（同步/异步）
- [ ] 分布式事务场景已识别
- [ ] 消息队列Topic已规划
- [ ] 业务异常码已定义

---

## 八、实施步骤

### 步骤1：创建文档目录结构
- 创建 `docs/phase3-service-design/` 目录
- 创建各服务的子目录

### 步骤2：编写业务流程总览文档【新增】
- 编写 `01-business-process-overview.md`
- 定义销售订单完整流程
- 定义采购订单完整流程
- 定义库存管理流程
- 定义跨服务业务编排流程

### 步骤3：编写服务接口契约文档
- 编写 `00-service-interface-contract.md`
- 定义所有服务间调用关系
- 定义核心DTO传输对象
- 定义Feign Client接口规范

### 步骤4：编写system-svc设计文档（含业务逻辑）
- 编写数据模型文档
- 编写API接口规范
- 编写业务逻辑文档（用户认证流程、权限校验规则、RBAC模型）
- 编写服务间接口文档

### 步骤5：编写basics-svc设计文档（含业务逻辑）
- 编写数据模型文档
- 编写API接口规范
- 编写业务逻辑文档（商品SKU生成规则、供应商分级管理、仓库库位管理）
- 编写服务间接口文档

### 步骤6：按顺序编写其他服务文档
- crm-svc（含客户信用管控流程、拜访计划逻辑）
- order-svc（含订单状态机、价格计算、库存预留逻辑）
- wms-svc（含入库出库流程、库存预警规则、配送调度逻辑）
- finance-svc（含应收应付计算、核销规则、成本核算）
- marketing-svc（含促销优先级规则、优惠券核销逻辑）
- report-svc（含报表聚合逻辑、数据缓存策略）

### 步骤7：用户确认
- 提交文档供用户审阅
- 根据反馈修改文档
- 确认后进入开发阶段

---

## 九、关键文件路径

| 文件 | 用途 |
|------|------|
| `/www2/DevHub/xinlianyun/.qoder/rules/erp-architecture-spec.md` | 架构规范文档 |
| `/www2/DevHub/xinlianyun/erp-system/erp-parent/erp-common/src/main/java/com/fmc/erp/common/domain/BaseEntity.java` | 基础实体类 |
| `/www2/DevHub/xinlianyun/erp-system/erp-parent/erp-common/src/main/java/com/fmc/erp/common/enums/ResultCodeEnum.java` | 错误码定义 |
| `/www2/DevHub/xinlianyun/erp-system/erp-parent/erp-gateway/src/main/resources/application.yml` | 网关路由配置 |
| `/www2/DevHub/xinlianyun/docs/project-development-plan.md` | 开发计划文档 |

---

## 十、验证方式

文档编写完成后，通过以下方式验证：
1. 检查所有文档是否符合检查清单
2. 确认服务间接口定义一致性（调用方和被调用方匹配）
3. 确认表结构设计符合架构规范
4. 确认API接口设计符合RESTful规范
5. 确认业务流程覆盖所有核心场景
6. 确认状态机定义完整无死锁
7. 确认计算公式经过用例验证

---

**文档版本：** V1.1
**创建日期：** 2026-03-30
**预计文档数量：** 30份（新增9份业务逻辑文档）
**预计业务表数量：** 36张
