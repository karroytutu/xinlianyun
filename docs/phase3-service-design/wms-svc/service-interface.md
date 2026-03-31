# wms-svc 服务间接口设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统仓储物流服务

---

## 1. 服务调用关系图

```
                              ┌─────────────┐
                              │ basics-svc  │
                              │ (商品/仓库)  │
                              └──────┬──────┘
                                     │
                                     │ 被调用
                                     │
                              ┌──────┴──────┐
                              │   wms-svc   │
                              │   (仓储)     │
                              └──────┬──────┘
                                     │
                    ┌────────────────┼────────────────┐
                    │                │                │
                    ▼                ▼                ▼
             ┌───────────┐   ┌───────────┐   ┌───────────┐
             │ order-svc │   │finance-svc│   │report-svc │
             │  (订单)   │   │  (财务)   │   │  (报表)   │
             └───────────┘   └───────────┘   └───────────┘
```

---

## 2. wms-svc 提供的接口

### 2.1 Feign Client 定义

```java
@FeignClient(name = "wms-svc", contextId = "wmsInternalClient")
public interface WmsInternalClient {

    /**
     * 查询库存
     */
    @GetMapping("/wms/internal/v1/inventory")
    Result<InventoryDTO> getInventory(
        @RequestParam("warehouseId") Long warehouseId,
        @RequestParam("skuId") Long skuId);

    /**
     * 批量查询库存
     */
    @PostMapping("/wms/internal/v1/inventory/batch")
    Result<List<InventoryDTO>> batchGetInventory(
        @RequestBody InventoryBatchQueryRequestDTO request);

    /**
     * 预留库存
     */
    @PostMapping("/wms/internal/v1/inventory/reserve")
    Result<InventoryReserveResultDTO> reserveInventory(
        @RequestBody InventoryReserveRequestDTO request);

    /**
     * 释放库存预留
     */
    @DeleteMapping("/wms/internal/v1/inventory/reserve/{reserveId}")
    Result<Boolean> releaseReserve(
        @PathVariable("reserveId") Long reserveId,
        @RequestParam(value = "reason", required = false) String reason);

    /**
     * 扣减库存
     */
    @PostMapping("/wms/internal/v1/inventory/deduct")
    Result<InventoryDeductResultDTO> deductInventory(
        @RequestBody InventoryDeductRequestDTO request);

    /**
     * 查询配送单
     */
    @GetMapping("/wms/internal/v1/deliveries/{id}")
    Result<DeliveryDTO> getDeliveryById(@PathVariable("id") Long id);
}
```

---

### 2.2 DTO 数据传输对象

#### 2.2.1 InventoryDTO（库存信息）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    private Long id;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 总库存
     */
    private BigDecimal totalQty;

    /**
     * 预留库存
     */
    private BigDecimal reservedQty;

    /**
     * 冻结库存
     */
    private BigDecimal frozenQty;

    /**
     * 可用库存
     */
    private BigDecimal availableQty;

    /**
     * 在途库存
     */
    private BigDecimal inTransitQty;

    /**
     * 成本价
     */
    private BigDecimal costPrice;
}
```

#### 2.2.2 InventoryBatchQueryRequestDTO（批量查询请求）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryBatchQueryRequestDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * SKU ID列表
     */
    @NotEmpty(message = "SKU列表不能为空")
    @Size(max = 100, message = "单次最多查询100个SKU")
    private List<Long> skuIds;
}
```

#### 2.2.3 InventoryReserveRequestDTO（预留请求）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReserveRequestDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 订单编号
     */
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 预留明细列表
     */
    @NotEmpty(message = "预留明细不能为空")
    private List<InventoryReserveItemDTO> items;

    /**
     * 预留类型（1-订单预留 2-调拨预留 3-其他）
     */
    private Integer reserveType = 1;

    /**
     * 过期时间
     */
    private LocalDateTime expireAt;
}
```

#### 2.2.4 InventoryReserveItemDTO（预留明细）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReserveItemDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    /**
     * 预留数量
     */
    @NotNull(message = "预留数量不能为空")
    @DecimalMin(value = "0.0001", message = "预留数量必须大于0")
    private BigDecimal quantity;
}
```

