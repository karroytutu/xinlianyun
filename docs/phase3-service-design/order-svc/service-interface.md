# order-svc 服务间调用接口

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统订单管理模块

---

## 1. 服务调用关系

### 1.1 order-svc 提供的接口

order-svc 作为订单管理核心服务，为其他服务提供订单查询和状态更新能力。

```
┌─────────────────────────────────────────────────────────────────┐
│                         order-svc                                │
│                                                                  │
│  提供的 Feign Client 接口：                                      │
│  ├── SalesOrderClient       销售订单查询与状态更新               │
│  ├── PurchaseOrderClient    采购订单查询与入库更新               │
│  └── ReturnOrderClient      退货订单查询与状态更新               │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
        │
        │ 被调用方
        ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│   wms-svc     │  │  finance-svc  │  │    crm-svc    │
│ 订单详情查询  │  │ 订单详情查询  │  │ 客户订单查询  │
│ 订单状态更新  │  │ 支付状态更新  │  │               │
└───────────────┘  └───────────────┘  └───────────────┘
        │                  │                  │
        ▼                  ▼                  ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│ marketing-svc │  │  report-svc   │  │   其他服务    │
│  订单数据同步 │  │  订单统计报表 │  │               │
└───────────────┘  └───────────────┘  └───────────────┘
```

### 1.2 order-svc 调用的接口

order-svc 在业务处理过程中需要调用多个其他服务。

| 接口 | 提供方 | 用途 |
|------|--------|------|
| /crm/internal/v1/customers/{id} | crm-svc | 查询客户信息 |
| /crm/internal/v1/customers/{id}/credit | crm-svc | 查询客户信用额度 |
| /crm/internal/v1/customers/{id}/credit/deduct | crm-svc | 扣减客户信用额度 |
| /crm/internal/v1/customers/{id}/credit/release | crm-svc | 释放客户信用额度 |
| /basics/internal/skus/batch | basics-svc | 批量查询SKU信息 |
| /basics/internal/warehouses/{id} | basics-svc | 查询仓库信息 |
| /wms/internal/v1/inventory/reserve | wms-svc | 预留库存 |
| /wms/internal/v1/inventory/reserve/{orderId} | wms-svc | 释放库存预留 |
| /marketing/internal/v1/promotions/apply | marketing-svc | 应用促销规则 |
| /system/internal/users/{id} | system-svc | 查询用户信息 |

---

## 2. Feign Client 接口定义

### 2.1 SalesOrderClient

**销售订单查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.order.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 销售订单 Feign Client
 */
@FeignClient(name = "order-svc", contextId = "salesOrderClient")
public interface SalesOrderClient {

    /**
     * 根据ID查询销售订单
     *
     * @param id 订单ID
     * @return 订单信息
     */
    @GetMapping("/order/internal/v1/sales-orders/{id}")
    Result<SalesOrderDTO> getSalesOrderById(@PathVariable("id") Long id);

    /**
     * 批量查询销售订单
     *
     * @param ids 订单ID列表
     * @return 订单列表
     */
    @PostMapping("/order/internal/v1/sales-orders/batch")
    Result<List<SalesOrderDTO>> batchGetSalesOrders(@RequestBody List<Long> ids);

    /**
     * 更新订单状态
     *
     * @param id  订单ID
     * @param dto 状态更新请求
     * @return 更新结果
     */
    @PutMapping("/order/internal/v1/sales-orders/{id}/status")
    Result<Void> updateOrderStatus(
            @PathVariable("id") Long id,
            @RequestBody OrderStatusUpdateDTO dto
    );

    /**
     * 更新配送状态
     *
     * @param id  订单ID
     * @param dto 配送状态更新请求
     * @return 更新结果
     */
    @PutMapping("/order/internal/v1/sales-orders/{id}/delivery-status")
    Result<Void> updateDeliveryStatus(
            @PathVariable("id") Long id,
            @RequestBody DeliveryStatusUpdateDTO dto
    );

    /**
     * 更新支付信息
     *
     * @param id  订单ID
     * @param dto 支付信息更新请求
     * @return 更新结果
     */
    @PutMapping("/order/internal/v1/sales-orders/{id}/payment")
    Result<Void> updatePaymentInfo(
            @PathVariable("id") Long id,
            @RequestBody PaymentInfoUpdateDTO dto
    );

