# order-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统订单管理模块

---

## 1. 业务概述

order-svc 作为ERP系统的核心服务之一，承担以下职责：

- **销售订单管理**：订单创建、修改、提交、确认、取消等全生命周期管理
- **采购订单管理**：采购申请、审批、入库跟踪
- **退换货处理**：退货申请、审核、入库、退款
- **订单跟踪**：订单状态流转、配送跟踪
- **价格管理**：价格审批、折扣控制
- **信用额度管理**：与CRM服务协作，控制客户信用额度

---

## 2. 核心业务流程

### 2.1 销售订单创建流程

```mermaid
flowchart TD
    A[用户提交订单创建] --> B{校验客户状态}
    B -->|客户不存在| C[返回错误: 客户不存在]
    B -->|客户非正式客户| D[返回错误: 客户状态不允许下单]
    B -->|校验通过| E{校验订单明细}
    E -->|明细为空| F[返回错误: 订单明细为空]
    E -->|校验通过| G[查询商品信息]
    G --> H{校验商品状态}
    H -->|商品已下架| I[返回错误: 商品已下架]
    H -->|校验通过| J[计算订单金额]
    J --> K{校验信用额度}
    K -->|额度不足| L[返回错误: 信用额度不足]
    K -->|校验通过| M{校验价格审批}
    M -->|无需审批| N[生成订单号]
    M -->|需要审批| O[设置审批状态为待审批]
    O --> N
    N --> P[创建订单主表]
    P --> Q[创建订单明细]
    Q --> R[扣减信用额度]
    R --> S[发送订单创建消息]
    S --> T[返回订单ID]
```

**业务规则**：

1. **客户校验**：
   - 客户必须存在且状态为"正式客户"
   - 黑名单客户禁止下单

2. **商品校验**：
   - 商品必须存在且状态为"上架"
   - SKU必须有效

3. **价格审批规则**：

| 价格条件 | 审批状态 | 说明 |
|----------|----------|------|
| 售价 ≥ 最低价 | 无需审批 | 正常价格 |
| 最低价 > 售价 > 成本价 | 待审批 | 需销售主管审批 |
| 售价 ≤ 成本价 | 待审批 | 需销售主管+财务审批 |

4. **信用额度校验**：
   - 可用额度 = 信用额度 - 已用额度
   - 可用额度 ≥ 订单金额 才允许下单

**代码示例**：