#### 2.2.5 InventoryReserveResultDTO（预留结果）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReserveResultDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 预留ID
     */
    private Long reserveId;

    /**
     * 预留单号
     */
    private String reserveNo;

    /**
     * 预留明细结果
     */
    private List<InventoryReserveItemResultDTO> reserveItems;
}
```

#### 2.2.6 InventoryReserveItemResultDTO（预留明细结果）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryReserveItemResultDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 请求数量
     */
    private BigDecimal requestedQty;

    /**
     * 预留数量
     */
    private BigDecimal reservedQty;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 失败原因
     */
    private String failReason;
}
```

#### 2.2.7 InventoryDeductRequestDTO（扣减请求）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDeductRequestDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 订单编号
     */
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * 预留ID
     */
    private Long reserveId;

    /**
     * 扣减明细列表
     */
    @NotEmpty(message = "扣减明细不能为空")
    private List<InventoryDeductItemDTO> items;

    /**
     * 扣减类型（1-出库扣减 2-其他）
     */
    private Integer deductType = 1;
}
```

#### 2.2.8 InventoryDeductItemDTO（扣减明细）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDeductItemDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    /**
     * 扣减数量
     */
    @NotNull(message = "扣减数量不能为空")
    @DecimalMin(value = "0.0001", message = "扣减数量必须大于0")
    private BigDecimal quantity;

    /**
     * 批次号
     */
    private String batchNo;
}
```

#### 2.2.9 InventoryDeductResultDTO（扣减结果）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryDeductResultDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 扣减明细结果
     */
    private List<InventoryDeductItemResultDTO> deductItems;
}
```

#### 2.2.10 DeliveryDTO（配送单信息）

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 配送单ID
     */
    private Long id;

    /**
     * 配送单号
     */
    private String deliveryNo;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 出库单编号
     */
    private String outboundNo;

    /**
     * 状态（1-待发货 2-配送中 3-已送达 4-签收异常）
     */
    private Integer status;

    /**
     * 状态名称
     */
    private String statusName;

    /**
     * 配送地址
     */
    private String destination;

    /**
     * 配送员姓名
     */
    private String deliveryPerson;

    /**
     * 配送员电话
     */
    private String deliveryPhone;

    /**
     * 配送总数量
     */
    private BigDecimal totalQty;

    /**
     * 签收数量
     */
    private BigDecimal signedQty;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;

    /**
     * 送达时间
     */
    private LocalDateTime deliveredAt;
}
```

---

## 3. wms-svc 调用的接口

### 3.1 BasicsInternalClient（basics-svc）

```java
@FeignClient(name = "basics-svc", contextId = "wmsBasicsClient")
public interface BasicsInternalClient {

    /**
     * 查询SKU信息
     */
    @GetMapping("/basics/internal/v1/skus/{id}")
    Result<SkuDTO> getSkuById(@PathVariable("id") Long id);

    /**
     * 批量查询SKU信息
     */
    @PostMapping("/basics/internal/v1/skus/batch")
    Result<List<SkuDTO>> batchGetSkus(@RequestBody List<Long> ids);

    /**
     * 查询仓库信息
     */
    @GetMapping("/basics/internal/v1/warehouses/{id}")
    Result<WarehouseDTO> getWarehouseById(@PathVariable("id") Long id);

    /**
     * 查询供应商信息
     */
    @GetMapping("/basics/internal/v1/suppliers/{id}")
    Result<SupplierDTO> getSupplierById(@PathVariable("id") Long id);

    /**
     * 查询车辆信息
     */
    @GetMapping("/basics/internal/v1/vehicles/{id}")
    Result<VehicleDTO> getVehicleById(@PathVariable("id") Long id);
}
```

**使用场景**：

| 接口 | 使用场景 |
|------|----------|
| getSkuById | 入库/出库时获取SKU信息 |
| batchGetSkus | 批量获取SKU信息用于库存查询 |
| getWarehouseById | 入库/出库时校验仓库 |
| getSupplierById | 采购入库时获取供应商信息 |
| getVehicleById | 配送管理时获取车辆信息 |

