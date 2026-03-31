# finance-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统财务服务

---

## 1. 业务概述

finance-svc 财务服务负责管理企业的应收账款、应付账款、收款付款和会计凭证等财务业务。作为ERP系统的财务核心，与订单、仓储、客户管理等服务紧密协作，实现业务与财务的一体化管理。

### 1.1 核心业务场景

| 业务场景 | 触发条件 | 主要操作 |
|----------|----------|----------|
| 销售应收生成 | 销售订单发货出库 | 创建应收账款、生成销售凭证 |
| 采购应付生成 | 采购订单入库 | 创建应付账款、更新成本、生成采购凭证 |
| 客户收款核销 | 客户付款 | 收款登记、核销应收、生成收款凭证 |
| 供应商付款核销 | 向供应商付款 | 付款申请、审批、核销应付、生成付款凭证 |
| 退货冲抵 | 客户退货入库 | 冲抵应收、生成冲抵凭证 |

---

## 2. 核心业务流程

### 2.1 应收账款生成流程（销售订单发货）

**触发时机**：销售订单发货出库完成

**流程图**：

```
┌─────────────────────────────────────────────────────────────────┐
│                  应收账款生成流程（销售发货触发）                    │
│                                                                 │
│  出库发货 ──▶ wms-svc ──▶ 发送发货消息                          │
│                                │                                │
│                                ▼                                │
│              finance-svc 消费 {env}_order_shipped               │
│                    │              │                             │
│                    │              ├── 1. 幂等检查               │
│                    │              ├── 2. 查询订单详情（order-svc）│
│                    │              ├── 3. 查询客户信息（crm-svc）  │
│                    │              ├── 4. 计算到期日              │
│                    │              ├── 5. 创建应收账款记录        │
│                    │              ├── 6. 生成销售出库凭证        │
│                    │              └── 7. 发送应收生成消息        │
└─────────────────────────────────────────────────────────────────┘
```

**详细步骤**：

1. **幂等检查**：根据订单ID查询是否已存在应收账款，已存在则跳过
2. **查询订单详情**：调用 `order-svc` 获取订单金额、商品明细
3. **查询客户信息**：调用 `crm-svc` 获取客户账期（用于计算到期日）
4. **计算到期日**：`到期日 = 开票日期 + 客户账期天数`
5. **创建应收账款**：
   - 生成应收编号（AR + 年月日 + 序号）
   - 写入应收账款表
6. **生成销售凭证**：自动生成销售出库会计凭证
7. **发送消息**：发送应收生成消息，通知其他服务

**到期日计算示例**：
```
开票日期：2026-03-30
客户账期：7天（从客户资料获取）
到期日：2026-04-06

计算公式：due_date = billing_date + payment_days
```

### 2.2 应付账款生成流程（采购入库）

**触发时机**：采购订单入库完成

**流程图**：

```
┌─────────────────────────────────────────────────────────────────┐
│                  应付账款生成流程（采购入库触发）                    │
│                                                                 │
│  入库完成 ──▶ wms-svc ──▶ 发送入库消息                          │
│                                │                                │
│                                ▼                                │
│              finance-svc 消费 {env}_inbound_completed           │
│                    │              │                             │
│                    │              ├── 1. 幂等检查               │
│                    │              ├── 2. 查询入库单详情          │
│                    │              ├── 3. 查询供应商信息          │
│                    │              ├── 4. 计算到期日              │
│                    │              ├── 5. 创建应付账款记录        │
│                    │              ├── 6. 更新移动加权平均成本    │
│                    │              ├── 7. 生成采购入库凭证        │
│                    │              └── 8. 发送应付生成消息        │
└─────────────────────────────────────────────────────────────────┘
```

### 2.3 收款核销流程

**流程图**：