```java
@Service
public class SalesOrderServiceImpl implements ISalesOrderService {

    @Autowired
    private CrmInternalClient crmClient;
    
    @Autowired
    private BasicsInternalClient basicsClient;
    
    @Autowired
    private WmsInternalClient wmsClient;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createOrder(SalesOrderCreateDTO dto) {
        // 1. 校验客户
        CustomerDTO customer = crmClient.getCustomerById(dto.getCustomerId()).getData();
        if (customer == null) {
            throw new BusinessException(250102, "客户不存在");
        }
        if (customer.getStatus() != CustomerStatus.FORMAL.getCode()) {
            throw new BusinessException(250103, "客户状态不允许下单");
        }

        // 2. 校验订单明细
        if (CollUtil.isEmpty(dto.getItems())) {
            throw new BusinessException(300103, "订单明细不能为空");
        }

        // 3. 查询商品信息并校验
        List<Long> skuIds = dto.getItems().stream()
            .map(SalesOrderItemCreateDTO::getSkuId)
            .collect(Collectors.toList());
        List<ProductSkuDTO> skuList = basicsClient.batchGetSkus(skuIds).getData();
        Map<Long, ProductSkuDTO> skuMap = skuList.stream()
            .collect(Collectors.toMap(ProductSkuDTO::getId, Function.identity()));

        // 4. 计算订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        boolean needApproval = false;
        
        for (SalesOrderItemCreateDTO item : dto.getItems()) {
            ProductSkuDTO sku = skuMap.get(item.getSkuId());
            if (sku == null) {
                throw new BusinessException(200102, "SKU不存在: " + item.getSkuId());
            }
            
            // 计算金额
            BigDecimal amount = item.getUnitPrice()
                .multiply(item.getQuantity())
                .multiply(BigDecimal.ONE.subtract(
                    item.getDiscountRate().divide(new BigDecimal("100"))
                ));
            totalAmount = totalAmount.add(amount);

            // 检查价格审批
            if (item.getUnitPrice().compareTo(sku.getMinPrice()) < 0) {
                needApproval = true;
            }
        }

        // 5. 校验信用额度
        CustomerCreditDTO credit = crmClient.getCustomerCredit(dto.getCustomerId()).getData();
        if (credit.getAvailableCredit().compareTo(totalAmount) < 0) {
            throw new BusinessException(300105, 
                String.format("信用额度不足，可用: %s，需要: %s",
                    credit.getAvailableCredit(), totalAmount));
        }

        // 6. 生成订单号
        String orderNo = generateOrderNo();

        // 7. 创建订单主表
        SalesOrderEntity order = new SalesOrderEntity();
        order.setOrderNo(orderNo);
        order.setCustomerId(dto.getCustomerId());
        order.setCustomerName(customer.getCustomerName());
        order.setWarehouseId(dto.getWarehouseId());
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus(OrderStatus.DRAFT.getCode());
        order.setPaymentStatus(PaymentStatus.UNPAID.getCode());
        order.setDeliveryStatus(DeliveryStatus.PENDING.getCode());
        order.setActualAmount(totalAmount);
        order.setApprovalStatus(needApproval ? 
            ApprovalStatus.PENDING.getCode() : ApprovalStatus.NOT_REQUIRED.getCode());
        
        orderMapper.insert(order);

        // 8. 创建订单明细
        int itemNo = 1;
        for (SalesOrderItemCreateDTO item : dto.getItems()) {
            ProductSkuDTO sku = skuMap.get(item.getSkuId());
            
            SalesOrderItemEntity orderItem = new SalesOrderItemEntity();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItem.setItemNo(itemNo++);
            orderItem.setSkuId(item.getSkuId());
            orderItem.setSkuCode(sku.getSkuCode());
            orderItem.setSkuName(sku.getSkuName());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setUnitPrice(item.getUnitPrice());
            orderItem.setAmount(item.getUnitPrice().multiply(item.getQuantity()));
            
            orderItemMapper.insert(orderItem);
        }

        // 9. 扣减信用额度
        crmClient.deductCredit(dto.getCustomerId(), new CreditDeductDTO(
            totalAmount, order.getId(), orderNo, "订单创建占用"
        ));

        // 10. 发送订单创建消息
        sendOrderCreatedMessage(order);

        return order.getId();
    }
}
```

---

### 2.2 订单确认流程

```mermaid
flowchart TD
    A[用户请求确认订单] --> B{校验订单状态}
    B -->|非已提交状态| C[返回错误: 订单状态不允许操作]
    B -->|已提交状态| D{校验审批状态}
    D -->|待审批| E[返回错误: 订单待审批]
    D -->|无需审批或已通过| F[预留库存]
    F --> G{库存预留结果}
    G -->|库存不足| H[返回错误: 库存不足]
    G -->|预留成功| I[更新订单状态为已确认]
    I --> J[发送订单确认消息]
    J --> K[返回成功]
```

**业务规则**：

1. **状态校验**：订单状态必须为"已提交"
2. **审批校验**：若审批状态为"待审批"，需先审批通过
3. **库存预留**：调用 wms-svc 预留库存
4. **消息通知**：发送订单确认消息，通知仓储服务准备出库

**代码示例**：

