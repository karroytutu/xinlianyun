# wms-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统仓储物流服务

---

## 1. 业务概述

wms-svc 负责 ERP 系统的仓储物流全流程管理，核心业务包括：

- **入库管理**：采购入库、退货入库、调拨入库
- **出库管理**：销售出库、调拨出库、报损出库
- **库存管理**：实时库存、批次管理、库存预留、库存预警
- **配送管理**：配送计划、配送执行、签收确认
- **库存盘点**：盘点申请、盘点执行、盘盈盘亏处理

---

## 2. 核心业务流程

### 2.1 入库流程

#### 2.1.1 采购入库流程

```mermaid
flowchart TD
    A[采购订单确认] --> B[创建入库单]
    B --> C[提交入库单]
    C --> D{状态: 待收货}
    D --> E[开始收货]
    E --> F{状态: 收货中}
    F --> G[录入收货数量]
    G --> H{是否完成收货?}
    H -->|否| E
    H -->|是| I[完成入库]
    I --> J[更新库存]
    J --> K[发送入库完成消息]
    K --> L{状态: 已完成}
    
    D -->|取消| M[取消入库单]
    F -->|取消| M
    M --> N{状态: 已取消}
```

**业务规则**：

1. **入库单创建**：
   - 关联采购订单（sourceId）
   - 自动填充采购订单明细作为入库明细
   - 状态初始化为"草稿"

2. **收货校验**：
   - 收货数量不能超过预期数量
   - 支持分批收货
   - 收货时录入批次信息（批次号、生产日期、有效期）

3. **入库完成**：
   - 更新库存表（wms_inventory），增加实际库存
   - 记录库存变动日志（wms_inventory_log）
   - 发送入库完成消息（`{env}_inbound_completed`）
   - 更新采购订单入库状态

#### 2.1.2 退货入库流程

```mermaid
flowchart TD
    A[退货申请审批通过] --> B[创建退货入库单]
    B --> C[关联退货单]
    C --> D[提交入库单]
    D --> E{状态: 待收货}
    E --> F[接收退货商品]
    F --> G[检验商品质量]
    G --> H{检验合格?}
    H -->|是| I[录入收货数量]
    H -->|否| J[标记异常]
    I --> K[完成入库]
    K --> L[更新库存]
    L --> M[触发退款流程]
```

**业务规则**：

1. **退货入库关联原订单**，可追溯退货原因
2. **商品检验**：退货商品需要检验，合格才能入库
3. **触发退款**：入库完成后，通知财务服务进行退款

#### 2.1.3 调拨入库流程

```mermaid
flowchart TD
    A[调拨出库完成] --> B[创建调拨入库单]
    B --> C[在途库存增加]
    C --> D[到达目标仓库]
    D --> E[开始收货]
    E --> F[确认收货数量]
    F --> G{数量一致?}
    G -->|是| H[完成入库]
    G -->|否| I[记录差异]
    I --> J[处理差异]
    J --> H
    H --> K[在途库存转实际库存]
```

---

### 2.2 出库流程

#### 2.2.1 销售出库流程

```mermaid
flowchart TD
    A[订单确认] --> B[预留库存]
    B --> C{预留成功?}
    C -->|否| D[返回库存不足错误]
    C -->|是| E[创建出库单]
    E --> F{状态: 草稿}
    F --> G[提交出库单]
    G --> H{状态: 待拣货}
    H --> I[开始拣货]
    I --> J{状态: 拣货中}
    J --> K[录入拣货数量]
    K --> L[完成拣货]
    L --> M{状态: 待核对}
    M --> N[核对拣货数量]
    N --> O[确认发货]
    O --> P[扣减库存]
    P --> Q[清除库存预留]
    Q --> R[创建配送单]
    R --> S{状态: 已发货}
    S --> T[发送发货消息]
    T --> U[通知订单服务更新状态]
    
    H -->|取消| V[取消出库单]
    J -->|取消| V
    M -->|取消| V
    V --> W[释放库存预留]
    W --> X{状态: 已取消}
```