    /**
     * 根据客户ID查询订单列表
     *
     * @param customerId 客户ID
     * @return 订单列表
     */
    @GetMapping("/order/internal/v1/sales-orders/by-customer/{customerId}")
    Result<List<SalesOrderDTO>> getOrdersByCustomerId(
            @PathVariable("customerId") Long customerId
    );
}
```

---

### 2.2 PurchaseOrderClient

**采购订单查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.order.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 采购订单 Feign Client
 */
@FeignClient(name = "order-svc", contextId = "purchaseOrderClient")
public interface PurchaseOrderClient {

    /**
     * 根据ID查询采购订单
     *
     * @param id 采购订单ID
     * @return 采购订单信息
     */
    @GetMapping("/order/internal/v1/purchase-orders/{id}")
    Result<PurchaseOrderDTO> getPurchaseOrderById(@PathVariable("id") Long id);

    /**
     * 更新采购入库信息
     *
     * @param id  采购订单ID
     * @param dto 入库信息
     * @return 更新结果
     */
    @PutMapping("/order/internal/v1/purchase-orders/{id}/receive")
    Result<Void> updateReceiveInfo(
            @PathVariable("id") Long id,
            @RequestBody PurchaseReceiveDTO dto
    );
}
```

---

### 2.3 ReturnOrderClient

**退货订单查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.order.ReturnOrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 退货订单 Feign Client
 */
@FeignClient(name = "order-svc", contextId = "returnOrderClient")
public interface ReturnOrderClient {

    /**
     * 根据ID查询退货订单
     *
     * @param id 退货订单ID
     * @return 退货订单信息
     */
    @GetMapping("/order/internal/v1/returns/{id}")
    Result<ReturnOrderDTO> getReturnOrderById(@PathVariable("id") Long id);

    /**
     * 更新退货入库信息
     *
     * @param id  退货订单ID
     * @param dto 入库信息
     * @return 更新结果
     */
    @PutMapping("/order/internal/v1/returns/{id}/receive")
    Result<Void> updateReceiveInfo(
            @PathVariable("id") Long id,
            @RequestBody ReturnReceiveDTO dto
    );
}
```

---

## 3. order-svc 调用的接口

### 3.1 CrmInternalClient

**客户信息查询客户端（order-svc 调用 crm-svc）**

```java
package com.fmc.erp.order.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.crm.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * CRM服务内部接口客户端
 */
@FeignClient(name = "crm-svc", contextId = "crmInternalClient")
public interface CrmInternalClient {

    /**
     * 根据ID查询客户信息
     */
    @GetMapping("/crm/internal/v1/customers/{id}")
    Result<CustomerDTO> getCustomerById(@PathVariable("id") Long id);

    /**
     * 查询客户信用额度
     */
    @GetMapping("/crm/internal/v1/customers/{id}/credit")
    Result<CustomerCreditDTO> getCustomerCredit(@PathVariable("id") Long id);

    /**
     * 扣减客户信用额度
     */
    @PostMapping("/crm/internal/v1/customers/{id}/credit/deduct")
    Result<Void> deductCredit(
            @PathVariable("id") Long id,
            @RequestBody CreditDeductDTO dto
    );

    /**
     * 释放客户信用额度
     */
    @PostMapping("/crm/internal/v1/customers/{id}/credit/release")
    Result<Void> releaseCredit(
            @PathVariable("id") Long id,
            @RequestBody CreditReleaseDTO dto
    );
}
```

---

### 3.2 BasicsInternalClient

**基础资料查询客户端（order-svc 调用 basics-svc）**

```java
package com.fmc.erp.order.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 基础资料服务内部接口客户端
 */
@FeignClient(name = "basics-svc", contextId = "basicsInternalClient")
public interface BasicsInternalClient {

    /**
     * 批量查询SKU信息
     */
    @PostMapping("/basics/internal/skus/batch")
    Result<List<ProductSkuDTO>> batchGetSkus(@RequestBody List<Long> ids);

    /**
     * 查询仓库信息
     */
    @GetMapping("/basics/internal/warehouses/{id}")
    Result<WarehouseDTO> getWarehouseById(@PathVariable("id") Long id);

    /**
     * 查询供应商信息
     */
    @GetMapping("/basics/internal/suppliers/{id}")
    Result<SupplierDTO> getSupplierById(@PathVariable("id") Long id);
}
```

---

### 3.3 WmsInternalClient

**仓储服务接口客户端（order-svc 调用 wms-svc）**

```java
package com.fmc.erp.order.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.wms.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 仓储服务内部接口客户端
 */