```
┌─────────────────────────────────────────────────────────────────┐
│                        收款核销流程                              │
│                                                                 │
│  创建收款单 ──▶ 录入收款信息 ──▶ 提交审核                        │
│                                      │                          │
│                              ┌───────┴───────┐                  │
│                              │               │                  │
│                           审核通过        审核驳回               │
│                              │               │                  │
│                              ▼               ▼                  │
│                      选择待核销应收      修改后重新提交           │
│                              │                                  │
│                              ▼                                  │
│                      分配核销金额                                │
│                              │                                  │
│                      ┌───────┴───────┐                          │
│                      │               │                          │
│                   金额正常       金额超出                        │
│                      │               │                          │
│                      ▼               ▼                          │
│                  执行核销        提示错误                         │
│                      │                                          │
│                      ▼                                          │
│              更新应收账款状态                                    │
│                      │                                          │
│                      ▼                                          │
│              记录核销日志                                        │
│                      │                                          │
│                      ▼                                          │
│              生成收款凭证                                        │
│                      │                                          │
│                      ▼                                          │
│              发送收款完成消息                                    │
└─────────────────────────────────────────────────────────────────┘
```

**核销业务规则**：

| 规则名称 | 规则说明 |
|----------|----------|
| 金额限制 | 单笔核销金额不能超过应收账款的剩余金额 |
| 总额限制 | 核销总金额不能超过收款单的未核销金额 |
| 核销顺序 | 默认按到期日升序（先到期先核销），支持手动指定 |
| 部分核销 | 支持一笔应收分多次核销，核销后状态变为"部分收款" |
| 优惠处理 | 支持收款时录入优惠金额，优惠金额直接冲减不核销到具体应收 |

### 2.4 付款核销流程

**流程图**：

```
┌─────────────────────────────────────────────────────────────────┐
│                        付款核销流程                              │
│                                                                 │
│  创建付款单 ──▶ 录入付款信息 ──▶ 提交审批                        │
│                                      │                          │
│                              ┌───────┴───────┐                  │
│                              │               │                  │
│                           审批通过        审批驳回               │
│                              │               │                  │
│                              ▼               ▼                  │
│                      确认付款           修改后重新提交            │
│                              │                                  │
│                              ▼                                  │
│                      选择待核销应付                                │
│                              │                                  │
│                      分配核销金额                                │
│                              │                                  │
│                      ┌───────┴───────┐                          │
│                      │               │                          │
│                   金额正常       金额超出                        │
│                      │               │                          │
│                      ▼               ▼                          │
│                  执行核销        提示错误                         │
│                      │                                          │
│                      ▼                                          │
│              更新应付账款状态                                    │
│                      │                                          │
│                      ▼                                          │
│              记录核销日志                                        │
│                      │                                          │
│                      ▼                                          │
│              生成付款凭证                                        │
└─────────────────────────────────────────────────────────────────┘
```

### 2.5 退货冲抵流程

**触发时机**：客户退货入库完成

**流程图**：

```
┌─────────────────────────────────────────────────────────────────┐
│                        退货冲抵流程                              │
│                                                                 │
│  退货入库 ──▶ order-svc ──▶ 发送退货完成消息                     │
│                                │                                │
│                                ▼                                │
│              finance-svc 消费退货消息                            │
│                    │              │                             │
│                    │              ├── 1. 查询原订单应收账款      │
│                    │              ├── 2. 校验冲抵金额            │
│                    │              ├── 3. 执行冲抵操作            │
│                    │              ├── 4. 更新应收状态            │
│                    │              ├── 5. 记录核销日志            │
│                    │              └── 6. 生成冲抵凭证            │
└─────────────────────────────────────────────────────────────────┘
```

---

## 3. 状态机设计

### 3.1 应收账款状态机

**状态定义**：

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 待收款 | PENDING | 应收已生成，等待收款 |
| 2 | 部分收款 | PARTIAL_RECEIVED | 已部分收款 |
| 3 | 已完成 | COMPLETED | 已全部收款 |
| 4 | 已逾期 | OVERDUE | 超过到期日未收款 |
| 5 | 已核销 | WRITTEN_OFF | 已核销（退货/冲抵） |

**状态转换规则**：