**业务规则**：

1. **库存预留**：
   - 订单确认时，调用库存预留接口
   - 预留成功后，库存进入预留状态
   - 预留有有效期，超时自动释放

2. **拣货规则**：
   - 支持按批次拣货（FIFO 先进先出）
   - 可指定库位拣货
   - 拣货数量确认后才可发货

3. **发货扣减**：
   - 发货时扣减实际库存
   - 清除对应的库存预留记录
   - 记录库存变动日志

#### 2.2.2 调拨出库流程

```mermaid
flowchart TD
    A[创建调拨申请] --> B[审批通过]
    B --> C[创建调拨出库单]
    C --> D[拣货出库]
    D --> E[库存减少]
    E --> F[在途库存增加]
    F --> G[发送调拨出库消息]
    G --> H[目标仓库创建调拨入库单]
```

#### 2.2.3 报损出库流程

```mermaid
flowchart TD
    A[发现损耗] --> B[创建报损单]
    B --> C[审批]
    C --> D{审批通过?}
    D -->|否| E[驳回]
    D -->|是| F[创建报损出库单]
    F --> G[确认出库]
    G --> H[扣减库存]
    H --> I[记录损耗原因]
```

---

### 2.3 库存预留流程

```mermaid
flowchart TD
    A[订单确认] --> B[调用预留接口]
    B --> C{校验库存}
    C -->|库存不足| D[返回失败]
    C -->|库存充足| E[创建预留记录]
    E --> F[更新库存表]
    F --> G[reserved_qty += 请求数量]
    G --> H[available_qty -= 请求数量]
    H --> I[返回预留ID]
    
    J[订单发货] --> K[调用扣减接口]
    K --> L[扣减实际库存]
    L --> M[actual_qty -= 扣减数量]
    M --> N[reserved_qty -= 扣减数量]
    N --> O[更新预留记录状态为已扣减]
    
    P[订单取消] --> Q[调用释放接口]
    Q --> R[更新库存表]
    R --> S[reserved_qty -= 释放数量]
    S --> T[available_qty += 释放数量]
    T --> U[更新预留记录状态为已释放]
```

**关键代码示例**：

```java
@Service
public class InventoryReserveServiceImpl implements InventoryReserveService {

    @Autowired
    private InventoryMapper inventoryMapper;
    
    @Autowired
    private InventoryReserveMapper reserveMapper;
    
    @Transactional(rollbackFor = Exception.class)
    @Override
    public InventoryReserveResultDTO reserve(InventoryReserveRequestDTO request) {
        // 1. 校验库存是否充足
        for (InventoryReserveItemDTO item : request.getItems()) {
            InventoryEntity inventory = inventoryMapper.selectByWarehouseAndSku(
                request.getWarehouseId(), item.getSkuId());
            if (inventory == null || inventory.getAvailableQty() < item.getQuantity()) {
                throw new BusinessException(400101, "库存不足");
            }
        }
        
        // 2. 创建预留记录
        InventoryReserveEntity reserve = new InventoryReserveEntity();
        reserve.setReserveNo(generateReserveNo());
        reserve.setOrderId(request.getOrderId());
        reserve.setOrderNo(request.getOrderNo());
        reserve.setWarehouseId(request.getWarehouseId());
        reserve.setReserveType(request.getReserveType());
        reserve.setStatus(ReserveStatus.RESERVED.getCode());
        reserve.setExpireAt(request.getExpireAt());
        reserveMapper.insert(reserve);
        
        // 3. 更新库存（使用乐观锁）
        for (InventoryReserveItemDTO item : request.getItems()) {
            InventoryEntity inventory = inventoryMapper.selectByWarehouseAndSku(
                request.getWarehouseId(), item.getSkuId());
            
            inventory.setReservedQty(inventory.getReservedQty() + item.getQuantity());
            inventory.setAvailableQty(inventory.getAvailableQty() - item.getQuantity());
            
            int rows = inventoryMapper.updateByIdWithVersion(inventory);
            if (rows == 0) {
                throw new BusinessException(400103, "库存预留失败，请重试");
            }
        }
        
        return buildReserveResult(reserve);
    }
}
```