@FeignClient(name = "wms-svc", contextId = "wmsInternalClient")
public interface WmsInternalClient {

    /**
     * 预留库存
     */
    @PostMapping("/wms/internal/v1/inventory/reserve")
    Result<InventoryReserveResultDTO> reserveInventory(
            @RequestBody InventoryReserveDTO dto
    );

    /**
     * 释放库存预留
     */
    @DeleteMapping("/wms/internal/v1/inventory/reserve/{orderId}")
    Result<Void> releaseInventoryByOrder(@PathVariable("orderId") Long orderId);

    /**
     * 查询库存可用量
     */
    @GetMapping("/wms/internal/v1/inventory/available")
    Result<InventoryAvailableDTO> getAvailableInventory(
            @RequestParam("skuId") Long skuId,
            @RequestParam("warehouseId") Long warehouseId
    );
}
```

---

### 3.4 MarketingInternalClient

**营销服务接口客户端（order-svc 调用 marketing-svc）**

```java
package com.fmc.erp.order.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.marketing.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 营销服务内部接口客户端
 */
@FeignClient(name = "marketing-svc", contextId = "marketingInternalClient")
public interface MarketingInternalClient {

    /**
     * 应用促销规则
     */
    @PostMapping("/marketing/internal/v1/promotions/apply")
    Result<PromotionResultDTO> applyPromotion(@RequestBody PromotionApplyDTO dto);

    /**
     * 使用优惠券
     */
    @PostMapping("/marketing/internal/v1/coupons/use")
    Result<CouponUseResultDTO> useCoupon(@RequestBody CouponUseDTO dto);

    /**
     * 退还优惠券
     */
    @PostMapping("/marketing/internal/v1/coupons/refund")
    Result<Void> refundCoupon(@RequestBody CouponRefundDTO dto);
}
```

---

## 4. DTO 数据传输对象

### 4.1 SalesOrderDTO

**销售订单传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售订单DTO
 */
@Data
public class SalesOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单ID */
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 销售员ID */
    private Long salespersonId;

    /** 销售员姓名 */
    private String salespersonName;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 订单状态：1-草稿 2-已提交 3-已确认 4-仓库处理中 5-已发货 6-已送达 7-已完成 8-已取消 */
    private Integer orderStatus;

    /** 订单状态名称 */
    private String orderStatusName;

    /** 支付状态：1-未支付 2-部分支付 3-已支付 4-已退款 */
    private Integer paymentStatus;

    /** 支付状态名称 */
    private String paymentStatusName;

    /** 配送状态：1-待配送 2-配送中 3-已送达 */
    private Integer deliveryStatus;

    /** 配送状态名称 */
    private String deliveryStatusName;

    /** 明细数量 */
    private Integer itemCount;

    /** 总数量 */
    private BigDecimal totalQuantity;

    /** 订单金额 */
    private BigDecimal orderAmount;

    /** 折扣金额 */
    private BigDecimal discountAmount;

    /** 实际金额 */
    private BigDecimal actualAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 应收金额 */
    private BigDecimal receivableAmount;

    /** 收货人姓名 */
    private String receiverName;

    /** 收货人电话 */
    private String receiverPhone;

    /** 收货地址 */
    private String receiverAddress;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 预计送达日期 */
    private LocalDate expectedDeliveryDate;

    /** 实际送达时间 */
    private LocalDateTime actualDeliveryTime;

    /** 审批状态：1-无需审批 2-待审批 3-已通过 4-已拒绝 */
    private Integer approvalStatus;

    /** 订单来源：1-PC端 2-小程序 3-APP */
    private Integer source;

    /** 订单来源名称 */
    private String sourceName;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 订单明细列表 */
    private List<SalesOrderItemDTO> items;
}
```

---

### 4.2 SalesOrderItemDTO

**销售订单明细传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 销售订单明细DTO
 */