| 当前状态 | 允许转换的状态 | 触发动作 | 前置条件 |
|----------|----------------|----------|----------|
| PENDING | PARTIAL_RECEIVED | 收款（部分） | 收款金额 < 剩余金额 |
| PENDING | COMPLETED | 收款（全额） | 收款金额 = 剩余金额 |
| PENDING | OVERDUE | 过期检查 | 当前日期 > 到期日期 |
| PENDING | WRITTEN_OFF | 冲抵 | 冲抵金额 = 剩余金额 |
| PARTIAL_RECEIVED | COMPLETED | 收款（补足） | 收款金额 = 剩余金额 |
| PARTIAL_RECEIVED | OVERDUE | 过期检查 | 当前日期 > 到期日期 |
| PARTIAL_RECEIVED | WRITTEN_OFF | 冲抵 | 冲抵金额 = 剩余金额 |
| OVERDUE | PARTIAL_RECEIVED | 收款（部分） | 收款金额 < 剩余金额 |
| OVERDUE | COMPLETED | 收款（全额） | 收款金额 = 剩余金额 |
| OVERDUE | WRITTEN_OFF | 冲抵 | 冲抵金额 = 剩余金额 |

**状态转换图**：

```
                    收款（部分）
           ┌──────────────────────┐
           │                      │
           ▼                      │
       PENDING ──收款（全额）──▶ COMPLETED
           │                      ▲
           │ 过期                 │
           ▼                      │
       OVERDUE ──收款──────────────┘
           │
           │ 冲抵
           ▼
       WRITTEN_OFF ◀── PENDING/PARTIAL_RECEIVED ──冲抵──
```

### 3.2 收款单状态机

**状态定义**：

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 待审核 | PENDING_APPROVAL | 收款单待审核 |
| 2 | 已审核 | APPROVED | 审核通过，待核销 |
| 3 | 已核销 | SETTLED | 已核销完成 |
| 4 | 已取消 | CANCELLED | 收款单已取消 |

**状态转换规则**：

| 当前状态 | 允许转换的状态 | 触发动作 |
|----------|----------------|----------|
| PENDING_APPROVAL | APPROVED | 审核通过 |
| PENDING_APPROVAL | CANCELLED | 取消 |
| APPROVED | SETTLED | 核销完成 |
| APPROVED | CANCELLED | 取消（需退款） |

**状态转换图**：

```
PENDING_APPROVAL ──审核通过──▶ APPROVED ──核销──▶ SETTLED
        │                          │
        │ 取消                     │ 取消
        ▼                          ▼
    CANCELLED ◀────────────────────┘
```

### 3.3 付款单状态机

**状态定义**：

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 草稿 | DRAFT | 付款单创建中 |
| 2 | 待审批 | PENDING_APPROVAL | 已提交待审批 |
| 3 | 已审批 | APPROVED | 审批通过，待付款 |
| 4 | 已付款 | PAID | 已完成付款 |
| 5 | 已核销 | SETTLED | 已核销完成 |
| 6 | 已取消 | CANCELLED | 付款单已取消 |

**状态转换规则**：

| 当前状态 | 允许转换的状态 | 触发动作 |
|----------|----------------|----------|
| DRAFT | PENDING_APPROVAL | 提交审批 |
| DRAFT | CANCELLED | 删除 |
| PENDING_APPROVAL | APPROVED | 审批通过 |
| PENDING_APPROVAL | DRAFT | 审批驳回 |
| APPROVED | PAID | 确认付款 |
| APPROVED | CANCELLED | 取消 |
| PAID | SETTLED | 核销完成 |

**状态转换图**：

```
DRAFT ──提交──▶ PENDING_APPROVAL ──审批通过──▶ APPROVED ──付款──▶ PAID ──核销──▶ SETTLED
  │                   │ 驳回                      │
  │ 删除              ▼                           │ 取消
  │               DRAFT                           ▼
  │                                          CANCELLED
  └─────────────────────────────────────────────────┘
```

---

## 4. 业务规则

### 4.1 应收账款生成规则

| 规则名称 | 规则说明 |
|----------|----------|
| 幂等性 | 同一订单只能生成一笔应收账款 |
| 金额来源 | 应收金额 = 订单实际金额（actual_amount） |
| 到期日计算 | 到期日 = 开票日期 + 客户账期天数 |
| 冗余字段 | 客户名称、订单编号等信息冗余存储，减少跨服务查询 |
| 状态初始值 | 新建应收账款状态为"待收款"(PENDING) |

### 4.2 应付账款生成规则

| 规则名称 | 规则说明 |
|----------|----------|
| 幂等性 | 同一入库单只能生成一笔应付账款 |
| 金额来源 | 应付金额 = 入库单金额（含税） |
| 到期日计算 | 到期日 = 入账日期 + 供应商账期天数 |
| 冗余字段 | 供应商名称、订单编号等信息冗余存储 |
| 状态初始值 | 新建应付账款状态为"待付款"(PENDING) |