---

### 3.2 OrderInternalClient（order-svc）

```java
@FeignClient(name = "order-svc", contextId = "wmsOrderClient")
public interface OrderInternalClient {

    /**
     * 查询订单信息
     */
    @GetMapping("/order/internal/v1/sales-orders/{id}")
    Result<SalesOrderDTO> getOrderById(@PathVariable("id") Long id);

    /**
     * 查询订单明细
     */
    @GetMapping("/order/internal/v1/sales-orders/{id}/items")
    Result<List<SalesOrderItemDTO>> getOrderItems(@PathVariable("id") Long id);

    /**
     * 更新订单状态
     */
    @PutMapping("/order/internal/v1/sales-orders/{id}/status")
    Result<Boolean> updateOrderStatus(
        @PathVariable("id") Long id,
        @RequestBody OrderStatusUpdateDTO request);

    /**
     * 查询采购订单
     */
    @GetMapping("/order/internal/v1/purchase-orders/{id}")
    Result<PurchaseOrderDTO> getPurchaseOrderById(@PathVariable("id") Long id);

    /**
     * 更新采购订单入库状态
     */
    @PutMapping("/order/internal/v1/purchase-orders/{id}/inbound-status")
    Result<Boolean> updatePurchaseOrderInboundStatus(
        @PathVariable("id") Long id,
        @RequestParam("status") Integer status);
}
```

**使用场景**：

| 接口 | 使用场景 |
|------|----------|
| getOrderById | 创建出库单时获取订单信息 |
| getOrderItems | 创建出库单时获取订单明细 |
| updateOrderStatus | 发货/签收时更新订单状态 |
| getPurchaseOrderById | 采购入库时获取采购订单信息 |
| updatePurchaseOrderInboundStatus | 入库完成时更新采购订单状态 |

---

### 3.3 FinanceInternalClient（finance-svc）

```java
@FeignClient(name = "finance-svc", contextId = "wmsFinanceClient")
public interface FinanceInternalClient {

    /**
     * 创建出库凭证
     */
    @PostMapping("/finance/internal/v1/vouchers/outbound")
    Result<Long> createOutboundVoucher(@RequestBody OutboundVoucherDTO request);

    /**
     * 创建入库凭证
     */
    @PostMapping("/finance/internal/v1/vouchers/inbound")
    Result<Long> createInboundVoucher(@RequestBody InboundVoucherDTO request);

    /**
     * 更新库存成本
     */
    @PutMapping("/finance/internal/v1/inventory-cost")
    Result<Boolean> updateInventoryCost(@RequestBody InventoryCostUpdateDTO request);
}
```

**使用场景**：

| 接口 | 使用场景 |
|------|----------|
| createOutboundVoucher | 出库完成时创建出库凭证 |
| createInboundVoucher | 入库完成时创建入库凭证 |
| updateInventoryCost | 入库时更新库存成本 |

---

## 4. 消息事件定义

### 4.1 消费事件

#### 4.1.1 OrderConfirmedEvent（订单确认事件）

**Topic**: `{env}_order_confirmed`

**生产者**: order-svc

**消费者**: wms-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 订单明细
     */
    private List<OrderConfirmedItem> items;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;
}
```

**处理逻辑**：
1. 检查是否已预留（幂等）
2. 调用库存预留接口
3. 发送预留结果通知

---

#### 4.1.2 OrderCancelledEvent（订单取消事件）

**Topic**: `{env}_order_cancelled`

**生产者**: order-svc

**消费者**: wms-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelledEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;
}
```

**处理逻辑**：
1. 查询库存预留记录
2. 释放库存预留
3. 发送释放结果通知

---

### 4.2 生产事件

#### 4.2.1 InboundCompletedEvent（入库完成事件）

**Topic**: `{env}_inbound_completed`

**生产者**: wms-svc