@Data
public class SalesOrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;

    /** 行号 */
    private Integer itemNo;

    /** 商品ID */
    private Long productId;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** SKU ID */
    private Long skuId;

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 规格 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 条形码 */
    private String barcode;

    /** 数量 */
    private BigDecimal quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 最低价 */
    private BigDecimal minPrice;

    /** 折扣率 */
    private BigDecimal discountRate;

    /** 折扣金额 */
    private BigDecimal discountAmount;

    /** 金额 */
    private BigDecimal amount;

    /** 已发货数量 */
    private BigDecimal deliveredQuantity;

    /** 已退货数量 */
    private BigDecimal returnedQuantity;

    /** 是否赠品：0-否 1-是 */
    private Integer isGift;
}
```

---

### 4.3 OrderStatusUpdateDTO

**订单状态更新传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;

/**
 * 订单状态更新DTO
 */
@Data
public class OrderStatusUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 订单状态 */
    private Integer orderStatus;

    /** 备注 */
    private String remark;
}
```

---

### 4.4 DeliveryStatusUpdateDTO

**配送状态更新传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 配送状态更新DTO
 */
@Data
public class DeliveryStatusUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 配送状态 */
    private Integer deliveryStatus;

    /** 实际送达时间 */
    private LocalDateTime actualDeliveryTime;

    /** 备注 */
    private String remark;
}
```

---

### 4.5 PaymentInfoUpdateDTO

**支付信息更新传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 支付信息更新DTO
 */
@Data
public class PaymentInfoUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 支付状态 */
    private Integer paymentStatus;

    /** 备注 */
    private String remark;
}
```

---

### 4.6 PurchaseOrderDTO

**采购订单传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 采购订单DTO
 */
@Data
public class PurchaseOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 采购订单ID */
    private Long id;

    /** 采购单号 */
    private String orderNo;

    /** 供应商ID */
    private Long supplierId;

    /** 供应商名称 */
    private String supplierName;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 采购员ID */
    private Long buyerId;

    /** 采购员姓名 */
    private String buyerName;

    /** 订单日期 */
    private LocalDate orderDate;

    /** 预计到货日期 */
    private LocalDate expectedArrivalDate;

    /** 订单状态：1-草稿 2-已提交 3-已确认 4-部分入库 5-已完成 6-已取消 */
    private Integer orderStatus;

    /** 订单状态名称 */
    private String orderStatusName;

    /** 支付状态：1-未支付 2-部分支付 3-已支付 */
    private Integer paymentStatus;

    /** 支付状态名称 */
    private String paymentStatusName;

    /** 明细数量 */
    private Integer itemCount;

    /** 总数量 */
    private BigDecimal totalQuantity;

    /** 订单金额 */
    private BigDecimal orderAmount;

    /** 税额 */
    private BigDecimal taxAmount;

    /** 实际金额 */
    private BigDecimal actualAmount;

    /** 已付金额 */
    private BigDecimal paidAmount;

    /** 应付金额 */
    private BigDecimal payableAmount;

    /** 已入库数量 */
    private BigDecimal receivedQuantity;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 采购明细列表 */
    private List<PurchaseOrderItemDTO> items;
}
```

---

### 4.7 PurchaseOrderItemDTO

**采购订单明细传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 采购订单明细DTO
 */
@Data
public class PurchaseOrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long id;

    /** 采购订单ID */
    private Long orderId;

    /** 采购单号 */
    private String orderNo;

    /** 行号 */
    private Integer itemNo;

    /** 商品ID */
    private Long productId;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** SKU ID */
    private Long skuId;

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 规格 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 数量 */
    private BigDecimal quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 金额 */
    private BigDecimal amount;

    /** 税率 */
    private BigDecimal taxRate;

    /** 税额 */
    private BigDecimal taxAmount;

    /** 已入库数量 */
    private BigDecimal receivedQuantity;
}
```

---

### 4.8 ReturnOrderDTO

**退货订单传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 退货订单DTO
 */