```java
@Transactional(rollbackFor = Exception.class)
@Override
public void confirmOrder(Long orderId) {
    // 1. 查询订单
    SalesOrderEntity order = orderMapper.selectById(orderId);
    if (order == null) {
        throw new BusinessException(300101, "订单不存在");
    }

    // 2. 校验订单状态
    if (order.getOrderStatus() != OrderStatus.SUBMITTED.getCode()) {
        throw new BusinessException(300102, "订单状态不允许确认");
    }

    // 3. 校验审批状态
    if (order.getApprovalStatus() == ApprovalStatus.PENDING.getCode()) {
        throw new BusinessException(300102, "订单待审批，请先完成审批");
    }

    // 4. 预留库存
    List<SalesOrderItemEntity> items = orderItemMapper.selectByOrderId(orderId);
    for (SalesOrderItemEntity item : items) {
        InventoryReserveDTO reserveDTO = new InventoryReserveDTO();
        reserveDTO.setSkuId(item.getSkuId());
        reserveDTO.setWarehouseId(order.getWarehouseId());
        reserveDTO.setQuantity(item.getQuantity());
        reserveDTO.setOrderId(orderId);
        reserveDTO.setOrderNo(order.getOrderNo());

        Result<Void> result = wmsClient.reserveInventory(reserveDTO);
        if (!result.isSuccess()) {
            throw new BusinessException(300106, "库存不足: " + item.getSkuName());
        }
    }

    // 5. 更新订单状态
    order.setOrderStatus(OrderStatus.CONFIRMED.getCode());
    orderMapper.updateById(order);

    // 6. 发送订单确认消息
    sendOrderConfirmedMessage(order);
}
```

---

### 2.3 订单取消流程

```mermaid
flowchart TD
    A[用户请求取消订单] --> B{校验订单状态}
    B -->|已发货或之后| C[返回错误: 订单已发货，无法取消]
    B -->|草稿/已提交/已确认| D{是否已确认}
    D -->|否| E[直接取消]
    D -->|是| F[释放库存预留]
    F --> G[释放信用额度]
    G --> E
    E --> H[更新订单状态为已取消]
    H --> I[发送订单取消消息]
    I --> J[返回成功]
```

**业务规则**：

1. **状态限制**：
   - 草稿、已提交、已确认、仓库处理中状态可取消
   - 已发货及之后状态不允许取消

2. **资源释放**：
   - 已确认订单需释放库存预留
   - 已确认订单需释放信用额度

3. **消息通知**：发送订单取消消息，通知相关服务

**代码示例**：

```java
@Transactional(rollbackFor = Exception.class)
@Override
public void cancelOrder(Long orderId, String cancelReason) {
    // 1. 查询订单
    SalesOrderEntity order = orderMapper.selectById(orderId);
    if (order == null) {
        throw new BusinessException(300101, "订单不存在");
    }

    // 2. 校验订单状态
    if (order.getOrderStatus() >= OrderStatus.SHIPPED.getCode()) {
        throw new BusinessException(300102, "订单已发货，无法取消");
    }

    // 3. 释放资源（已确认及之后状态）
    if (order.getOrderStatus() >= OrderStatus.CONFIRMED.getCode()) {
        // 释放库存预留
        wmsClient.releaseInventoryByOrder(orderId);
        
        // 释放信用额度
        crmClient.releaseCredit(order.getCustomerId(), new CreditReleaseDTO(
            order.getActualAmount(), orderId, order.getOrderNo(), "订单取消释放"
        ));
    }

    // 4. 更新订单状态
    order.setOrderStatus(OrderStatus.CANCELLED.getCode());
    order.setRemark(cancelReason);
    orderMapper.updateById(order);

    // 5. 发送订单取消消息
    sendOrderCancelledMessage(order);
}
```

---

### 2.4 订单发货流程

```mermaid
flowchart TD
    A[WMS通知订单发货] --> B{校验订单状态}
    B -->|非仓库处理中| C[返回错误: 订单状态不正确]
    B -->|仓库处理中| D[更新订单状态为已发货]
    D --> E[更新配送状态为配送中]
    E --> F[发送订单发货消息]
    F --> G[通知客户]
    G --> H[返回成功]
```

