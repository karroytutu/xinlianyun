# 阶段三服务设计文档

> **文档版本**：V1.0
> **创建日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统业务模块开发

---

## 文档索引

### 总览文档

| 文档名称 | 说明 | 状态 |
|----------|------|------|
| [01-business-process-overview.md](./01-business-process-overview.md) | 业务流程总览 | ✅ 已完成 |

### 服务间接口契约

| 文档名称 | 说明 | 状态 |
|----------|------|------|
| [00-service-interface-contract.md](./00-service-interface-contract.md) | 服务间接口契约 | ✅ 已完成 |

### 服务设计文档

| 服务名称 | 文档目录 | 主要内容 | 状态 |
|----------|----------|----------|------|
| system-svc | [system-svc/](./system-svc/) | 用户、角色、权限、菜单 | ✅ 已完成 |
| basics-svc | [basics-svc/](./basics-svc/) | 组织、商品、SKU、供应商、仓库、车辆 | ✅ 已完成 |
| crm-svc | [crm-svc/](./crm-svc/) | 客户、联系人、拜访、投诉 | ✅ 已完成 |
| order-svc | [order-svc/](./order-svc/) | 销售订单、采购订单、退换货 | ✅ 已完成 |
| wms-svc | [wms-svc/](./wms-svc/) | 入库、出库、库存、配送 | ✅ 已完成 |
| finance-svc | [finance-svc/](./finance-svc/) | 应收、应付、凭证、成本 | ✅ 已完成 |
| marketing-svc | [marketing-svc/](./marketing-svc/) | 促销、优惠券、活动 | ✅ 已完成 |
| report-svc | [report-svc/](./report-svc/) | 销售报表、库存报表、财务报表 | ✅ 已完成 |

### SQL设计文档

| 文档名称 | 说明 | 状态 |
|----------|------|------|
| sql-design/table-summary.md | 全部表汇总 | 待编写 |
| sql-design/migration-plan.md | Flyway迁移计划 | 待编写 |

---

## 文档编写顺序

根据服务依赖关系，文档按以下顺序编写：

```
阶段0: 业务流程总览（先行）
└── 01-business-process-overview.md ✅
           ↓
阶段1: 服务契约先行定义
└── 00-service-interface-contract.md ✅
           ↓
阶段2: 无依赖服务文档
├── system-svc/ ✅
└── basics-svc/ ✅
           ↓
阶段3: 依赖服务文档
├── crm-svc/ ✅
├── order-svc/ ✅
└── wms-svc/ ✅
           ↓
阶段4: 后置服务文档
├── finance-svc/ ✅
└── marketing-svc/ ✅
           ↓
阶段5: 聚合服务文档
└── report-svc/ ✅
```

---

## 文档质量检查点

### 数据模型文档检查清单

- [ ] 表名符合命名规范（{模块前缀}_{业务实体}）
- [ ] 包含公共字段（id, created_at, created_by, updated_at, updated_by, is_deleted, version）
- [ ] 主键类型为BIGINT（Snowflake ID）
- [ ] 外键字段命名规范（{实体简称}_id）
- [ ] 索引设计合理
- [ ] 状态字段使用SMALLINT，枚举值明确
- [ ] 金额字段使用DECIMAL(18,4)
- [ ] 软删除字段is_deleted默认值为0

### API接口文档检查清单

- [ ] 接口路径符合RESTful规范
- [ ] 使用复数名词（/users, /products）
- [ ] HTTP方法使用正确（GET/POST/PUT/DELETE）
- [ ] 响应格式使用统一的Result<T>或PageResult<T>
- [ ] 错误码符合6位数字规范
- [ ] 分页参数统一
- [ ] 内部接口使用/internal前缀

### 业务逻辑文档检查清单

- [ ] 核心业务流程已定义（含流程图）
- [ ] 实体状态机已定义（含状态转换规则）
- [ ] 业务校验规则已明确
- [ ] 金额/数量计算公式已定义
- [ ] 跨服务调用场景已明确（同步/异步）
- [ ] 分布式事务场景已识别
- [ ] 消息队列Topic已规划
- [ ] 业务异常码已定义

---

## 参考文档

- [架构规范文档](../../.qoder/rules/erp-architecture-spec.md)
- [项目开发计划](../project-development-plan.md)
- [阶段三前置文档方案](../phase-three-business-service-implementation.md)