### 4.3 到期日计算规则

**客户账期获取**：
```
1. 从 crm-svc 获取客户信息
2. 读取 payment_days（账期天数）字段
3. 若客户无账期，使用系统默认账期（如7天）
```

**供应商账期获取**：
```
1. 从 basics-svc 获取供应商信息
2. 读取 payment_days（账期天数）字段
3. 若供应商无账期，使用系统默认账期（如30天）
```

### 4.4 核销规则

| 规则名称 | 规则说明 |
|----------|----------|
| 金额校验 | 核销金额 ≤ 应收/应付账款剩余金额 |
| 部分核销 | 支持一笔账款分多次核销 |
| 自动状态 | 核销后自动更新账款状态 |
| 日志记录 | 每次核销记录核销日志 |
| 凭证生成 | 核销完成自动生成凭证 |

### 4.5 冲抵规则

| 规则名称 | 规则说明 |
|----------|----------|
| 冲抵金额 | 冲抵金额 = 退货金额 |
| 状态更新 | 冲抵后更新账款状态 |
| 原单据关联 | 冲抵记录关联原订单和退货单 |
| 凭证生成 | 冲抵自动生成红字凭证 |

---

## 5. 计算公式

### 5.1 移动加权平均成本计算

**公式**：
```
移动加权平均单价 = (本次入库前结存金额 + 本次入库金额) / (本次入库前结存数量 + 本次入库数量)

其中：
- 本次入库前结存金额 = 上次加权平均单价 × 上次结存数量
- 本次入库金额 = 本次入库单价 × 本次入库数量
```

**计算示例**：
```
期初库存：
  数量：100件
  单价：10元/件
  金额：1000元

本次入库：
  数量：50件
  单价：12元/件
  金额：600元

移动加权平均成本：
  新单价 = (1000 + 600) / (100 + 50) = 1600 / 150 = 10.67元/件

出库成本计算：
  出库30件的成本 = 30 × 10.67 = 320元
```

**应用场景**：
- 采购入库时更新成本
- 销售出库时使用成本计算毛利
- 成本调整单调整成本

### 5.2 销售毛利计算

**公式**：
```
销售毛利 = 销售收入 - 销售成本
毛利率 = 销售毛利 / 销售收入 × 100%

其中：
- 销售收入 = 销售数量 × 销售单价（扣除优惠后）
- 销售成本 = 销售数量 × 移动加权平均成本
```

**计算示例**：
```
销售信息：
  数量：100件
  销售单价：15元/件
  优惠金额：100元
  成本单价：10.67元/件

销售收入 = 100 × 15 - 100 = 1400元
销售成本 = 100 × 10.67 = 1067元
销售毛利 = 1400 - 1067 = 333元
毛利率 = 333 / 1400 × 100% = 23.79%
```

### 5.3 逾期天数计算

**公式**：
```
逾期天数 = MAX(0, 当前日期 - 到期日期)
```

**更新规则**：
- 定时任务每日检查所有未结清的应收/应付账款
- 更新逾期天数和状态

---

## 6. 凭证自动生成规则

### 6.1 销售出库凭证

**业务场景**：销售订单发货出库

**凭证类型**：转账凭证（voucher_type=3）或销售凭证（voucher_type=4）

**分录模板**：

| 分录序号 | 科目编码 | 科目名称 | 借方金额 | 贷方金额 | 辅助核算 |
|----------|----------|----------|----------|----------|----------|
| 1 | 1122 | 应收账款 | 销售金额 | 0 | 客户 |
| 2 | 6001 | 主营业务收入 | 0 | 销售金额 | - |
| 3 | 6401 | 主营业务成本 | 成本金额 | 0 | - |
| 4 | 1405 | 库存商品 | 0 | 成本金额 | - |

**金额计算**：
```
销售金额 = 出库数量 × 销售单价
成本金额 = 出库数量 × 移动加权平均成本
```

### 6.2 采购入库凭证

**业务场景**：采购订单入库

**凭证类型**：采购凭证（voucher_type=5）

**分录模板**：