**消费者**: order-svc, finance-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InboundCompletedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * 入库单号
     */
    private String inboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 入库类型（1-采购 2-退货 3-调拨）
     */
    private Integer inboundType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

    /**
     * 来源单据编号
     */
    private String sourceNo;

    /**
     * 总数量
     */
    private BigDecimal totalQty;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 入库明细
     */
    private List<InboundCompletedItem> items;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;
}
```

---

#### 4.2.2 OutboundCompletedEvent（出库完成事件）

**Topic**: `{env}_outbound_completed`

**生产者**: wms-svc

**消费者**: order-svc, finance-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboundCompletedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 出库单号
     */
    private String outboundNo;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 出库类型（1-销售 2-调拨 3-报损）
     */
    private Integer outboundType;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 关联订单编号
     */
    private String orderNo;

    /**
     * 总数量
     */
    private BigDecimal totalQty;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;
}
```

---

#### 4.2.3 OrderShippedEvent（订单发货事件）

**Topic**: `{env}_order_shipped`

**生产者**: wms-svc

**消费者**: order-svc, crm-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderShippedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 配送单ID
     */
    private Long deliveryId;

    /**
     * 配送单号
     */
    private String deliveryNo;

    /**
     * 配送员姓名
     */
    private String deliveryPerson;

    /**
     * 配送员电话
     */
    private String deliveryPhone;

    /**
     * 预计送达时间
     */
    private LocalDateTime estimatedDeliveryTime;

    /**
     * 发货时间
     */
    private LocalDateTime shippedAt;
}
```

---

#### 4.2.4 OrderDeliveredEvent（订单签收事件）

**Topic**: `{env}_order_delivered`

**生产者**: wms-svc

**消费者**: order-svc, finance-svc, crm-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDeliveredEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 配送单ID
     */
    private Long deliveryId;

    /**
     * 配送单号
     */
    private String deliveryNo;

    /**
     * 签收数量
     */
    private BigDecimal signedQty;

    /**
     * 签收人
     */
    private String signedBy;

    /**
     * 是否异常签收
     */
    private Boolean isException;

    /**
     * 签收备注
     */
    private String signRemark;

    /**
     * 签收时间
     */
    private LocalDateTime signedAt;
}
```

---

#### 4.2.5 InventoryUpdatedEvent（库存变更事件）

**Topic**: `{env}_inventory_updated`

**生产者**: wms-svc

**消费者**: order-svc, report-svc

**事件结构**：

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryUpdatedEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 变动类型（1-入库 2-出库 3-预留 4-释放 5-冻结 6-解冻 7-调整）
     */
    private Integer changeType;

    /**
     * 变动数量（正数增加，负数减少）
     */
    private BigDecimal changeQty;

    /**
     * 变动前数量
     */
    private BigDecimal beforeQty;

    /**
     * 变动后数量
     */
    private BigDecimal afterQty;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 来源单据ID
     */
    private Long sourceId;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;
}
```

---

## 5. 接口调用示例

### 5.1 订单确认时预留库存

```java
// order-svc 调用 wms-svc
@Service
public class OrderConfirmService {

    @Autowired
    private WmsInternalClient wmsInternalClient;

    public void confirmOrder(SalesOrderEntity order) {
        // 构建预留请求
        InventoryReserveRequestDTO request = InventoryReserveRequestDTO.builder()
            .orderId(order.getId())
            .orderNo(order.getOrderNo())
            .warehouseId(order.getWarehouseId())
            .items(order.getItems().stream()
                .map(item -> InventoryReserveItemDTO.builder()
                    .skuId(item.getSkuId())
                    .quantity(item.getQuantity())
                    .build())
                .collect(Collectors.toList()))
            .reserveType(1)
            .expireAt(LocalDateTime.now().plusDays(1))
            .build();

        // 调用预留接口
        Result<InventoryReserveResultDTO> result = wmsInternalClient.reserveInventory(request);
        
        if (!result.isSuccess() || !result.getData().getSuccess()) {
            throw new BusinessException(400101, "库存不足，无法确认订单");
        }

        // 保存预留ID
        order.setReserveId(result.getData().getReserveId());
    }
}
```

### 5.2 订单发货时扣减库存

```java
// wms-svc 内部处理
@Service
public class OutboundShipService {

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private OrderInternalClient orderInternalClient;