---

### 2.4 配送管理流程

```mermaid
flowchart TD
    A[出库发货] --> B[创建配送单]
    B --> C{状态: 待发货}
    C --> D[分配配送员]
    D --> E[分配车辆]
    E --> F[开始配送]
    F --> G{状态: 配送中}
    G --> H[到达目的地]
    H --> I[客户签收]
    I --> J{签收数量}
    J -->|全部签收| K{状态: 已送达}
    J -->|部分签收/拒收| L{状态: 签收异常}
    L --> M[处理异常]
    M --> N[更新订单状态]
    K --> N
```

---

## 3. 状态机设计

### 3.1 入库单状态机

#### 3.1.1 状态定义

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 草稿 | DRAFT | 入库单创建中，可编辑删除 |
| 2 | 待收货 | PENDING_RECEIVE | 已提交，等待收货 |
| 3 | 收货中 | RECEIVING | 正在收货中 |
| 4 | 已完成 | COMPLETED | 入库完成 |
| 5 | 已取消 | CANCELLED | 入库已取消 |

#### 3.1.2 状态转换规则

| 当前状态 | 允许转换的状态 | 触发动作 |
|----------|----------------|----------|
| DRAFT | PENDING_RECEIVE, CANCELLED | 提交/取消 |
| PENDING_RECEIVE | RECEIVING, CANCELLED | 开始收货/取消 |
| RECEIVING | COMPLETED, CANCELLED | 完成入库/取消 |
| COMPLETED | - | 终态 |
| CANCELLED | - | 终态 |

#### 3.1.3 状态机图

```
          ┌──────────────────────────────────────────────────┐
          │                                                  │
          ▼                                                  │
    ┌─────────┐    submit    ┌──────────────┐    receive    │
    │  DRAFT  │─────────────▶│PENDING_RECEIVE│─────────────┐ │
    └─────────┘              └──────────────┘              │ │
          │                        │                       ▼ │
          │ cancel                 │ cancel        ┌──────────┐
          │                        │               │RECEIVING │
          │                        └──────────────▶└──────────┘
          │                                        │       │
          ▼                                        │       │ complete
    ┌───────────┐                                  │       │
    │ CANCELLED │◀─────────────────────────────────┘       │
    └───────────┘                                  │       │
                                                   │       ▼
                                            ┌─────────────┐
                                            │  COMPLETED  │
                                            └─────────────┘
```

---

### 3.2 出库单状态机

#### 3.2.1 状态定义

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 草稿 | DRAFT | 出库单创建中 |
| 2 | 待拣货 | PENDING_PICK | 已提交，等待拣货 |
| 3 | 拣货中 | PICKING | 正在拣货中 |
| 4 | 待核对 | PENDING_VERIFY | 拣货完成，等待核对 |
| 5 | 已发货 | SHIPPED | 已发货出库 |
| 6 | 配送中 | IN_DELIVERY | 配送中 |
| 7 | 已送达 | DELIVERED | 客户已签收 |
| 8 | 已取消 | CANCELLED | 出库已取消 |

#### 3.2.2 状态转换规则

| 当前状态 | 允许转换的状态 | 触发动作 |
|----------|----------------|----------|
| DRAFT | PENDING_PICK, CANCELLED | 提交/取消 |
| PENDING_PICK | PICKING, CANCELLED | 开始拣货/取消 |
| PICKING | PENDING_VERIFY, CANCELLED | 完成拣货/取消 |
| PENDING_VERIFY | SHIPPED, CANCELLED | 核对确认/取消 |
| SHIPPED | IN_DELIVERY | 开始配送 |
| IN_DELIVERY | DELIVERED | 签收确认 |
| DELIVERED | - | 终态 |
| CANCELLED | - | 终态 |