@Data
public class ReturnOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 退货订单ID */
    private Long id;

    /** 退货单号 */
    private String returnNo;

    /** 退货类型：1-退货 2-换货 */
    private Integer returnType;

    /** 退货类型名称 */
    private String returnTypeName;

    /** 原订单ID */
    private Long originalOrderId;

    /** 原订单号 */
    private String originalOrderNo;

    /** 客户ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 仓库ID */
    private Long warehouseId;

    /** 仓库名称 */
    private String warehouseName;

    /** 退货状态：1-待审核 2-审核通过 3-审核拒绝 4-待收货 5-已入库 6-已完成 */
    private Integer returnStatus;

    /** 退货状态名称 */
    private String returnStatusName;

    /** 退货原因 */
    private String returnReason;

    /** 退货金额 */
    private BigDecimal returnAmount;

    /** 退款金额 */
    private BigDecimal refundAmount;

    /** 退款状态：1-未退款 2-已退款 */
    private Integer refundStatus;

    /** 申请时间 */
    private LocalDateTime applyTime;

    /** 审核时间 */
    private LocalDateTime approvalTime;

    /** 入库时间 */
    private LocalDateTime receiveTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 备注 */
    private String remark;

    /** 退货明细列表 */
    private List<ReturnOrderItemDTO> items;
}
```

---

### 4.9 ReturnOrderItemDTO

**退货订单明细传输对象**

```java
package com.fmc.erp.common.dto.order;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 退货订单明细DTO
 */
@Data
public class ReturnOrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long id;

    /** 退货订单ID */
    private Long returnOrderId;

    /** 退货单号 */
    private String returnNo;

    /** 原订单明细ID */
    private Long originalOrderItemId;

    /** SKU ID */
    private Long skuId;

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 规格 */
    private String spec;

    /** 单位 */
    private String unit;

    /** 退货数量 */
    private BigDecimal quantity;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 金额 */
    private BigDecimal amount;

    /** 入库数量 */
    private BigDecimal receivedQuantity;
}
```

---

### 4.10 CreditDeductDTO

**信用额度扣减传输对象**

```java
package com.fmc.erp.common.dto.crm;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用额度扣减DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditDeductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 扣减金额 */
    private BigDecimal amount;

    /** 关联订单ID */
    private Long orderId;

    /** 关联订单号 */
    private String orderNo;

    /** 扣减原因 */
    private String reason;
}
```

---

### 4.11 CreditReleaseDTO

**信用额度释放传输对象**

```java
package com.fmc.erp.common.dto.crm;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用额度释放DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreditReleaseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 释放金额 */
    private BigDecimal amount;

    /** 关联订单ID */
    private Long orderId;

    /** 关联订单号 */
    private String orderNo;

    /** 释放原因 */
    private String reason;
}
```

---

### 4.12 InventoryReserveDTO

**库存预留传输对象**

```java
package com.fmc.erp.common.dto.wms;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存预留DTO
 */
@Data
public class InventoryReserveDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** SKU ID */
    private Long skuId;

    /** 仓库ID */
    private Long warehouseId;

    /** 预留数量 */
    private BigDecimal quantity;

    /** 订单ID */
    private Long orderId;

    /** 订单号 */
    private String orderNo;
}
```

---

## 5. 内部接口实现

### 5.1 OrderInternalController

**订单内部接口控制器**

```java
package com.fmc.erp.order.controller;

import com.fmc.erp.common.client.*;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.order.*;
import com.fmc.erp.order.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单内部接口控制器（供其他服务调用）
 */