**业务规则**：
- 订单状态必须为"仓库处理中"
- 更新订单状态为"已发货"
- 更新配送状态为"配送中"
- 发送发货通知消息

---

### 2.5 订单签收流程

```mermaid
flowchart TD
    A[WMS通知订单签收] --> B{校验订单状态}
    B -->|非已发货状态| C[返回错误: 订单状态不正确]
    B -->|已发货| D[更新订单状态为已送达]
    D --> E[更新配送状态为已送达]
    E --> F[记录实际送达时间]
    F --> G[发送订单签收消息]
    G --> H[通知财务生成应收]
    H --> I[返回成功]
```

---

## 3. 状态机设计

### 3.1 销售订单状态机

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              销售订单状态机                                       │
│                                                                                 │
│   ┌─────────┐                                                                  │
│   │  草稿   │ ──────── 提交 ────────▶  ┌─────────┐                            │
│   │ DRAFT   │                          │ 已提交  │                            │
│   │ status=1│                          │SUBMITTED│                            │
│   └────┬────┘                          │ status=2│                            │
│        │                               └────┬────┘                            │
│        │ 删除                                │                                 │
│        ▼                                     │                                 │
│   ┌─────────┐                               │                                 │
│   │ 已取消  │ ◀─────────────────────────────┤ 取消                            │
│   │CANCELLED│                               │                                 │
│   │ status=8│                               ▼                                 │
│   └─────────┘                        ┌─────────────┐                          │
│                                      │   已确认    │                          │
│                                      │  CONFIRMED  │                          │
│                                      │  status=3   │                          │
│                                      └──────┬──────┘                          │
│                                             │                                 │
│                                             │ 通知仓库                        │
│                                             ▼                                 │
│                                      ┌─────────────┐                          │
│                                      │仓库处理中   │                          │
│                                      │IN_WAREHOUSE │                          │
│                                      │  status=4   │                          │
│                                      └──────┬──────┘                          │
│                                             │                                 │
│                                             │ 发货                            │
│                                             ▼                                 │
│                                      ┌─────────────┐                          │
│                                      │   已发货    │                          │
│                                      │  SHIPPED    │                          │
│                                      │  status=5   │                          │
│                                      └──────┬──────┘                          │
│                                             │                                 │
│                                             │ 签收                            │
│                                             ▼                                 │
│                                      ┌─────────────┐                          │
│                                      │   已送达    │                          │
│                                      │  DELIVERED  │                          │
│                                      │  status=6   │                          │
│                                      └──────┬──────┘                          │
│                                             │                                 │
│                                             │ 完成                            │
│                                             ▼                                 │
│                                      ┌─────────────┐                          │
│                                      │   已完成    │                          │
│                                      │  COMPLETED  │                          │
│                                      │  status=7   │                          │
│                                      └─────────────┘                          │
└─────────────────────────────────────────────────────────────────────────────────┘
```

**状态转换规则**：

| 当前状态 | 可执行操作 | 目标状态 | 触发条件 |
|----------|------------|----------|----------|
| DRAFT | 提交 | SUBMITTED | 用户提交订单 |
| DRAFT | 删除 | CANCELLED | 用户删除草稿 |
| SUBMITTED | 确认 | CONFIRMED | 用户确认订单 |
| SUBMITTED | 取消 | CANCELLED | 用户取消订单 |
| CONFIRMED | 通知仓库 | IN_WAREHOUSE | 系统自动或手工 |
| CONFIRMED | 取消 | CANCELLED | 用户取消（需审批） |
| IN_WAREHOUSE | 发货 | SHIPPED | WMS通知 |
| IN_WAREHOUSE | 取消 | CANCELLED | 用户取消（需审批） |
| SHIPPED | 签收 | DELIVERED | WMS/配送员通知 |
| DELIVERED | 完成 | COMPLETED | 系统自动或手工 |

**状态限制**：

| 状态 | 可编辑 | 可取消 | 可删除 | 可发货 | 可签收 |
|------|--------|--------|--------|--------|--------|
| DRAFT | 是 | 是 | 是 | 否 | 否 |
| SUBMITTED | 否 | 是 | 否 | 否 | 否 |
| CONFIRMED | 否 | 需审批 | 否 | 否 | 否 |
| IN_WAREHOUSE | 否 | 需审批 | 否 | 是 | 否 |
| SHIPPED | 否 | 否 | 否 | 否 | 是 |
| DELIVERED | 否 | 否 | 否 | 否 | 否 |
| COMPLETED | 否 | 否 | 否 | 否 | 否 |
| CANCELLED | 否 | 否 | 否 | 否 | 否 |

---

### 3.2 采购订单状态机

```
┌─────────┐                    ┌─────────┐
│  草稿   │ ──── 提交 ────────▶ │ 已提交  │
│ DRAFT   │                    │SUBMITTED│
└────┬────┘                    └────┬────┘
     │                              │
     │ 删除                     确认│  取消
     ▼                              ▼