| 分录序号 | 科目编码 | 科目名称 | 借方金额 | 贷方金额 | 辅助核算 |
|----------|----------|----------|----------|----------|----------|
| 1 | 1405 | 库存商品 | 采购金额 | 0 | - |
| 2 | 2221.01 | 应交税费-应交增值税-进项税额 | 税额 | 0 | - |
| 3 | 2202 | 应付账款 | 0 | 价税合计 | 供应商 |

**金额计算**：
```
采购金额 = 入库数量 × 采购单价（不含税）
税额 = 采购金额 × 税率
价税合计 = 采购金额 + 税额
```

### 6.3 收款凭证

**业务场景**：客户收款核销

**凭证类型**：收款凭证（voucher_type=1）

**分录模板**：

| 分录序号 | 科目编码 | 科目名称 | 借方金额 | 贷方金额 | 辅助核算 |
|----------|----------|----------|----------|----------|----------|
| 1 | 1002 | 银行存款 | 收款金额 | 0 | 账户 |
| 2 | 1122 | 应收账款 | 0 | 核销金额 | 客户 |
| 3 | 6603 | 财务费用-现金折扣 | 优惠金额 | 0 | - |

**金额计算**：
```
收款金额 = 核销金额 + 优惠金额
```

### 6.4 付款凭证

**业务场景**：供应商付款核销

**凭证类型**：付款凭证（voucher_type=2）

**分录模板**：

| 分录序号 | 科目编码 | 科目名称 | 借方金额 | 贷方金额 | 辅助核算 |
|----------|----------|----------|----------|----------|----------|
| 1 | 2202 | 应付账款 | 核销金额 | 0 | 供应商 |
| 2 | 6603 | 财务费用-现金折扣 | 优惠金额 | 0 | - |
| 3 | 1002 | 银行存款 | 0 | 付款金额 | 账户 |

**金额计算**：
```
付款金额 = 核销金额 - 优惠金额
```

### 6.5 冲抵凭证

**业务场景**：退货冲抵应收

**凭证类型**：转账凭证（voucher_type=3）

**分录模板**（红字凭证）：

| 分录序号 | 科目编码 | 科目名称 | 借方金额 | 贷方金额 | 辅助核算 |
|----------|----------|----------|----------|----------|----------|
| 1 | 1122 | 应收账款 | 0 | 冲抵金额 | 客户 |
| 2 | 6001 | 主营业务收入 | 冲抵金额 | 0 | - |

---

## 7. 跨服务编排

### 7.1 分布式事务场景

#### 7.1.1 订单发货 + 创建应收（Seata AT模式）

**参与服务**：wms-svc（发起方）, order-svc, finance-svc

**事务流程**：
```java
@GlobalTransactional(name = "outbound-create-receivable", rollbackFor = Exception.class)
public void confirmOutboundAndCreateReceivable(Long outboundId) {
    // 1. wms-svc 发货出库
    OutboundEntity outbound = outboundMapper.selectById(outboundId);
    outbound.setStatus(OutboundStatus.SHIPPED.getCode());
    outboundMapper.updateById(outbound);
    
    // 2. 调用 order-svc 更新订单状态
    orderClient.updateOrderStatus(outbound.getOrderId(), "SHIPPED");
    
    // 3. 调用 finance-svc 创建应收账款
    ReceivableCreateRequestDTO request = buildReceivableRequest(outbound);
    financeClient.createReceivable(request);
}
```

**回滚场景**：
- wms-svc 出库失败 → 整体回滚
- order-svc 更新失败 → 整体回滚
- finance-svc 创建应收失败 → 整体回滚

#### 7.1.2 退货入库 + 冲抵应收（Seata AT模式）

**参与服务**：order-svc（发起方）, wms-svc, finance-svc

**事务流程**：
```java
@GlobalTransactional(name = "return-inbound-offset-receivable", rollbackFor = Exception.class)
public void processReturnInbound(Long returnId, Long inboundId) {
    // 1. 获取退货单信息
    ReturnOrderEntity returnOrder = returnOrderMapper.selectById(returnId);
    
    // 2. wms-svc 完成入库
    wmsClient.confirmInbound(inboundId);
    
    // 3. finance-svc 冲抵应收账款
    ReceivableOffsetDTO offsetDTO = new ReceivableOffsetDTO();
    offsetDTO.setOffsetAmount(returnOrder.getReturnAmount());
    offsetDTO.setReturnOrderId(returnId);
    financeClient.offsetReceivable(receivableId, offsetDTO);
    
    // 4. 更新退货单状态
    returnOrder.setStatus(ReturnStatus.COMPLETED.getCode());
    returnOrderMapper.updateById(returnOrder);
}
```