    public void shipOutbound(OutboundEntity outbound) {
        // 构建扣减请求
        InventoryDeductRequestDTO request = InventoryDeductRequestDTO.builder()
            .orderId(outbound.getOrderId())
            .orderNo(outbound.getOrderNo())
            .warehouseId(outbound.getWarehouseId())
            .reserveId(outbound.getReserveId())
            .items(outbound.getItems().stream()
                .map(item -> InventoryDeductItemDTO.builder()
                    .skuId(item.getSkuId())
                    .quantity(item.getShippedQty())
                    .batchNo(item.getBatchNo())
                    .build())
                .collect(Collectors.toList()))
            .build();

        // 扣减库存
        inventoryService.deductInventory(request);

        // 更新订单状态
        OrderStatusUpdateDTO statusUpdate = new OrderStatusUpdateDTO();
        statusUpdate.setStatus(OrderStatus.SHIPPED.getCode());
        orderInternalClient.updateOrderStatus(outbound.getOrderId(), statusUpdate);

        // 发送发货事件
        sendOrderShippedEvent(outbound);
    }
}
```

---

## 6. 接口清单汇总

### 6.1 wms-svc 提供的接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | /wms/internal/v1/inventory | 查询库存 |
| 2 | POST | /wms/internal/v1/inventory/batch | 批量查询库存 |
| 3 | POST | /wms/internal/v1/inventory/reserve | 预留库存 |
| 4 | DELETE | /wms/internal/v1/inventory/reserve/{id} | 释放预留 |
| 5 | POST | /wms/internal/v1/inventory/deduct | 扣减库存 |
| 6 | GET | /wms/internal/v1/deliveries/{id} | 查询配送单 |

### 6.2 wms-svc 调用的接口

| 服务 | 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|------|
| basics-svc | 1 | GET | /basics/internal/v1/skus/{id} | 查询SKU |
| basics-svc | 2 | POST | /basics/internal/v1/skus/batch | 批量查询SKU |
| basics-svc | 3 | GET | /basics/internal/v1/warehouses/{id} | 查询仓库 |
| basics-svc | 4 | GET | /basics/internal/v1/suppliers/{id} | 查询供应商 |
| basics-svc | 5 | GET | /basics/internal/v1/vehicles/{id} | 查询车辆 |
| order-svc | 6 | GET | /order/internal/v1/sales-orders/{id} | 查询订单 |
| order-svc | 7 | GET | /order/internal/v1/sales-orders/{id}/items | 查询订单明细 |
| order-svc | 8 | PUT | /order/internal/v1/sales-orders/{id}/status | 更新订单状态 |
| order-svc | 9 | GET | /order/internal/v1/purchase-orders/{id} | 查询采购订单 |
| order-svc | 10 | PUT | /order/internal/v1/purchase-orders/{id}/inbound-status | 更新采购订单入库状态 |
| finance-svc | 11 | POST | /finance/internal/v1/vouchers/outbound | 创建出库凭证 |
| finance-svc | 12 | POST | /finance/internal/v1/vouchers/inbound | 创建入库凭证 |
| finance-svc | 13 | PUT | /finance/internal/v1/inventory-cost | 更新库存成本 |

### 6.3 消息事件汇总

| Topic | 生产者 | 消费者 | 说明 |
|-------|--------|--------|------|
| `{env}_order_confirmed` | order-svc | wms-svc | 订单确认，预留库存 |
| `{env}_order_cancelled` | order-svc | wms-svc | 订单取消，释放库存 |
| `{env}_inbound_completed` | wms-svc | order-svc, finance-svc | 入库完成 |
| `{env}_outbound_completed` | wms-svc | order-svc, finance-svc | 出库完成 |
| `{env}_order_shipped` | wms-svc | order-svc, crm-svc | 订单发货 |
| `{env}_order_delivered` | wms-svc | order-svc, finance-svc, crm-svc | 订单签收 |
| `{env}_inventory_updated` | wms-svc | order-svc, report-svc | 库存变更 |

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