@RestController
@RequestMapping("/order/internal/v1")
public class OrderInternalController implements
        SalesOrderClient, PurchaseOrderClient, ReturnOrderClient {

    @Autowired
    private ISalesOrderService salesOrderService;

    @Autowired
    private IPurchaseOrderService purchaseOrderService;

    @Autowired
    private IReturnOrderService returnOrderService;

    // ==================== 销售订单接口 ====================

    @Override
    @GetMapping("/sales-orders/{id}")
    public Result<SalesOrderDTO> getSalesOrderById(@PathVariable Long id) {
        SalesOrderDTO dto = salesOrderService.getSalesOrderDTOById(id);
        return Result.success(dto);
    }

    @Override
    @PostMapping("/sales-orders/batch")
    public Result<List<SalesOrderDTO>> batchGetSalesOrders(@RequestBody List<Long> ids) {
        List<SalesOrderDTO> list = salesOrderService.batchGetSalesOrderDTO(ids);
        return Result.success(list);
    }

    @Override
    @PutMapping("/sales-orders/{id}/status")
    public Result<Void> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody OrderStatusUpdateDTO dto) {
        salesOrderService.updateOrderStatus(id, dto);
        return Result.success();
    }

    @Override
    @PutMapping("/sales-orders/{id}/delivery-status")
    public Result<Void> updateDeliveryStatus(
            @PathVariable Long id,
            @RequestBody DeliveryStatusUpdateDTO dto) {
        salesOrderService.updateDeliveryStatus(id, dto);
        return Result.success();
    }

    @Override
    @PutMapping("/sales-orders/{id}/payment")
    public Result<Void> updatePaymentInfo(
            @PathVariable Long id,
            @RequestBody PaymentInfoUpdateDTO dto) {
        salesOrderService.updatePaymentInfo(id, dto);
        return Result.success();
    }

    @Override
    @GetMapping("/sales-orders/by-customer/{customerId}")
    public Result<List<SalesOrderDTO>> getOrdersByCustomerId(
            @PathVariable Long customerId) {
        List<SalesOrderDTO> list = salesOrderService.getOrdersByCustomerId(customerId);
        return Result.success(list);
    }

    // ==================== 采购订单接口 ====================

    @Override
    @GetMapping("/purchase-orders/{id}")
    public Result<PurchaseOrderDTO> getPurchaseOrderById(@PathVariable Long id) {
        PurchaseOrderDTO dto = purchaseOrderService.getPurchaseOrderDTOById(id);
        return Result.success(dto);
    }

    @Override
    @PutMapping("/purchase-orders/{id}/receive")
    public Result<Void> updateReceiveInfo(
            @PathVariable Long id,
            @RequestBody PurchaseReceiveDTO dto) {
        purchaseOrderService.updateReceiveInfo(id, dto);
        return Result.success();
    }

    // ==================== 退货订单接口 ====================

    @Override
    @GetMapping("/returns/{id}")
    public Result<ReturnOrderDTO> getReturnOrderById(@PathVariable Long id) {
        ReturnOrderDTO dto = returnOrderService.getReturnOrderDTOById(id);
        return Result.success(dto);
    }

    @Override
    @PutMapping("/returns/{id}/receive")
    public Result<Void> updateReceiveInfo(
            @PathVariable Long id,
            @RequestBody ReturnReceiveDTO dto) {
        returnOrderService.updateReceiveInfo(id, dto);
        return Result.success();
    }
}
```

---

## 6. 服务间调用示例

### 6.1 order-svc 调用 crm-svc

**创建订单时查询客户信息**

```java
@Service
public class SalesOrderServiceImpl implements ISalesOrderService {

    @Autowired
    private CrmInternalClient crmClient;

    /**
     * 校验客户并获取信息
     */
    public CustomerDTO validateCustomer(Long customerId) {
        Result<CustomerDTO> result = crmClient.getCustomerById(customerId);
        if (result.getData() == null) {
            throw new BusinessException(250102, "客户不存在");
        }

        CustomerDTO customer = result.getData();
        if (customer.getStatus() != CustomerStatus.FORMAL.getCode()) {
            throw new BusinessException(250103, "客户状态不允许下单");
        }

        return customer;
    }

    /**
     * 校验信用额度
     */
    public void validateCredit(Long customerId, BigDecimal orderAmount) {
        Result<CustomerCreditDTO> result = crmClient.getCustomerCredit(customerId);
        CustomerCreditDTO credit = result.getData();

        if (credit.getAvailableCredit().compareTo(orderAmount) < 0) {
            throw new BusinessException(300105,
                String.format("信用额度不足，可用: %s，需要: %s",
                    credit.getAvailableCredit(), orderAmount));
        }
    }

    /**
     * 扣减信用额度
     */
    public void deductCredit(Long customerId, BigDecimal amount, Long orderId, String orderNo) {
        CreditDeductDTO dto = new CreditDeductDTO(amount, orderId, orderNo, "订单创建占用");
        crmClient.deductCredit(customerId, dto);
    }

    /**
     * 释放信用额度
     */
    public void releaseCredit(Long customerId, BigDecimal amount, Long orderId, String orderNo) {
        CreditReleaseDTO dto = new CreditReleaseDTO(amount, orderId, orderNo, "订单取消释放");
        crmClient.releaseCredit(customerId, dto);
    }
}
```

---

### 6.2 order-svc 调用 wms-svc

**确认订单时预留库存**

```java
@Service
public class SalesOrderServiceImpl implements ISalesOrderService {

    @Autowired
    private WmsInternalClient wmsClient;