┌─────────┐                    ┌─────────┐
│ 已取消  │                    │ 已确认  │
│CANCELLED│                    │CONFIRMED│
└─────────┘                    └────┬────┘
                                    │
                               部分入库│  全部入库
                                    ▼
                              ┌─────────┐
                              │部分入库  │
                              │PARTIAL  │
                              └────┬────┘
                                   │
                              完成入库│
                                   ▼
                              ┌─────────┐
                              │ 已完成  │
                              │COMPLETED│
                              └─────────┘
```

---

### 3.3 退货订单状态机

```
┌─────────┐                    ┌─────────────┐
│ 待审核  │ ──── 审核通过 ────▶ │  审核通过   │
│ PENDING │                    │  APPROVED   │
└────┬────┘                    └──────┬──────┘
     │                                │
     │ 审核拒绝                   收货│
     ▼                                ▼
┌─────────────┐               ┌─────────────┐
│  审核拒绝   │               │   待收货    │
│  REJECTED   │               │  RECEIVING  │
└─────────────┘               └──────┬──────┘
                                     │
                                确认入库│
                                     ▼
                              ┌─────────────┐
                              │   已入库    │
                              │  RECEIVED   │
                              └──────┬──────┘
                                     │
                                   完成│
                                     ▼
                              ┌─────────────┐
                              │   已完成    │
                              │  COMPLETED  │
                              └─────────────┘
```

---

## 4. 业务规则

### 4.1 订单号生成规则

| 订单类型 | 前缀 | 格式 | 示例 |
|----------|------|------|------|
| 销售订单 | SO | SO + 年月日 + 4位序号 | SO202603300001 |
| 采购订单 | PO | PO + 年月日 + 4位序号 | PO202603300001 |
| 退货单 | RT | RT + 年月日 + 4位序号 | RT202603300001 |

**生成逻辑**：
1. 使用 Redis 原子递增生成序号
2. Key格式：`erp:order:seq:{prefix}:{date}`
3. 每日重置序号

```java
public String generateOrderNo(String prefix) {
    String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
    String key = "erp:order:seq:" + prefix + ":" + date;
    Long seq = redisTemplate.opsForValue().increment(key);
    if (seq == 1) {
        redisTemplate.expire(key, 1, TimeUnit.DAYS);
    }
    return prefix + date + String.format("%04d", seq);
}
```

### 4.2 价格审批规则

| 价格区间 | 审批级别 | 审批人 | 说明 |
|----------|----------|--------|------|
| 售价 ≥ 最低价 | 无需审批 | - | 正常价格销售 |
| 最低价 > 售价 > 成本价 | 单级审批 | 销售主管 | 低价销售，需主管确认 |
| 售价 ≤ 成本价 | 多级审批 | 销售主管 + 财务 | 亏本销售，需更高级别审批 |

**审批流程**：

```mermaid
flowchart TD
    A[订单包含低价商品] --> B{价格区间判断}
    B -->|售价 ≥ 最低价| C[无需审批]
    B -->|最低价 > 售价 > 成本价| D[设置待审批]
    D --> E[销售主管审批]
    E -->|通过| F[审批通过]
    E -->|拒绝| G[审批拒绝]
    B -->|售价 ≤ 成本价| H[设置待审批]
    H --> I[销售主管审批]
    I -->|通过| J[财务审批]
    J -->|通过| F
    J -->|拒绝| G
    I -->|拒绝| G