### 7.2 消息通知场景

#### 7.2.1 消费消息

| Topic | 生产者 | 处理逻辑 | 消费者组 |
|-------|--------|----------|----------|
| `{env}_order_shipped` | wms-svc | 创建应收账款 | `{env}_finance_receivable_consumer` |
| `{env}_inbound_completed` | wms-svc | 创建应付账款、更新成本 | `{env}_finance_payable_consumer` |
| `{env}_order_cancelled` | order-svc | 冲抵应收账款（如已发货） | `{env}_finance_cancel_consumer` |
| `{env}_order_delivered` | wms-svc | 确认签收 | `{env}_finance_deliver_consumer` |

**消费者示例**：

```java
@Component
@RocketMQMessageListener(
    topic = "${erp.rocketmq.topics.order-shipped}",
    consumerGroup = "${rocketmq.consumer.group-prefix}finance-receivable-consumer"
)
public class OrderShippedConsumer implements RocketMQListener<OrderShippedEvent> {
    
    @Autowired
    private ReceivableService receivableService;
    
    @Override
    public void onMessage(OrderShippedEvent event) {
        // 幂等检查
        if (receivableService.existsByOrderId(event.getOrderId())) {
            log.info("订单已创建应收账款，跳过: {}", event.getOrderId());
            return;
        }
        
        // 创建应收账款
        receivableService.createReceivableFromOrder(event);
    }
}
```

#### 7.2.2 生产消息

| Topic | 消费者 | 触发时机 | 消息内容 |
|-------|--------|----------|----------|
| `{env}_receivable_created` | crm-svc, report-svc | 应收账款创建 | 应收ID、客户ID、金额 |
| `{env}_payable_created` | report-svc | 应付账款创建 | 应付ID、供应商ID、金额 |
| `{env}_payment_completed` | order-svc, crm-svc | 收款核销完成 | 收款单ID、客户ID、金额 |

**消息体示例**：

```java
@Data
public class ReceivableCreatedEvent {
    /** 应收账款ID */
    private Long receivableId;
    /** 应收编号 */
    private String receivableNo;
    /** 客户ID */
    private Long customerId;
    /** 订单ID */
    private Long orderId;
    /** 原始金额 */
    private BigDecimal originalAmount;
    /** 到期日期 */
    private String dueDate;
}
```

---

## 8. 异常处理

### 8.1 业务异常定义

| 错误码 | 异常类 | 说明 |
|--------|--------|------|
| 500101 | ReceivableNotFoundException | 应收账款不存在 |
| 500102 | ReceivableStatusException | 应收账款状态不允许操作 |
| 500104 | SettlementAmountExceedException | 核销金额超出剩余金额 |
| 500105 | InsufficientCreditException | 客户信用额度不足 |
| 500201 | PayableNotFoundException | 应付账款不存在 |
| 500202 | PayableStatusException | 应付账款状态不允许操作 |
| 500301 | ReceiptNotFoundException | 收款单不存在 |
| 500302 | ReceiptStatusException | 收款单状态不允许操作 |
| 500503 | VoucherBalanceException | 凭证借贷不平 |

### 8.2 异常处理示例

```java
@RestControllerAdvice
public class FinanceExceptionHandler {
    
    @ExceptionHandler(ReceivableNotFoundException.class)
    public Result<Void> handleReceivableNotFound(ReceivableNotFoundException e) {
        log.warn("应收账款不存在: receivableId={}", e.getReceivableId());
        return Result.fail(500101, "应收账款不存在");
    }
    
    @ExceptionHandler(SettlementAmountExceedException.class)
    public Result<Void> handleSettlementExceed(SettlementAmountExceedException e) {
        log.warn("核销金额超出: receivableId={}, remaining={}, requested={}", 
            e.getReceivableId(), e.getRemainingAmount(), e.getRequestedAmount());
        return Result.fail(500104, 
            String.format("核销金额超出剩余金额，剩余: %.2f", e.getRemainingAmount()));
    }
    
    @ExceptionHandler(InsufficientCreditException.class)
    public Result<Void> handleInsufficientCredit(InsufficientCreditException e) {
        log.warn("信用额度不足: customerId={}, required={}, available={}", 
            e.getCustomerId(), e.getRequiredAmount(), e.getAvailableCredit());
        return Result.fail(500105, 
            String.format("客户信用额度不足，可用额度: %.2f", e.getAvailableCredit()));
    }
}
```