#### 3.2.3 状态机图

```
DRAFT ──submit──▶ PENDING_PICK ──pick──▶ PICKING ──verify──▶ PENDING_VERIFY ──ship──▶ SHIPPED
  │                   │                     │                       │                       │
  │ cancel            │ cancel              │ cancel                │ cancel                │
  │                   │                     │                       │                       │
  ▼                   ▼                     ▼                       ▼                       ▼
CANCELLED ◀────────────────────────────────────────────────────────────────────────────────
                                                                                │
                                                                                │ deliver
                                                                                ▼
                                                                         IN_DELIVERY
                                                                                │
                                                                                │ sign
                                                                                ▼
                                                                          DELIVERED
```

---

### 3.3 配送单状态机

#### 3.3.1 状态定义

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 待发货 | PENDING_SHIP | 配送单创建，等待发货 |
| 2 | 配送中 | IN_DELIVERY | 配送员正在配送 |
| 3 | 已送达 | DELIVERED | 客户已签收 |
| 4 | 签收异常 | DELIVERY_EXCEPTION | 签收异常（部分签收/拒收） |

#### 3.3.2 状态转换规则

| 当前状态 | 允许转换的状态 | 触发动作 |
|----------|----------------|----------|
| PENDING_SHIP | IN_DELIVERY | 发货 |
| IN_DELIVERY | DELIVERED, DELIVERY_EXCEPTION | 正常签收/异常签收 |
| DELIVERED | - | 终态 |
| DELIVERY_EXCEPTION | DELIVERED | 处理异常完成 |

---

### 3.4 库存预留状态机

#### 3.4.1 状态定义

| 状态值 | 状态名称 | 英文标识 | 说明 |
|--------|----------|----------|------|
| 1 | 已预留 | RESERVED | 库存已预留 |
| 2 | 已扣减 | DEDUCTED | 发货时已扣减 |
| 3 | 已释放 | RELEASED | 订单取消时释放 |
| 4 | 已过期 | EXPIRED | 预留超时自动过期 |

#### 3.4.2 状态转换规则

| 当前状态 | 允许转换的状态 | 触发动作 |
|----------|----------------|----------|
| RESERVED | DEDUCTED, RELEASED, EXPIRED | 发货扣减/订单取消/超时 |
| DEDUCTED | - | 终态 |
| RELEASED | - | 终态 |
| EXPIRED | - | 终态 |

---

## 4. 库存计算规则

### 4.1 库存参数定义

| 参数名 | 字段名 | 说明 |
|--------|--------|------|
| 实际库存 | actual_qty | 物理库存，仓库中实际存在的商品数量 |
| 预留库存 | reserved_qty | 已被订单占用但尚未发货的库存 |
| 冻结库存 | frozen_qty | 因盘点、质量问题等原因被冻结的库存 |
| 可用库存 | available_qty | 可以被新订单预留的库存 |
| 在途库存 | in_transit_qty | 正在调拨途中的库存 |

### 4.2 计算公式

```
可用库存 = 实际库存 - 预留库存 - 冻结库存
available_qty = actual_qty - reserved_qty - frozen_qty
```

### 4.3 库存变动场景

| 操作 | actual_qty | reserved_qty | frozen_qty | available_qty |
|------|------------|--------------|------------|---------------|
| 入库 | +N | - | - | +N |
| 出库 | -N | - | - | -N |
| 预留 | - | +N | - | -N |
| 扣减（发货） | -N | -N | - | - |
| 释放（取消） | - | -N | - | +N |
| 冻结 | - | - | +N | -N |
| 解冻 | - | - | -N | +N |

### 4.4 库存预警规则