```

### 4.3 数量精度规则

| 业务场景 | 精度 | 说明 |
|----------|------|------|
| 订单数量 | 4位小数 | 支持拆零销售 |
| 库存数量 | 4位小数 | 与订单保持一致 |
| 金额 | 4位小数 | 精确到厘 |

### 4.4 删除规则

| 实体 | 删除条件 | 关联检查 |
|------|----------|----------|
| 销售订单 | 草稿状态可删除 | 无关联出库单 |
| 采购订单 | 草稿状态可删除 | 无关联入库单 |
| 退货单 | 待审核状态可删除 | 无关联入库单 |

---

## 5. 计算公式

### 5.1 订单金额计算

```
明细金额 = 单价 × 数量 × (1 - 折扣率/100)
折扣金额 = 单价 × 数量 × 折扣率/100
订单金额 = Σ 明细金额
优惠后金额 = 订单金额 - 促销优惠 - 优惠券抵扣
实际金额 = 优惠后金额 + 运费
应收金额 = 实际金额 - 已付金额 - 预收款抵扣
```

**计算示例**：

| 商品 | 单价 | 数量 | 折扣率 | 明细金额 |
|------|------|------|--------|----------|
| 可口可乐500ml | 50.00 | 10 | 0% | 500.00 |
| 百事可乐500ml | 50.00 | 10 | 5% | 475.00 |
| 赠品饮料 | 0 | 2 | 100% | 0.00 |

**订单金额**：500.00 + 475.00 + 0.00 = 975.00

### 5.2 退货金额计算

```
退货金额 = Σ (退货明细.单价 × 退货明细.数量)
退款金额 = 退货金额 × (订单已付金额 / 订单实际金额)
```

---

## 6. 缓存策略

### 6.1 缓存设计

| Key格式 | 数据类型 | 过期时间 | 说明 |
|---------|----------|----------|------|
| `erp:order:sales-order:{id}` | String(JSON) | 30分钟 | 订单详情缓存 |
| `erp:order:sales-order:no:{orderNo}` | String | 30分钟 | 订单号→ID映射 |
| `erp:order:seq:{prefix}:{date}` | String | 1天 | 订单序号生成器 |
| `erp:order:customer:orders:{customerId}` | String(JSON) | 10分钟 | 客户最近订单列表 |

### 6.2 缓存更新策略

**Cache-Aside Pattern**：

1. **读操作**：
   - 先查缓存
   - 缓存命中则直接返回
   - 缓存未命中则查数据库，然后写入缓存

2. **写操作**：
   - 先更新数据库
   - 然后删除缓存

**订单详情缓存示例**：

```java
public SalesOrderDTO getOrderById(Long id) {
    String key = "erp:order:sales-order:" + id;
    
    // 1. 先查缓存
    String cached = redisTemplate.opsForValue().get(key);
    if (StrUtil.isNotBlank(cached)) {
        return JSON.parseObject(cached, SalesOrderDTO.class);
    }
    
    // 2. 查数据库
    SalesOrderDTO order = buildOrderDTO(id);
    if (order == null) {
        return null;
    }
    
    // 3. 写入缓存
    redisTemplate.opsForValue().set(key, JSON.toJSONString(order), 
        30, TimeUnit.MINUTES);
    
    return order;
}