---

## 9. 并发控制

### 9.1 核销操作并发控制

使用分布式锁 + 乐观锁双重保障：

```java
@Service
public class ReceivableSettleServiceImpl {
    
    @Autowired
    private ReceivableMapper receivableMapper;
    
    @Autowired
    private RedissonClient redissonClient;
    
    /**
     * 核销应收账款（并发安全）
     */
    public void settleReceivable(Long receivableId, BigDecimal amount) {
        // 分布式锁
        String lockKey = String.format("finance:receivable:settle:%d", receivableId);
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            lock.lock(10, TimeUnit.SECONDS);
            
            // 查询当前状态
            ReceivableEntity receivable = receivableMapper.selectById(receivableId);
            
            // 业务校验
            if (receivable.getRemainingAmount().compareTo(amount) < 0) {
                throw new SettlementAmountExceedException(receivableId, 
                    receivable.getRemainingAmount(), amount);
            }
            
            // 更新金额
            receivable.setReceivedAmount(receivable.getReceivedAmount().add(amount));
            receivable.setRemainingAmount(receivable.getRemainingAmount().subtract(amount));
            
            // 更新状态（乐观锁）
            if (receivable.getRemainingAmount().compareTo(BigDecimal.ZERO) == 0) {
                receivable.setStatus(ReceivableStatus.COMPLETED.getCode());
                receivable.setSettledAt(LocalDateTime.now());
            } else {
                receivable.setStatus(ReceivableStatus.PARTIAL_RECEIVED.getCode());
            }
            
            // 乐观锁更新
            int rows = receivableMapper.updateById(receivable);
            if (rows == 0) {
                throw new OptimisticLockException("应收账款已被修改，请刷新后重试");
            }
            
        } finally {
            lock.unlock();
        }
    }
}
```

### 9.2 编号生成并发控制

使用 Redis 原子递增：

```java
@Service
public class FinanceNoGenerator {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 生成应收编号
     * 格式：AR + 年月日 + 4位序号
     */
    public String generateReceivableNo() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String key = String.format("finance:seq:AR:%s", dateStr);
        
        Long seq = redisTemplate.opsForValue().increment(key);
        if (seq == 1) {
            // 设置过期时间为2天
            redisTemplate.expire(key, 2, TimeUnit.DAYS);
        }
        
        return String.format("AR%s%04d", dateStr, seq);
    }
}
```

---

## 10. 定时任务

### 10.1 逾期检查任务

**执行频率**：每日凌晨1点

**任务逻辑**：
```java
@Scheduled(cron = "0 0 1 * * ?")
public void checkOverdueReceivables() {
    // 查询所有未结清的应收账款
    List<ReceivableEntity> receivables = receivableMapper.selectList(
        new LambdaQueryWrapper<ReceivableEntity>()
            .in(ReceivableEntity::getStatus, 
                Arrays.asList(PENDING.getCode(), PARTIAL_RECEIVED.getCode()))
    );
    
    LocalDate today = LocalDate.now();
    
    for (ReceivableEntity receivable : receivables) {
        // 计算逾期天数
        int overdueDays = (int) ChronoUnit.DAYS.between(receivable.getDueDate(), today);
        
        if (overdueDays > 0) {
            receivable.setOverdueDays(overdueDays);
            receivable.setStatus(ReceivableStatus.OVERDUE.getCode());
            receivableMapper.updateById(receivable);
        }
    }
}
```

### 10.2 成本更新任务

**执行频率**：入库时实时触发

---

## 11. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [业务流程总览](../01-business-process-overview.md)
- [数据模型设计](./data-model.md)
- [API接口规范](./api-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