    /**
     * 预留库存
     */
    public void reserveInventory(SalesOrderEntity order, List<SalesOrderItemEntity> items) {
        for (SalesOrderItemEntity item : items) {
            InventoryReserveDTO dto = new InventoryReserveDTO();
            dto.setSkuId(item.getSkuId());
            dto.setWarehouseId(order.getWarehouseId());
            dto.setQuantity(item.getQuantity());
            dto.setOrderId(order.getId());
            dto.setOrderNo(order.getOrderNo());

            Result<InventoryReserveResultDTO> result = wmsClient.reserveInventory(dto);
            if (!result.isSuccess()) {
                throw new BusinessException(300106, "库存不足: " + item.getSkuName());
            }
        }
    }

    /**
     * 释放库存预留
     */
    public void releaseInventory(Long orderId) {
        wmsClient.releaseInventoryByOrder(orderId);
    }
}
```

---

### 6.3 wms-svc 调用 order-svc

**发货后更新订单状态**

```java
@Service
public class OutboundServiceImpl implements IOutboundService {

    @Autowired
    private SalesOrderClient salesOrderClient;

    /**
     * 出库后通知订单服务
     */
    public void notifyOrderShipped(Long orderId) {
        OrderStatusUpdateDTO dto = new OrderStatusUpdateDTO();
        dto.setOrderStatus(OrderStatus.SHIPPED.getCode());
        dto.setRemark("仓库已发货");

        salesOrderClient.updateOrderStatus(orderId, dto);
    }

    /**
     * 签收后更新订单状态
     */
    public void notifyOrderDelivered(Long orderId, LocalDateTime deliveryTime) {
        DeliveryStatusUpdateDTO dto = new DeliveryStatusUpdateDTO();
        dto.setDeliveryStatus(DeliveryStatus.DELIVERED.getCode());
        dto.setActualDeliveryTime(deliveryTime);
        dto.setRemark("客户已签收");

        salesOrderClient.updateDeliveryStatus(orderId, dto);
    }
}
```

---

### 6.4 finance-svc 调用 order-svc

**支付后更新订单支付信息**

```java
@Service
public class PaymentServiceImpl implements IPaymentService {

    @Autowired
    private SalesOrderClient salesOrderClient;

    /**
     * 支付成功后更新订单
     */
    public void updateOrderPayment(Long orderId, BigDecimal paidAmount, Integer paymentStatus) {
        PaymentInfoUpdateDTO dto = new PaymentInfoUpdateDTO();
        dto.setPaidAmount(paidAmount);
        dto.setPaymentStatus(paymentStatus);
        dto.setRemark("支付成功");

        salesOrderClient.updatePaymentInfo(orderId, dto);
    }
}
```

---

## 7. 分布式事务场景

### 7.1 事务场景说明

| 场景 | 涉及服务 | 事务模式 | 说明 |
|------|----------|----------|------|
| 订单确认 + 库存预留 | order-svc + wms-svc | Seata AT模式 | 强一致性要求 |
| 订单取消 + 释放库存 + 释放额度 | order-svc + wms-svc + crm-svc | Seata AT模式 | 强一致性要求 |
| 订单创建 + 扣减额度 | order-svc + crm-svc | Seata AT模式 | 强一致性要求 |
| 订单状态变更通知 | order-svc → 其他服务 | 消息队列 | 最终一致性 |

### 7.2 Seata 分布式事务示例

**订单确认事务**

```java
@Service
public class SalesOrderServiceImpl implements ISalesOrderService {

    @Autowired
    private WmsInternalClient wmsClient;

    @GlobalTransactional(name = "confirm-order", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long orderId) {
        // 1. 查询订单
        SalesOrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(300101, "订单不存在");
        }

        // 2. 校验状态
        if (order.getOrderStatus() != OrderStatus.SUBMITTED.getCode()) {
            throw new BusinessException(300102, "订单状态不允许确认");
        }

        // 3. 预留库存（远程调用，参与分布式事务）
        List<SalesOrderItemEntity> items = orderItemMapper.selectByOrderId(orderId);
        for (SalesOrderItemEntity item : items) {
            InventoryReserveDTO dto = new InventoryReserveDTO();
            dto.setSkuId(item.getSkuId());
            dto.setWarehouseId(order.getWarehouseId());
            dto.setQuantity(item.getQuantity());
            dto.setOrderId(orderId);
            dto.setOrderNo(order.getOrderNo());

            Result<InventoryReserveResultDTO> result = wmsClient.reserveInventory(dto);
            if (!result.isSuccess()) {
                throw new BusinessException(300106, "库存不足");
            }
        }