public void updateOrder(SalesOrderEntity order) {
    // 1. 更新数据库
    orderMapper.updateById(order);
    
    // 2. 删除缓存
    String key = "erp:order:sales-order:" + order.getId();
    redisTemplate.delete(key);
}
```

---

## 7. 消息队列规划

### 7.1 Topic定义

| Topic名称 | 生产者 | 消费者 | 说明 |
|-----------|--------|--------|------|
| `{env}_order_created` | order-svc | wms-svc, finance-svc, crm-svc | 订单创建通知 |
| `{env}_order_confirmed` | order-svc | wms-svc | 订单确认，触发库存预留 |
| `{env}_order_cancelled` | order-svc | wms-svc, finance-svc, crm-svc | 订单取消，释放资源 |
| `{env}_order_shipped` | wms-svc | order-svc, crm-svc | 订单发货通知 |
| `{env}_order_delivered` | wms-svc | order-svc, finance-svc | 订单签收通知 |
| `{env}_purchase_created` | order-svc | wms-svc, finance-svc | 采购订单创建 |
| `{env}_return_created` | order-svc | wms-svc, finance-svc | 退货申请创建 |

### 7.2 消息格式

**订单创建消息**：

```json
{
  "orderId": 1234567890123456789,
  "orderNo": "SO202603300001",
  "customerId": 1111111111111111111,
  "customerName": "幸福超市",
  "warehouseId": 3333333333333333333,
  "orderAmount": 4800.00,
  "items": [
    {
      "skuId": 6666666666666666666,
      "quantity": 50,
      "unitPrice": 50.00
    }
  ],
  "createdAt": "2026-03-30T09:00:00Z"
}
```

**订单确认消息**：

```json
{
  "orderId": 1234567890123456789,
  "orderNo": "SO202603300001",
  "warehouseId": 3333333333333333333,
  "reserveItems": [
    {
      "skuId": 6666666666666666666,
      "quantity": 50
    }
  ],
  "confirmedAt": "2026-03-30T10:00:00Z"
}
```

### 7.3 消息消费逻辑

**订单发货消息消费**：

```java
@Component
@RocketMQMessageListener(
    topic = "${erp.rocketmq.topics.order-shipped}",
    consumerGroup = "${rocketmq.consumer.group-prefix}order_shipped_consumer"
)
public class OrderShippedConsumer implements RocketMQListener<OrderShippedMessage> {