```java
public class InventoryAlertRule {
    
    /**
     * 低库存预警
     * 触发条件：available_qty < min_stock
     */
    public static boolean isLowStock(InventoryEntity inventory) {
        return inventory.getAvailableQty().compareTo(inventory.getMinStock()) < 0;
    }
    
    /**
     * 缺货预警
     * 触发条件：available_qty = 0
     */
    public static boolean isOutOfStock(InventoryEntity inventory) {
        return inventory.getAvailableQty().compareTo(BigDecimal.ZERO) == 0;
    }
    
    /**
     * 超库存预警
     * 触发条件：actual_qty > max_stock
     */
    public static boolean isOverStock(InventoryEntity inventory) {
        return inventory.getActualQty().compareTo(inventory.getMaxStock()) > 0;
    }
    
    /**
     * 效期预警
     * 触发条件：expiry_date - 当前日期 <= 预警天数
     */
    public static boolean isExpirySoon(InventoryEntity inventory, int alertDays) {
        if (inventory.getExpiryDate() == null) {
            return false;
        }
        long daysToExpiry = ChronoUnit.DAYS.between(LocalDate.now(), inventory.getExpiryDate());
        return daysToExpiry > 0 && daysToExpiry <= alertDays;
    }
}
```

---

## 5. 批次管理规则

### 5.1 批次号生成规则

| 规则 | 说明 |
|------|------|
| 格式 | B + 年月日 + 4位序号 |
| 示例 | B202603300001 |
| 生成时机 | 入库时自动生成或手动指定 |

### 5.2 FIFO 出库策略

**先进先出（FIFO）原则**：优先出库生产日期较早的批次，避免商品过期。

```java
@Service
public class FifoAllocationService {
    
    /**
     * FIFO批次分配
     * 按生产日期升序，优先分配最早生产的批次
     */
    public List<BatchAllocationDTO> allocateByFifo(
            Long warehouseId, Long skuId, BigDecimal requiredQty) {
        
        // 查询该SKU所有可用批次（按生产日期升序）
        List<InventoryEntity> batches = inventoryMapper.selectAvailableBatches(
            warehouseId, skuId, "production_date ASC");
        
        List<BatchAllocationDTO> allocations = new ArrayList<>();
        BigDecimal remainingQty = requiredQty;
        
        for (InventoryEntity batch : batches) {
            if (remainingQty.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            
            BigDecimal allocateQty = batch.getAvailableQty().min(remainingQty);
            allocations.add(new BatchAllocationDTO(
                batch.getBatchNo(), allocateQty, batch.getProductionDate()));
            remainingQty = remainingQty.subtract(allocateQty);
        }
        
        if (remainingQty.compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(400101, "库存不足");
        }
        
        return allocations;
    }
}
```

### 5.3 效期管理

| 规则 | 说明 |
|------|------|
| 效期预警天数 | 默认30天，可配置 |
| 效期拦截 | 效期预警商品禁止出库（可配置） |
| 过期处理 | 过期商品自动冻结，等待处理 |

---

## 6. 跨服务编排

### 6.1 分布式事务场景（Seata AT模式）

#### 6.1.1 入库完成更新成本

```java
@GlobalTransactional(rollbackFor = Exception.class)
public void completeInbound(Long inboundId) {
    // 1. 更新入库单状态
    InboundEntity inbound = inboundMapper.selectById(inboundId);
    inbound.setStatus(InboundStatus.COMPLETED.getCode());
    inboundMapper.updateById(inbound);
    
    // 2. 更新库存
    for (InboundItemEntity item : inbound.getItems()) {
        inventoryService.increaseStock(
            inbound.getWarehouseId(), 
            item.getSkuId(), 
            item.getBatchNo(), 
            item.getReceivedQty(),
            item.getUnitPrice()
        );
    }
    
    // 3. 更新采购订单状态（跨服务）
    if (inbound.getSourceId() != null && inbound.getInboundType() == 1) {
        purchaseOrderClient.updateInboundStatus(
            inbound.getSourceId(), 
            InboundStatus.COMPLETED.getCode()
        );
    }
}
```