        // 4. 更新订单状态
        order.setOrderStatus(OrderStatus.CONFIRMED.getCode());
        orderMapper.updateById(order);

        // 5. 发送确认消息
        sendOrderConfirmedMessage(order);
    }
}
```

### 7.3 消息队列最终一致性示例

**订单状态变更通知**

```java
@Service
public class OrderMessageService {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Value("${erp.rocketmq.topics.order-created}")
    private String orderCreatedTopic;

    @Value("${erp.rocketmq.topics.order-cancelled}")
    private String orderCancelledTopic;

    /**
     * 发送订单创建消息
     */
    public void sendOrderCreatedMessage(SalesOrderEntity order) {
        OrderCreatedMessage message = new OrderCreatedMessage();
        message.setOrderId(order.getId());
        message.setOrderNo(order.getOrderNo());
        message.setCustomerId(order.getCustomerId());
        message.setWarehouseId(order.getWarehouseId());
        message.setOrderAmount(order.getActualAmount());
        message.setCreatedAt(LocalDateTime.now());

        rocketMQTemplate.asyncSend(orderCreatedTopic, message, new SendCallback() {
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

    /**
     * 发送订单取消消息
     */
    public void sendOrderCancelledMessage(SalesOrderEntity order) {
        OrderCancelledMessage message = new OrderCancelledMessage();
        message.setOrderId(order.getId());
        message.setOrderNo(order.getOrderNo());
        message.setCustomerId(order.getCustomerId());
        message.setCancelledAt(LocalDateTime.now());

        rocketMQTemplate.asyncSend(orderCancelledTopic, message, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("订单取消消息发送成功: {}", sendResult.getMsgId());
            }

            @Override
            public void onException(Throwable e) {
                log.error("订单取消消息发送失败", e);
            }
        });
    }
}
```

---

## 8. 接口对照表

### 8.1 order-svc 提供的接口

| 接口路径 | HTTP方法 | 说明 | 调用方 |
|----------|----------|------|--------|
| /order/internal/v1/sales-orders/{id} | GET | 查询销售订单 | wms, finance, crm, report |
| /order/internal/v1/sales-orders/batch | POST | 批量查询销售订单 | report |
| /order/internal/v1/sales-orders/{id}/status | PUT | 更新订单状态 | wms |
| /order/internal/v1/sales-orders/{id}/delivery-status | PUT | 更新配送状态 | wms |
| /order/internal/v1/sales-orders/{id}/payment | PUT | 更新支付信息 | finance |
| /order/internal/v1/sales-orders/by-customer/{customerId} | GET | 查询客户订单 | crm |
| /order/internal/v1/purchase-orders/{id} | GET | 查询采购订单 | wms, finance |
| /order/internal/v1/purchase-orders/{id}/receive | PUT | 更新采购入库信息 | wms |
| /order/internal/v1/returns/{id} | GET | 查询退货订单 | wms, finance |
| /order/internal/v1/returns/{id}/receive | PUT | 更新退货入库信息 | wms |

### 8.2 order-svc 调用的接口

| 接口路径 | HTTP方法 | 提供方 | 说明 |
|----------|----------|--------|------|
| /crm/internal/v1/customers/{id} | GET | crm-svc | 查询客户信息 |
| /crm/internal/v1/customers/{id}/credit | GET | crm-svc | 查询客户信用额度 |
| /crm/internal/v1/customers/{id}/credit/deduct | POST | crm-svc | 扣减信用额度 |
| /crm/internal/v1/customers/{id}/credit/release | POST | crm-svc | 释放信用额度 |
| /basics/internal/skus/batch | POST | basics-svc | 批量查询SKU |
| /basics/internal/warehouses/{id} | GET | basics-svc | 查询仓库信息 |
| /basics/internal/suppliers/{id} | GET | basics-svc | 查询供应商信息 |
| /wms/internal/v1/inventory/reserve | POST | wms-svc | 预留库存 |
| /wms/internal/v1/inventory/reserve/{orderId} | DELETE | wms-svc | 释放库存预留 |
| /marketing/internal/v1/promotions/apply | POST | marketing-svc | 应用促销规则 |
| /system/internal/users/{id} | GET | system-svc | 查询用户信息 |

---

## 9. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [API接口规范](./api-spec.md)
- [业务逻辑设计](./business-logic.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