    @Override
    public void onMessage(OrderShippedMessage message) {
        // 更新订单状态为已发货
        SalesOrderEntity order = new SalesOrderEntity();
        order.setId(message.getOrderId());
        order.setOrderStatus(OrderStatus.SHIPPED.getCode());
        order.setDeliveryStatus(DeliveryStatus.SHIPPING.getCode());
        orderMapper.updateById(order);

        // 更新明细的发货数量
        for (OrderShippedMessage.Item item : message.getItems()) {
            orderItemMapper.updateDeliveredQuantity(
                message.getOrderId(), 
                item.getSkuId(), 
                item.getShippedQuantity()
            );
        }

        // 清除订单缓存
        evictOrderCache(message.getOrderId());
    }
}
```

---

## 8. 跨服务调用

### 8.1 调用其他服务

| 服务 | 接口 | 用途 | 调用时机 |
|------|------|------|----------|
| crm-svc | `GET /crm/internal/v1/customers/{id}` | 查询客户信息 | 创建订单时 |
| crm-svc | `GET /crm/internal/v1/customers/{id}/credit` | 查询信用额度 | 创建/确认订单时 |
| crm-svc | `POST /crm/internal/v1/customers/{id}/credit/deduct` | 扣减信用额度 | 订单创建时 |
| crm-svc | `POST /crm/internal/v1/customers/{id}/credit/release` | 释放信用额度 | 订单取消时 |
| basics-svc | `GET /basics/internal/v1/products/{id}` | 查询商品信息 | 创建订单时 |
| basics-svc | `POST /basics/internal/v1/products/skus/batch` | 批量查询SKU | 创建订单时 |
| basics-svc | `GET /basics/internal/v1/warehouses/{id}` | 查询仓库信息 | 创建订单时 |
| wms-svc | `POST /wms/internal/v1/inventory/reserve` | 预留库存 | 订单确认时 |
| wms-svc | `DELETE /wms/internal/v1/inventory/reserve/{id}` | 释放库存预留 | 订单取消时 |
| marketing-svc | `POST /marketing/internal/v1/promotions/apply` | 应用促销规则 | 订单计算金额时 |
| system-svc | `GET /system/internal/users/{id}` | 查询用户信息 | 查询销售员信息时 |

### 8.2 被其他服务调用

| 服务 | 接口 | 用途 |
|------|------|------|
| wms-svc | `GET /order/internal/v1/sales-orders/{id}` | 查询订单详情，用于出库 |
| wms-svc | `PUT /order/internal/v1/sales-orders/{id}/status` | 更新订单状态（发货/签收） |
| finance-svc | `GET /order/internal/v1/sales-orders/{id}` | 查询订单详情，用于生成应收 |
| finance-svc | `PUT /order/internal/v1/sales-orders/{id}/payment` | 更新支付状态 |
| crm-svc | `GET /order/internal/v1/sales-orders/by-customer/{customerId}` | 查询客户订单列表 |

### 8.3 分布式事务场景

| 场景 | 涉及服务 | 事务模式 | 说明 |
|------|----------|----------|------|
| 订单确认 + 库存预留 | order-svc + wms-svc | Seata AT模式 | 强一致性要求 |
| 订单取消 + 释放库存 + 释放额度 | order-svc + wms-svc + crm-svc | Seata AT模式 | 强一致性要求 |
| 订单创建 + 扣减额度 | order-svc + crm-svc | Seata AT模式 | 强一致性要求 |
| 订单状态变更通知 | order-svc → 其他服务 | 消息队列 | 最终一致性 |

---

## 9. 异常处理

### 9.1 业务异常定义

```java
public enum OrderErrorCode {

    // 销售订单相关 300101-300108
    ORDER_NOT_FOUND(300101, "订单不存在"),
    ORDER_STATUS_INVALID(300102, "订单状态不允许操作"),
    ORDER_ITEMS_EMPTY(300103, "订单明细为空"),
    ORDER_AMOUNT_ERROR(300104, "订单金额计算错误"),
    CREDIT_INSUFFICIENT(300105, "客户信用额度不足"),
    INVENTORY_INSUFFICIENT(300106, "商品库存不足"),
    ORDER_NO_EXISTS(300107, "订单号已存在"),
    ORDER_HAS_RELATED_DATA(300108, "订单已存在关联数据，无法删除"),

    // 采购订单相关 300201-300204
    PURCHASE_ORDER_NOT_FOUND(300201, "采购订单不存在"),
    PURCHASE_ORDER_STATUS_INVALID(300202, "采购订单状态不允许操作"),
    PURCHASE_ORDER_ITEMS_EMPTY(300203, "采购订单明细为空"),
    PURCHASE_ORDER_RECEIVED(300204, "采购订单已入库，无法删除"),

    // 退货相关 300301-300305
    RETURN_ORDER_NOT_FOUND(300301, "退货单不存在"),
    RETURN_ORDER_STATUS_INVALID(300302, "退货单状态不允许操作"),
    RETURN_QUANTITY_EXCEEDED(300303, "退货数量超过可退数量"),
    RETURN_ORDER_APPROVED(300304, "退货单已审核"),
    RETURN_ORDER_RECEIVED(300305, "退货单已入库");

    private final int code;
    private final String message;
}
```

### 9.2 全局异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return Result.fail(100002, "参数校验失败: " + message);
    }

    @ExceptionHandler(RedisConnectionFailureException.class)
    public Result<Void> handleRedisException(RedisConnectionFailureException e) {
        log.error("Redis连接失败", e);
        return Result.fail(100001, "系统繁忙，请稍后重试");
    }
}
```

---

## 10. 参考文档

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