#### 6.1.2 出库完成同步财务

```java
@GlobalTransactional(rollbackFor = Exception.class)
public void completeOutbound(Long outboundId) {
    // 1. 更新出库单状态
    OutboundEntity outbound = outboundMapper.selectById(outboundId);
    outbound.setStatus(OutboundStatus.SHIPPED.getCode());
    outboundMapper.updateById(outbound);
    
    // 2. 扣减库存
    for (OutboundItemEntity item : outbound.getItems()) {
        inventoryService.decreaseStock(
            outbound.getWarehouseId(),
            item.getSkuId(),
            item.getBatchNo(),
            item.getShippedQty()
        );
    }
    
    // 3. 更新订单状态（跨服务）
    if (outbound.getOrderId() != null) {
        orderClient.updateOrderStatus(
            outbound.getOrderId(),
            OrderStatus.SHIPPED.getCode()
        );
    }
    
    // 4. 创建出库凭证（跨服务）
    financeClient.createOutboundVoucher(buildVoucherDTO(outbound));
}
```

### 6.2 消息通知场景（RocketMQ）

#### 6.2.1 消费事件

| Topic | 生产者 | 处理逻辑 |
|-------|--------|----------|
| `{env}_order_confirmed` | order-svc | 预留库存 |
| `{env}_order_cancelled` | order-svc | 释放库存预留 |

**消费者示例**：

```java
@Component
@RocketMQMessageListener(
    topic = "${erp.rocketmq.topics.order-confirmed}",
    consumerGroup = "${rocketmq.consumer.group-prefix}wms-order-consumer"
)
public class OrderConfirmedConsumer implements RocketMQListener<OrderConfirmedEvent> {
    
    @Autowired
    private InventoryReserveService reserveService;
    
    @Override
    public void onMessage(OrderConfirmedEvent event) {
        // 幂等检查
        if (reserveService.existsByOrderId(event.getOrderId())) {
            log.info("订单已预留库存，跳过: {}", event.getOrderId());
            return;
        }
        
        // 预留库存
        InventoryReserveRequestDTO request = buildReserveRequest(event);
        reserveService.reserve(request);
    }
}
```

#### 6.2.2 生产事件

| Topic | 消费者 | 触发时机 |
|-------|--------|----------|
| `{env}_inbound_completed` | order-svc, finance-svc | 入库完成 |
| `{env}_outbound_completed` | order-svc, finance-svc | 出库完成 |
| `{env}_order_shipped` | order-svc, crm-svc | 订单发货 |
| `{env}_order_delivered` | order-svc, finance-svc, crm-svc | 订单签收 |
| `{env}_inventory_updated` | order-svc, report-svc | 库存变更 |

**生产者示例**：

```java
@Service
public class InventoryMessageService {
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    
    @Value("${erp.rocketmq.topics.inbound-completed}")
    private String inboundCompletedTopic;
    
    public void sendInboundCompletedEvent(InboundEntity inbound) {
        InboundCompletedEvent event = InboundCompletedEvent.builder()
            .inboundId(inbound.getId())
            .inboundNo(inbound.getInboundNo())
            .warehouseId(inbound.getWarehouseId())
            .sourceId(inbound.getSourceId())
            .sourceType(inbound.getInboundType())
            .totalQty(inbound.getTotalQty())
            .totalAmount(inbound.getTotalAmount())
            .completedAt(LocalDateTime.now())
            .build();
            
        rocketMQTemplate.asyncSend(inboundCompletedTopic, event, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("入库完成消息发送成功: {}", event.getInboundNo());
            }
            
            @Override
            public void onException(Throwable e) {
                log.error("入库完成消息发送失败: {}", event.getInboundNo(), e);
            }
        });
    }
}
```

---

## 7. 异常处理

### 7.1 错误码定义

| 错误码 | 错误信息 | 处理建议 |
|--------|----------|----------|
| 400101 | 库存不足 | 检查库存数量，等待补货或减少订单数量 |
| 400102 | 批次不存在 | 检查批次号是否正确 |
| 400103 | 库存预留失败 | 库存正在被其他操作占用，请稍后重试 |
| 400104 | 库存扣减失败 | 检查库存状态，确保未被冻结 |
| 400105 | 库存不存在 | 该SKU在该仓库无库存记录 |
| 400106 | 库存已冻结 | 该SKU库存正在盘点中，暂不可操作 |
| 400107 | 批次已过期 | 该批次商品已过期，不可出库 |
| 400108 | 库存调整失败 | 检查调整数量是否超出限制 |
| 400201 | 入库单不存在 | 检查入库单ID是否正确 |
| 400202 | 入库单状态不允许操作 | 检查入库单当前状态 |
| 400301 | 出库单不存在 | 检查出库单ID是否正确 |
| 400302 | 出库单状态不允许操作 | 检查出库单当前状态 |
| 400303 | 拣货数量不匹配 | 拣货数量需与需求数量一致 |
| 400306 | 出库数量超过库存 | 检查可用库存数量 |

### 7.2 异常处理策略

```java
@RestControllerAdvice
public class WmsExceptionHandler {
    
    /**
     * 业务异常处理
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }
    
    /**
     * 库存不足异常
     */
    @ExceptionHandler(InsufficientInventoryException.class)
    public Result<Void> handleInsufficientInventory(InsufficientInventoryException e) {
        log.warn("库存不足: skuId={}, required={}, available={}", 
            e.getSkuId(), e.getRequiredQty(), e.getAvailableQty());
        return Result.fail(400101, 
            String.format("库存不足，需要%d，可用%d", 
                e.getRequiredQty(), e.getAvailableQty()));
    }
    
    /**
     * 乐观锁冲突异常
     */
    @ExceptionHandler(OptimisticLockException.class)
    public Result<Void> handleOptimisticLock(OptimisticLockException e) {
        log.warn("乐观锁冲突，请重试");
        return Result.fail(400103, "操作冲突，请刷新后重试");
    }
}
```

---

## 8. 并发控制

### 8.1 库存操作乐观锁

```java
/**
 * 库存更新使用乐观锁
 */
@Update("UPDATE wms_inventory SET " +
        "actual_qty = #{actualQty}, " +
        "reserved_qty = #{reservedQty}, " +
        "frozen_qty = #{frozenQty}, " +
        "available_qty = #{availableQty}, " +
        "version = version + 1, " +
        "updated_at = CURRENT_TIMESTAMP " +
        "WHERE id = #{id} AND version = #{version} AND is_deleted = 0")
int updateByIdWithVersion(InventoryEntity entity);
```

### 8.2 库存预留分布式锁

```java
@Service
public class InventoryReserveServiceImpl {
    
    @Autowired
    private RedissonClient redissonClient;
    
    public InventoryReserveResultDTO reserve(InventoryReserveRequestDTO request) {
        // 按仓库+SKU粒度加锁，避免全局锁
        Map<Long, RLock> locks = new HashMap<>();
        try {
            // 按SKU ID排序，避免死锁
            List<Long> sortedSkuIds = request.getItems().stream()
                .map(InventoryReserveItemDTO::getSkuId)
                .sorted()
                .collect(Collectors.toList());
            
            for (Long skuId : sortedSkuIds) {
                String lockKey = String.format("inventory:lock:%d:%d", 
                    request.getWarehouseId(), skuId);
                RLock lock = redissonClient.getLock(lockKey);
                lock.lock(10, TimeUnit.SECONDS);
                locks.put(skuId, lock);
            }
            
            // 执行预留逻辑
            return doReserve(request);
            
        } finally {
            // 释放所有锁
            locks.values().forEach(RLock::unlock);
        }
    }
}
```

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
