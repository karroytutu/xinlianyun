# 快消品供应链ERP系统服务间接口契约

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统微服务开发

---

## 1. 文档说明

### 1.1 文档目的

本文档定义快消品供应链ERP系统中各微服务之间的接口契约，包括：
- Feign Client 内部接口定义
- 公共 DTO 数据传输对象
- 分布式事务场景说明
- 消息队列定义
- 错误处理规范

### 1.2 适用范围

本文档适用于以下人员：
- 微服务开发人员
- 系统架构设计人员
- 测试人员

### 1.3 参考文档

| 文档名称 | 说明 |
|----------|------|
| [架构规范文档](../../.qoder/rules/erp-architecture-spec.md) | 系统架构、API规范、错误码规范 |
| [业务流程总览](./01-business-process-overview.md) | 服务间调用关系、分布式事务场景 |

---

## 2. 接口设计原则

### 2.1 内部接口规范

**接口路径前缀**：所有服务间内部接口统一使用 `/internal` 前缀，与对外接口区分。

```
对外接口示例：GET /system/users/{id}           # 前端直接调用
内部接口示例：GET /system/internal/users/{id}  # 服务间Feign调用
```

**设计规则**：

| 规则 | 说明 | 示例 |
|------|------|------|
| 路径前缀 | 必须以 `/internal` 开头 | `/internal/users/{id}` |
| 鉴权方式 | 内部接口无需鉴权（网关层已处理） | 由网关转发时携带内部调用标识 |
| 响应格式 | 统一使用 `Result<T>` 格式 | `{"code":200,"data":{...}}` |
| 超时设置 | Feign 默认超时 5秒，可按需调整 | `feign.client.config.default.connectTimeout=5000` |

### 2.2 接口版本管理

**版本策略**：采用 URL 路径版本控制

```
格式: /{service}/internal/v{version}/{resource}

示例：
├── /system/internal/v1/users/{id}      # V1版本接口
└── /system/internal/v2/users/{id}      # V2版本接口（如需扩展）
```

**版本升级规则**：
- 向后兼容的修改（增加字段、增加接口）不升级版本
- 不兼容的修改（删除字段、修改字段类型）需升级版本
- 旧版本接口保留至少3个月过渡期

### 2.3 响应格式统一

**成功响应**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**失败响应**：

```json
{
  "code": 300101,
  "message": "订单不存在",
  "data": null,
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**批量查询响应**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    { ... },
    { ... }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

## 3. Feign Client 接口定义

### 3.1 服务依赖关系总览

```
                    ┌─────────────┐
                    │ system-svc  │ ─────────────────────────────┐
                    │  (用户/权限) │                              │
                    └─────────────┘                              │
                          ▲                                      │
                          │ 被调用                               │ 被调用
                    ┌─────────────┐                              │
                    │ basics-svc  │ ─────────────────────────────┤
                    │ (商品/仓库)  │                              │
                    └─────────────┘                              │
                          ▲                                      │
                          │ 被调用                               │
         ┌────────────────┼────────────────┐                    │
         │                │                │                    │
   ┌───────────┐   ┌───────────┐   ┌───────────┐              │
   │  crm-svc  │   │ order-svc │   │ wms-svc   │              │
   │  (客户)   │   │  (订单)   │   │  (仓储)   │◀─────────────┘
   └───────────┘   └───────────┘   └───────────┘
         ▲                │                │
         │                │                │
         │                ▼                ▼
         │          ┌───────────┐   ┌───────────┐
         │          │marketing-svc│ │finance-svc│
         │          │  (营销)   │   │  (财务)   │
         │          └───────────┘   └───────────┘
         │                │                │
         └────────────────┴────────────────┘
```

### 3.2 system-svc 提供的接口

**服务名称**：`system-svc`
**Feign Client 名称**：`SystemInternalClient`

#### 3.2.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/system/internal/users/{id}` | 根据ID查询用户 |
| 2 | POST | `/system/internal/users/batch` | 批量查询用户 |
| 3 | GET | `/system/internal/organizations/{id}` | 查询组织信息 |
| 4 | GET | `/system/internal/organizations/tree` | 查询组织树 |
| 5 | POST | `/system/internal/permissions/check` | 权限校验 |
| 6 | GET | `/system/internal/users/{id}/permissions` | 查询用户权限列表 |

#### 3.2.2 接口详情

**1. 根据ID查询用户**

```java
@FeignClient(name = "system-svc", contextId = "systemInternalClient")
public interface SystemInternalClient {

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/system/internal/users/{id}")
    Result<UserDTO> getUserById(@PathVariable("id") Long id);
}
```

**请求示例**：
```
GET /system/internal/users/1234567890123456789
```

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "username": "zhangsan",
    "realName": "张三",
    "phone": "13800138000",
    "email": "zhangsan@example.com",
    "orgId": 9876543210987654321,
    "orgName": "销售部",
    "status": 1
  }
}
```

**2. 批量查询用户**

```java
/**
 * 批量查询用户
 * @param ids 用户ID列表
 * @return 用户列表
 */
@PostMapping("/system/internal/users/batch")
Result<List<UserDTO>> batchGetUsers(@RequestBody List<Long> ids);
```

**请求示例**：
```json
{
  "ids": [1234567890123456789, 1234567890123456790]
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1234567890123456789,
      "username": "zhangsan",
      "realName": "张三",
      "orgId": 9876543210987654321,
      "orgName": "销售部"
    },
    {
      "id": 1234567890123456790,
      "username": "lisi",
      "realName": "李四",
      "orgId": 9876543210987654322,
      "orgName": "仓库部"
    }
  ]
}
```

**3. 查询组织信息**

```java
/**
 * 查询组织信息
 * @param id 组织ID
 * @return 组织信息
 */
@GetMapping("/system/internal/organizations/{id}")
Result<OrganizationDTO> getOrganizationById(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 9876543210987654321,
    "orgName": "销售部",
    "orgCode": "SALES",
    "parentId": 1111111111111111111,
    "parentName": "XX公司",
    "orgType": 2,
    "orgTypeName": "部门",
    "leaderId": 1234567890123456789,
    "leaderName": "张三"
  }
}
```

**4. 查询组织树**

```java
/**
 * 查询组织树
 * @param orgType 组织类型（可选）
 * @return 组织树
 */
@GetMapping("/system/internal/organizations/tree")
Result<List<OrganizationTreeDTO>> getOrganizationTree(
    @RequestParam(value = "orgType", required = false) Integer orgType);
```

**响应示例**：
```json
{
  "code": 200,
  "data": [
    {
      "id": 1111111111111111111,
      "orgName": "XX公司",
      "orgCode": "HQ",
      "children": [
        {
          "id": 9876543210987654321,
          "orgName": "销售部",
          "orgCode": "SALES",
          "children": []
        }
      ]
    }
  ]
}
```

**5. 权限校验**

```java
/**
 * 权限校验
 * @param request 权限校验请求
 * @return 校验结果
 */
@PostMapping("/system/internal/permissions/check")
Result<PermissionCheckResultDTO> checkPermission(
    @RequestBody PermissionCheckRequestDTO request);
```

**请求示例**：
```json
{
  "userId": 1234567890123456789,
  "permissionCode": "order:create",
  "resourceId": null
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "hasPermission": true,
    "dataScope": "DEPARTMENT"
  }
}
```

**6. 查询用户权限列表**

```java
/**
 * 查询用户权限列表
 * @param id 用户ID
 * @return 权限列表
 */
@GetMapping("/system/internal/users/{id}/permissions")
Result<List<String>> getUserPermissions(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": [
    "order:create",
    "order:approve",
    "product:view",
    "customer:view"
  ]
}
```

---

### 3.3 basics-svc 提供的接口

**服务名称**：`basics-svc`
**Feign Client 名称**：`BasicsInternalClient`

#### 3.3.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/basics/internal/products/{id}` | 查询商品信息 |
| 2 | POST | `/basics/internal/products/batch` | 批量查询商品 |
| 3 | GET | `/basics/internal/products/{id}/skus` | 查询商品SKU列表 |
| 4 | GET | `/basics/internal/skus/{id}` | 查询SKU信息 |
| 5 | GET | `/basics/internal/suppliers/{id}` | 查询供应商信息 |
| 6 | GET | `/basics/internal/warehouses/{id}` | 查询仓库信息 |
| 7 | POST | `/basics/internal/warehouses/batch` | 批量查询仓库 |
| 8 | GET | `/basics/internal/vehicles/{id}` | 查询车辆信息 |

#### 3.3.2 接口详情

**1. 查询商品信息**

```java
@FeignClient(name = "basics-svc", contextId = "basicsInternalClient")
public interface BasicsInternalClient {

    /**
     * 查询商品信息
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/basics/internal/products/{id}")
    Result<ProductDTO> getProductById(@PathVariable("id") Long id);
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 1111111111111111111,
    "productCode": "P001",
    "productName": "可口可乐",
    "categoryId": 2222222222222222222,
    "categoryName": "饮料",
    "brand": "可口可乐",
    "baseUnit": "箱",
    "status": 1,
    "defaultPrice": 50.00,
    "minPrice": 40.00,
    "costPrice": 35.00
  }
}
```

**2. 批量查询商品**

```java
/**
 * 批量查询商品
 * @param ids 商品ID列表
 * @return 商品列表
 */
@PostMapping("/basics/internal/products/batch")
Result<List<ProductDTO>> batchGetProducts(@RequestBody List<Long> ids);
```

**3. 查询商品SKU列表**

```java
/**
 * 查询商品SKU列表
 * @param id 商品ID
 * @return SKU列表
 */
@GetMapping("/basics/internal/products/{id}/skus")
Result<List<SkuDTO>> getProductSkus(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": [
    {
      "id": 3333333333333333333,
      "skuCode": "P001-500ML",
      "skuName": "可口可乐500ml*24瓶/箱",
      "productId": 1111111111111111111,
      "productName": "可口可乐",
      "spec": "500ml*24",
      "barcode": "6901234567890",
      "unit": "箱",
      "salePrice": 50.00,
      "minPrice": 40.00,
      "costPrice": 35.00,
      "status": 1
    }
  ]
}
```

**4. 查询SKU信息**

```java
/**
 * 查询SKU信息
 * @param id SKU ID
 * @return SKU信息
 */
@GetMapping("/basics/internal/skus/{id}")
Result<SkuDTO> getSkuById(@PathVariable("id") Long id);
```

**5. 查询供应商信息**

```java
/**
 * 查询供应商信息
 * @param id 供应商ID
 * @return 供应商信息
 */
@GetMapping("/basics/internal/suppliers/{id}")
Result<SupplierDTO> getSupplierById(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 4444444444444444444,
    "supplierCode": "S001",
    "supplierName": "XX供应商",
    "contact": "王经理",
    "phone": "13900139000",
    "address": "XX省XX市XX区XX路",
    "paymentDays": 30,
    "status": 1
  }
}
```

**6. 查询仓库信息**

```java
/**
 * 查询仓库信息
 * @param id 仓库ID
 * @return 仓库信息
 */
@GetMapping("/basics/internal/warehouses/{id}")
Result<WarehouseDTO> getWarehouseById(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 5555555555555555555,
    "warehouseCode": "W001",
    "warehouseName": "主仓库",
    "address": "XX省XX市XX区XX路",
    "managerId": 1234567890123456789,
    "managerName": "张三",
    "status": 1
  }
}
```

**7. 批量查询仓库**

```java
/**
 * 批量查询仓库
 * @param ids 仓库ID列表
 * @return 仓库列表
 */
@PostMapping("/basics/internal/warehouses/batch")
Result<List<WarehouseDTO>> batchGetWarehouses(@RequestBody List<Long> ids);
```

**8. 查询车辆信息**

```java
/**
 * 查询车辆信息
 * @param id 车辆ID
 * @return 车辆信息
 */
@GetMapping("/basics/internal/vehicles/{id}")
Result<VehicleDTO> getVehicleById(@PathVariable("id") Long id);
```

---

### 3.4 crm-svc 提供的接口

**服务名称**：`crm-svc`
**Feign Client 名称**：`CrmInternalClient`

#### 3.4.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/crm/internal/customers/{id}` | 查询客户信息 |
| 2 | POST | `/crm/internal/customers/batch` | 批量查询客户 |
| 3 | GET | `/crm/internal/customers/{id}/credit` | 查询客户信用额度 |
| 4 | POST | `/crm/internal/customers/{id}/credit/deduct` | 扣减信用额度 |

#### 3.4.2 接口详情

**1. 查询客户信息**

```java
@FeignClient(name = "crm-svc", contextId = "crmInternalClient")
public interface CrmInternalClient {

    /**
     * 查询客户信息
     * @param id 客户ID
     * @return 客户信息
     */
    @GetMapping("/crm/internal/customers/{id}")
    Result<CustomerDTO> getCustomerById(@PathVariable("id") Long id);
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 6666666666666666666,
    "customerCode": "C001",
    "customerName": "XX超市",
    "customerType": 1,
    "customerTypeName": "超市",
    "contact": "李经理",
    "phone": "13700137000",
    "address": "XX省XX市XX区XX路",
    "salesId": 1234567890123456789,
    "salesName": "张三",
    "paymentDays": 7,
    "creditLimit": 100000.00,
    "usedCredit": 50000.00,
    "availableCredit": 50000.00,
    "status": 1
  }
}
```

**2. 批量查询客户**

```java
/**
 * 批量查询客户
 * @param ids 客户ID列表
 * @return 客户列表
 */
@PostMapping("/crm/internal/customers/batch")
Result<List<CustomerDTO>> batchGetCustomers(@RequestBody List<Long> ids);
```

**3. 查询客户信用额度**

```java
/**
 * 查询客户信用额度
 * @param id 客户ID
 * @return 信用额度信息
 */
@GetMapping("/crm/internal/customers/{id}/credit")
Result<CreditDTO> getCustomerCredit(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "customerId": 6666666666666666666,
    "customerName": "XX超市",
    "creditLimit": 100000.00,
    "usedCredit": 50000.00,
    "availableCredit": 50000.00,
    "overdueAmount": 0.00
  }
}
```

**4. 扣减信用额度**

```java
/**
 * 扣减信用额度
 * @param id 客户ID
 * @param request 扣减请求
 * @return 扣减结果
 */
@PostMapping("/crm/internal/customers/{id}/credit/deduct")
Result<CreditDeductResultDTO> deductCredit(
    @PathVariable("id") Long id,
    @RequestBody CreditDeductRequestDTO request);
```

**请求示例**：
```json
{
  "orderId": 7777777777777777777,
  "orderNo": "SO20260330001",
  "amount": 10000.00,
  "operateType": "FREEZE"
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "success": true,
    "beforeCredit": 50000.00,
    "afterCredit": 40000.00,
    "freezeId": 8888888888888888888
  }
}
```

---

### 3.5 order-svc 提供的接口

**服务名称**：`order-svc`
**Feign Client 名称**：`OrderInternalClient`

#### 3.5.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/order/internal/orders/{id}` | 查询订单详情 |
| 2 | POST | `/order/internal/orders/batch` | 批量查询订单 |
| 3 | GET | `/order/internal/orders/{id}/items` | 查询订单明细 |
| 4 | PUT | `/order/internal/orders/{id}/status` | 更新订单状态 |

#### 3.5.2 接口详情

**1. 查询订单详情**

```java
@FeignClient(name = "order-svc", contextId = "orderInternalClient")
public interface OrderInternalClient {

    /**
     * 查询订单详情
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/order/internal/orders/{id}")
    Result<OrderDTO> getOrderById(@PathVariable("id") Long id);
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 7777777777777777777,
    "orderNo": "SO20260330001",
    "orderType": 1,
    "orderTypeName": "销售订单",
    "customerId": 6666666666666666666,
    "customerName": "XX超市",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "orderStatus": "CONFIRMED",
    "orderStatusName": "已确认",
    "totalAmount": 10000.00,
    "discountAmount": 500.00,
    "payableAmount": 9500.00,
    "createdAt": "2026-03-30T10:00:00Z",
    "createdBy": 1234567890123456789,
    "createdByName": "张三"
  }
}
```

**2. 批量查询订单**

```java
/**
 * 批量查询订单
 * @param ids 订单ID列表
 * @return 订单列表
 */
@PostMapping("/order/internal/orders/batch")
Result<List<OrderSimpleDTO>> batchGetOrders(@RequestBody List<Long> ids);
```

**3. 查询订单明细**

```java
/**
 * 查询订单明细
 * @param id 订单ID
 * @return 订单明细列表
 */
@GetMapping("/order/internal/orders/{id}/items")
Result<List<OrderItemDTO>> getOrderItems(@PathVariable("id") Long id);
```

**响应示例**：
```json
{
  "code": 200,
  "data": [
    {
      "id": 9999999999999999991,
      "orderId": 7777777777777777777,
      "skuId": 3333333333333333333,
      "skuCode": "P001-500ML",
      "skuName": "可口可乐500ml*24瓶/箱",
      "quantity": 100,
      "unitPrice": 50.00,
      "discountAmount": 0.00,
      "lineAmount": 5000.00
    }
  ]
}
```

**4. 更新订单状态**

```java
/**
 * 更新订单状态
 * @param id 订单ID
 * @param request 状态更新请求
 * @return 更新结果
 */
@PutMapping("/order/internal/orders/{id}/status")
Result<Boolean> updateOrderStatus(
    @PathVariable("id") Long id,
    @RequestBody OrderStatusUpdateRequestDTO request);
```

**请求示例**：
```json
{
  "fromStatus": "CONFIRMED",
  "toStatus": "SHIPPED",
  "remark": "商品已出库发货",
  "operatorId": 1234567890123456789,
  "operatorName": "张三"
}
```

---

### 3.6 wms-svc 提供的接口

**服务名称**：`wms-svc`
**Feign Client 名称**：`WmsInternalClient`

#### 3.6.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/wms/internal/inventory` | 查询库存 |
| 2 | POST | `/wms/internal/inventory/reserve` | 预留库存 |
| 3 | DELETE | `/wms/internal/inventory/reserve/{reserveId}` | 释放库存预留 |
| 4 | POST | `/wms/internal/inventory/batch` | 批量查询库存 |
| 5 | POST | `/wms/internal/inventory/deduct` | 扣减库存 |
| 6 | GET | `/wms/internal/deliveries/{id}` | 查询配送单 |

#### 3.6.2 接口详情

**1. 查询库存**

```java
@FeignClient(name = "wms-svc", contextId = "wmsInternalClient")
public interface WmsInternalClient {

    /**
     * 查询库存
     * @param warehouseId 仓库ID
     * @param skuId SKU ID
     * @return 库存信息
     */
    @GetMapping("/wms/internal/inventory")
    Result<InventoryDTO> getInventory(
        @RequestParam("warehouseId") Long warehouseId,
        @RequestParam("skuId") Long skuId);
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 1111222233334444555,
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "skuId": 3333333333333333333,
    "skuCode": "P001-500ML",
    "skuName": "可口可乐500ml*24瓶/箱",
    "totalQty": 1000,
    "reservedQty": 200,
    "frozenQty": 0,
    "availableQty": 800,
    "inTransitQty": 100
  }
}
```

**2. 预留库存**

```java
/**
 * 预留库存
 * @param request 预留请求
 * @return 预留结果
 */
@PostMapping("/wms/internal/inventory/reserve")
Result<InventoryReserveResultDTO> reserveInventory(
    @RequestBody InventoryReserveRequestDTO request);
```

**请求示例**：
```json
{
  "orderId": 7777777777777777777,
  "orderNo": "SO20260330001",
  "warehouseId": 5555555555555555555,
  "items": [
    {
      "skuId": 3333333333333333333,
      "quantity": 100
    }
  ],
  "reserveType": "ORDER",
  "expireAt": "2026-03-31T23:59:59Z"
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "success": true,
    "reserveId": 2222333344445555666,
    "reserveItems": [
      {
        "skuId": 3333333333333333333,
        "skuName": "可口可乐500ml*24瓶/箱",
        "requestedQty": 100,
        "reservedQty": 100,
        "success": true
      }
    ]
  }
}
```

**3. 释放库存预留**

```java
/**
 * 释放库存预留
 * @param reserveId 预留ID
 * @param reason 释放原因
 * @return 释放结果
 */
@DeleteMapping("/wms/internal/inventory/reserve/{reserveId}")
Result<Boolean> releaseReserve(
    @PathVariable("reserveId") Long reserveId,
    @RequestParam(value = "reason", required = false) String reason);
```

**4. 批量查询库存**

```java
/**
 * 批量查询库存
 * @param request 批量查询请求
 * @return 库存列表
 */
@PostMapping("/wms/internal/inventory/batch")
Result<List<InventoryDTO>> batchGetInventory(
    @RequestBody InventoryBatchQueryRequestDTO request);
```

**请求示例**：
```json
{
  "warehouseId": 5555555555555555555,
  "skuIds": [3333333333333333333, 3333333333333333334]
}
```

**5. 扣减库存**

```java
/**
 * 扣减库存
 * @param request 扣减请求
 * @return 扣减结果
 */
@PostMapping("/wms/internal/inventory/deduct")
Result<InventoryDeductResultDTO> deductInventory(
    @RequestBody InventoryDeductRequestDTO request);
```

**请求示例**：
```json
{
  "orderId": 7777777777777777777,
  "orderNo": "SO20260330001",
  "warehouseId": 5555555555555555555,
  "reserveId": 2222333344445555666,
  "items": [
    {
      "skuId": 3333333333333333333,
      "quantity": 100,
      "batchNo": "B20260330001"
    }
  ],
  "deductType": "OUTBOUND"
}
```

**6. 查询配送单**

```java
/**
 * 查询配送单
 * @param id 配送单ID
 * @return 配送单信息
 */
@GetMapping("/wms/internal/deliveries/{id}")
Result<DeliveryDTO> getDeliveryById(@PathVariable("id") Long id);
```

---

### 3.7 finance-svc 提供的接口

**服务名称**：`finance-svc`
**Feign Client 名称**：`FinanceInternalClient`

#### 3.7.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/finance/internal/receivables/{id}` | 查询应收账款 |
| 2 | POST | `/finance/internal/receivables` | 创建应收账款 |
| 3 | GET | `/finance/internal/payables/{id}` | 查询应付账款 |
| 4 | POST | `/finance/internal/vouchers` | 创建凭证 |

#### 3.7.2 接口详情

**1. 查询应收账款**

```java
@FeignClient(name = "finance-svc", contextId = "financeInternalClient")
public interface FinanceInternalClient {

    /**
     * 查询应收账款
     * @param id 应收账款ID
     * @return 应收账款信息
     */
    @GetMapping("/finance/internal/receivables/{id}")
    Result<ReceivableDTO> getReceivableById(@PathVariable("id") Long id);
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "id": 3333444455556666777,
    "receivableNo": "AR20260330001",
    "customerId": 6666666666666666666,
    "customerName": "XX超市",
    "orderId": 7777777777777777777,
    "orderNo": "SO20260330001",
    "originalAmount": 9500.00,
    "receivedAmount": 0.00,
    "remainingAmount": 9500.00,
    "dueDate": "2026-04-06",
    "status": "PENDING"
  }
}
```

**2. 创建应收账款**

```java
/**
 * 创建应收账款
 * @param request 创建请求
 * @return 应收账款信息
 */
@PostMapping("/finance/internal/receivables")
Result<ReceivableDTO> createReceivable(
    @RequestBody ReceivableCreateRequestDTO request);
```

**请求示例**：
```json
{
  "customerId": 6666666666666666666,
  "customerName": "XX超市",
  "orderId": 7777777777777777777,
  "orderNo": "SO20260330001",
  "amount": 9500.00,
  "dueDate": "2026-04-06",
  "remark": "销售订单应收"
}
```

**3. 查询应付账款**

```java
/**
 * 查询应付账款
 * @param id 应付账款ID
 * @return 应付账款信息
 */
@GetMapping("/finance/internal/payables/{id}")
Result<PayableDTO> getPayableById(@PathVariable("id") Long id);
```

**4. 创建凭证**

```java
/**
 * 创建凭证
 * @param request 创建请求
 * @return 凭证信息
 */
@PostMapping("/finance/internal/vouchers")
Result<VoucherDTO> createVoucher(@RequestBody VoucherCreateRequestDTO request);
```

---

### 3.8 marketing-svc 提供的接口

**服务名称**：`marketing-svc`
**Feign Client 名称**：`MarketingInternalClient`

#### 3.8.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/marketing/internal/promotions/active` | 查询有效促销活动 |
| 2 | POST | `/marketing/internal/promotions/calculate` | 计算促销价格 |
| 3 | POST | `/marketing/internal/coupons/verify` | 核销优惠券 |

#### 3.8.2 接口详情

**1. 查询有效促销活动**

```java
@FeignClient(name = "marketing-svc", contextId = "marketingInternalClient")
public interface MarketingInternalClient {

    /**
     * 查询有效促销活动
     * @param customerId 客户ID（可选）
     * @param skuIds SKU ID列表（可选）
     * @return 促销活动列表
     */
    @GetMapping("/marketing/internal/promotions/active")
    Result<List<PromotionDTO>> getActivePromotions(
        @RequestParam(value = "customerId", required = false) Long customerId,
        @RequestParam(value = "skuIds", required = false) List<Long> skuIds);
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": [
    {
      "id": 4444555566667777888,
      "promotionName": "春季促销",
      "promotionType": "DISCOUNT",
      "startTime": "2026-03-01T00:00:00Z",
      "endTime": "2026-03-31T23:59:59Z",
      "discountRate": 0.9,
      "applicableSkus": [3333333333333333333]
    }
  ]
}
```

**2. 计算促销价格**

```java
/**
 * 计算促销价格
 * @param request 计算请求
 * @return 计算结果
 */
@PostMapping("/marketing/internal/promotions/calculate")
Result<PromotionCalculateResultDTO> calculatePromotionPrice(
    @RequestBody PromotionCalculateRequestDTO request);
```

**请求示例**：
```json
{
  "customerId": 6666666666666666666,
  "items": [
    {
      "skuId": 3333333333333333333,
      "quantity": 100,
      "originalPrice": 50.00
    }
  ],
  "couponCode": "COUPON2026"
}
```

**响应示例**：
```json
{
  "code": 200,
  "data": {
    "originalAmount": 5000.00,
    "discountAmount": 500.00,
    "couponAmount": 100.00,
    "finalAmount": 4400.00,
    "appliedPromotions": [
      {
        "promotionId": 4444555566667777888,
        "promotionName": "春季促销",
        "discountAmount": 500.00
      }
    ],
    "appliedCoupon": {
      "couponId": 5555666677778888999,
      "couponCode": "COUPON2026",
      "discountAmount": 100.00
    }
  }
}
```

**3. 核销优惠券**

```java
/**
 * 核销优惠券
 * @param request 核销请求
 * @return 核销结果
 */
@PostMapping("/marketing/internal/coupons/verify")
Result<CouponVerifyResultDTO> verifyCoupon(
    @RequestBody CouponVerifyRequestDTO request);
```

---

## 4. 公共DTO定义

### 4.1 基础响应DTO

**Result<T>** - 统一响应结构

```java
@Data
public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    private String timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        result.setTimestamp(Instant.now().toString());
        return result;
    }

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTimestamp(Instant.now().toString());
        return result;
    }
}
```

### 4.2 用户相关DTO

**UserDTO** - 用户信息

```java
@Data
public class UserDTO {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 真实姓名 */
    private String realName;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 组织ID */
    private Long orgId;
    /** 组织名称 */
    private String orgName;
    /** 状态：1-启用 0-禁用 */
    private Integer status;
}
```

**UserSimpleDTO** - 用户简要信息

```java
@Data
public class UserSimpleDTO {
    private Long id;
    private String username;
    private String realName;
}
```

### 4.3 组织相关DTO

**OrganizationDTO** - 组织信息

```java
@Data
public class OrganizationDTO {
    /** 组织ID */
    private Long id;
    /** 组织名称 */
    private String orgName;
    /** 组织编码 */
    private String orgCode;
    /** 父组织ID */
    private Long parentId;
    /** 父组织名称 */
    private String parentName;
    /** 组织类型：1-公司 2-部门 3-岗位 */
    private Integer orgType;
    /** 组织类型名称 */
    private String orgTypeName;
    /** 负责人ID */
    private Long leaderId;
    /** 负责人姓名 */
    private String leaderName;
}
```

**OrganizationTreeDTO** - 组织树

```java
@Data
public class OrganizationTreeDTO {
    private Long id;
    private String orgName;
    private String orgCode;
    private List<OrganizationTreeDTO> children;
}
```

### 4.4 商品相关DTO

**ProductDTO** - 商品信息

```java
@Data
public class ProductDTO {
    /** 商品ID */
    private Long id;
    /** 商品编码 */
    private String productCode;
    /** 商品名称 */
    private String productName;
    /** 分类ID */
    private Long categoryId;
    /** 分类名称 */
    private String categoryName;
    /** 品牌 */
    private String brand;
    /** 基本单位 */
    private String baseUnit;
    /** 状态：1-启用 0-禁用 */
    private Integer status;
    /** 默认售价 */
    private BigDecimal defaultPrice;
    /** 最低价 */
    private BigDecimal minPrice;
    /** 成本价 */
    private BigDecimal costPrice;
}
```

**SkuDTO** - SKU信息

```java
@Data
public class SkuDTO {
    /** SKU ID */
    private Long id;
    /** SKU编码 */
    private String skuCode;
    /** SKU名称 */
    private String skuName;
    /** 商品ID */
    private Long productId;
    /** 商品名称 */
    private String productName;
    /** 规格 */
    private String spec;
    /** 条码 */
    private String barcode;
    /** 单位 */
    private String unit;
    /** 销售价 */
    private BigDecimal salePrice;
    /** 最低价 */
    private BigDecimal minPrice;
    /** 成本价 */
    private BigDecimal costPrice;
    /** 状态 */
    private Integer status;
}
```

### 4.5 客户相关DTO

**CustomerDTO** - 客户信息

```java
@Data
public class CustomerDTO {
    /** 客户ID */
    private Long id;
    /** 客户编码 */
    private String customerCode;
    /** 客户名称 */
    private String customerName;
    /** 客户类型：1-超市 2-二批商 3-KA 4-临时 */
    private Integer customerType;
    /** 客户类型名称 */
    private String customerTypeName;
    /** 联系人 */
    private String contact;
    /** 电话 */
    private String phone;
    /** 地址 */
    private String address;
    /** 销售员ID */
    private Long salesId;
    /** 销售员姓名 */
    private String salesName;
    /** 账期（天） */
    private Integer paymentDays;
    /** 信用额度 */
    private BigDecimal creditLimit;
    /** 已用额度 */
    private BigDecimal usedCredit;
    /** 可用额度 */
    private BigDecimal availableCredit;
    /** 状态 */
    private Integer status;
}
```

**CreditDTO** - 信用额度信息

```java
@Data
public class CreditDTO {
    private Long customerId;
    private String customerName;
    /** 信用额度 */
    private BigDecimal creditLimit;
    /** 已用额度 */
    private BigDecimal usedCredit;
    /** 可用额度 */
    private BigDecimal availableCredit;
    /** 逾期金额 */
    private BigDecimal overdueAmount;
}
```

### 4.6 订单相关DTO

**OrderDTO** - 订单详情

```java
@Data
public class OrderDTO {
    /** 订单ID */
    private Long id;
    /** 订单编号 */
    private String orderNo;
    /** 订单类型：1-销售订单 2-采购订单 */
    private Integer orderType;
    /** 订单类型名称 */
    private String orderTypeName;
    /** 客户ID */
    private Long customerId;
    /** 客户名称 */
    private String customerName;
    /** 仓库ID */
    private Long warehouseId;
    /** 仓库名称 */
    private String warehouseName;
    /** 订单状态 */
    private String orderStatus;
    /** 订单状态名称 */
    private String orderStatusName;
    /** 订单总金额 */
    private BigDecimal totalAmount;
    /** 优惠金额 */
    private BigDecimal discountAmount;
    /** 应付金额 */
    private BigDecimal payableAmount;
    /** 创建时间 */
    private String createdAt;
    /** 创建人ID */
    private Long createdBy;
    /** 创建人姓名 */
    private String createdByName;
}
```

**OrderItemDTO** - 订单明细

```java
@Data
public class OrderItemDTO {
    /** 明细ID */
    private Long id;
    /** 订单ID */
    private Long orderId;
    /** SKU ID */
    private Long skuId;
    /** SKU编码 */
    private String skuCode;
    /** SKU名称 */
    private String skuName;
    /** 数量 */
    private Integer quantity;
    /** 单价 */
    private BigDecimal unitPrice;
    /** 优惠金额 */
    private BigDecimal discountAmount;
    /** 行金额 */
    private BigDecimal lineAmount;
}
```

### 4.7 库存相关DTO

**InventoryDTO** - 库存信息

```java
@Data
public class InventoryDTO {
    /** 库存ID */
    private Long id;
    /** 仓库ID */
    private Long warehouseId;
    /** 仓库名称 */
    private String warehouseName;
    /** SKU ID */
    private Long skuId;
    /** SKU编码 */
    private String skuCode;
    /** SKU名称 */
    private String skuName;
    /** 总库存 */
    private Integer totalQty;
    /** 预留库存 */
    private Integer reservedQty;
    /** 冻结库存 */
    private Integer frozenQty;
    /** 可用库存 */
    private Integer availableQty;
    /** 在途库存 */
    private Integer inTransitQty;
}
```

**InventoryReserveRequestDTO** - 库存预留请求

```java
@Data
public class InventoryReserveRequestDTO {
    /** 订单ID */
    private Long orderId;
    /** 订单编号 */
    private String orderNo;
    /** 仓库ID */
    private Long warehouseId;
    /** 预留商品列表 */
    private List<ReserveItemDTO> items;
    /** 预留类型：ORDER-订单预留 */
    private String reserveType;
    /** 过期时间 */
    private String expireAt;
}

@Data
public class ReserveItemDTO {
    private Long skuId;
    private Integer quantity;
}
```

### 4.8 财务相关DTO

**ReceivableDTO** - 应收账款

```java
@Data
public class ReceivableDTO {
    /** 应收ID */
    private Long id;
    /** 应收编号 */
    private String receivableNo;
    /** 客户ID */
    private Long customerId;
    /** 客户名称 */
    private String customerName;
    /** 订单ID */
    private Long orderId;
    /** 订单编号 */
    private String orderNo;
    /** 原始金额 */
    private BigDecimal originalAmount;
    /** 已收金额 */
    private BigDecimal receivedAmount;
    /** 剩余金额 */
    private BigDecimal remainingAmount;
    /** 到期日 */
    private String dueDate;
    /** 状态：PENDING-待收 PARTIAL-部分收款 COMPLETED-已完成 */
    private String status;
}
```

**PayableDTO** - 应付账款

```java
@Data
public class PayableDTO {
    private Long id;
    private String payableNo;
    private Long supplierId;
    private String supplierName;
    private Long orderId;
    private String orderNo;
    private BigDecimal originalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private String dueDate;
    private String status;
}
```

---

## 5. 分布式事务场景

### 5.1 Seata AT模式使用规范

**事务模式**：AT模式（Automatic Transaction）

**适用场景**：
- 跨服务数据一致性要求高
- 业务逻辑相对简单
- 数据库支持本地事务（PostgreSQL支持）

**使用规则**：
1. 事务发起方添加 `@GlobalTransactional` 注解
2. 参与方无需特殊处理，正常编写本地事务
3. 所有参与方的数据库表必须有主键
4. 避免在事务中调用外部服务

### 5.2 订单创建+库存预留

**场景描述**：创建销售订单时，需要预留库存

**参与服务**：
- order-svc（事务发起方）
- wms-svc（库存预留）

**事务流程**：

```java
@Service
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private WmsInternalClient wmsInternalClient;

    /**
     * 创建销售订单（分布式事务）
     */
    @GlobalTransactional(name = "create-order-reserve-inventory", rollbackFor = Exception.class)
    public OrderDTO createOrder(OrderCreateRequestDTO request) {
        // 1. 创建订单记录
        OrderEntity order = new OrderEntity();
        // ... 设置订单属性
        orderMapper.insert(order);

        // 2. 创建订单明细
        List<OrderItemEntity> items = new ArrayList<>();
        // ... 设置明细属性
        orderItemMapper.insertBatch(items);

        // 3. 调用WMS服务预留库存
        InventoryReserveRequestDTO reserveRequest = new InventoryReserveRequestDTO();
        reserveRequest.setOrderId(order.getId());
        reserveRequest.setOrderNo(order.getOrderNo());
        reserveRequest.setWarehouseId(request.getWarehouseId());
        reserveRequest.setItems(convertToReserveItems(items));

        Result<InventoryReserveResultDTO> result = wmsInternalClient.reserveInventory(reserveRequest);
        if (result.getCode() != 200 || !result.getData().getSuccess()) {
            throw new BusinessException(400101, "库存预留失败");
        }

        // 4. 记录预留ID
        order.setReserveId(result.getData().getReserveId());
        orderMapper.updateById(order);

        return convertToDTO(order);
    }
}
```

**事务流程图**：

```mermaid
sequenceDiagram
    participant Client
    participant OrderSvc
    participant WmsSvc
    participant Seata

    Client->>OrderSvc: 创建订单请求
    OrderSvc->>Seata: 开启全局事务
    Seata-->>OrderSvc: 返回XID
    OrderSvc->>OrderSvc: 创建订单记录
    OrderSvc->>WmsSvc: 预留库存(携带XID)
    WmsSvc->>WmsSvc: 扣减可用库存
    WmsSvc->>WmsSvc: 增加预留库存
    WmsSvc-->>OrderSvc: 返回预留结果
    alt 成功
        OrderSvc->>Seata: 提交全局事务
        Seata-->>OrderSvc: 提交成功
        OrderSvc-->>Client: 订单创建成功
    else 失败
        OrderSvc->>Seata: 回滚全局事务
        Seata->>WmsSvc: 回滚库存
        Seata->>OrderSvc: 回滚订单
        OrderSvc-->>Client: 订单创建失败
    end
```

### 5.3 订单发货+库存扣减+应收生成

**场景描述**：仓库发货时，需要扣减库存并生成应收账款

**参与服务**：
- wms-svc（事务发起方）
- order-svc（更新订单状态）
- finance-svc（生成应收账款）

**事务流程**：

```java
@Service
public class OutboundServiceImpl implements IOutboundService {

    @Autowired
    private OrderInternalClient orderInternalClient;

    @Autowired
    private FinanceInternalClient financeInternalClient;

    /**
     * 出库发货（分布式事务）
     */
    @GlobalTransactional(name = "outbound-deduct-create-receivable", rollbackFor = Exception.class)
    public void confirmOutbound(Long outboundId) {
        // 1. 获取出库单
        OutboundEntity outbound = outboundMapper.selectById(outboundId);

        // 2. 扣减库存（从预留转为出库）
        InventoryDeductRequestDTO deductRequest = new InventoryDeductRequestDTO();
        deductRequest.setOrderId(outbound.getOrderId());
        deductRequest.setWarehouseId(outbound.getWarehouseId());
        deductRequest.setReserveId(outbound.getReserveId());
        deductRequest.setItems(convertToDeductItems(outbound.getItems()));
        deductRequest.setDeductType("OUTBOUND");

        inventoryService.deductInventory(deductRequest);

        // 3. 更新订单状态
        OrderStatusUpdateRequestDTO statusRequest = new OrderStatusUpdateRequestDTO();
        statusRequest.setFromStatus("CONFIRMED");
        statusRequest.setToStatus("SHIPPED");
        statusRequest.setRemark("商品已出库发货");

        orderInternalClient.updateOrderStatus(outbound.getOrderId(), statusRequest);

        // 4. 生成应收账款
        ReceivableCreateRequestDTO receivableRequest = new ReceivableCreateRequestDTO();
        receivableRequest.setCustomerId(outbound.getCustomerId());
        receivableRequest.setOrderId(outbound.getOrderId());
        receivableRequest.setOrderNo(outbound.getOrderNo());
        receivableRequest.setAmount(outbound.getTotalAmount());
        receivableRequest.setDueDate(calculateDueDate(outbound.getCustomerId()));

        financeInternalClient.createReceivable(receivableRequest);

        // 5. 更新出库单状态
        outbound.setStatus("SHIPPED");
        outboundMapper.updateById(outbound);
    }
}
```

### 5.4 退货入库+应收冲抵

**场景描述**：客户退货入库时，需要冲减应收账款

**参与服务**：
- order-svc（事务发起方）
- wms-svc（退货入库）
- finance-svc（冲减应收）

**事务流程**：

```java
@Service
public class ReturnOrderServiceImpl implements IReturnOrderService {

    @Autowired
    private WmsInternalClient wmsInternalClient;

    @Autowired
    private FinanceInternalClient financeInternalClient;

    /**
     * 退货入库（分布式事务）
     */
    @GlobalTransactional(name = "return-inbound-offset-receivable", rollbackFor = Exception.class)
    public void confirmReturnInbound(Long returnId) {
        // 1. 获取退货单
        ReturnOrderEntity returnOrder = returnOrderMapper.selectById(returnId);

        // 2. 调用WMS入库
        // ... 入库逻辑

        // 3. 冲减应收账款
        // ... 冲减逻辑

        // 4. 更新退货单状态
        returnOrder.setStatus("RETURNED");
        returnOrderMapper.updateById(returnOrder);
    }
}
```

---

## 6. 消息队列定义

### 6.1 Topic命名规范

```
格式: {环境}_{业务模块}_{消息类型}

示例：
├── dev_order_created          # 开发环境-订单创建
├── dev_order_cancelled        # 开发环境-订单取消
├── dev_order_shipped          # 开发环境-订单发货
├── dev_order_delivered        # 开发环境-订单签收
├── dev_inventory_updated      # 开发环境-库存更新
├── dev_payment_completed      # 开发环境-收款完成
├── prod_order_created         # 生产环境-订单创建
├── prod_order_cancelled       # 生产环境-订单取消
└── ...
```

### 6.2 消息格式定义

**消息头规范**：

| 字段 | 类型 | 说明 |
|------|------|------|
| messageType | String | 消息类型标识 |
| timestamp | Long | 消息生成时间戳 |
| source | String | 消息来源服务 |
| traceId | String | 链路追踪ID |

**订单创建消息**：

```java
@Data
public class OrderCreatedMessage {
    /** 消息类型 */
    private String messageType = "ORDER_CREATED";
    /** 消息时间戳 */
    private Long timestamp;
    /** 来源服务 */
    private String source = "order-svc";
    /** 链路追踪ID */
    private String traceId;
    /** 订单ID */
    private Long orderId;
    /** 订单编号 */
    private String orderNo;
    /** 客户ID */
    private Long customerId;
    /** 客户名称 */
    private String customerName;
    /** 仓库ID */
    private Long warehouseId;
    /** 订单金额 */
    private BigDecimal totalAmount;
    /** 创建时间 */
    private String createdAt;
    /** 创建人ID */
    private Long createdBy;
}
```

**JSON示例**：
```json
{
  "messageType": "ORDER_CREATED",
  "timestamp": 1711792800000,
  "source": "order-svc",
  "traceId": "abc123def456",
  "orderId": 7777777777777777777,
  "orderNo": "SO20260330001",
  "customerId": 6666666666666666666,
  "customerName": "XX超市",
  "warehouseId": 5555555555555555555,
  "totalAmount": 9500.00,
  "createdAt": "2026-03-30T10:00:00Z",
  "createdBy": 1234567890123456789
}
```

**库存变更消息**：

```java
@Data
public class InventoryUpdatedMessage {
    private String messageType = "INVENTORY_UPDATED";
    private Long timestamp;
    private String source = "wms-svc";
    private String traceId;
    /** 仓库ID */
    private Long warehouseId;
    /** SKU ID */
    private Long skuId;
    /** 变更类型：INBOUND-入库 OUTBOUND-出库 RESERVE-预留 RELEASE-释放 */
    private String changeType;
    /** 变更数量 */
    private Integer changeQty;
    /** 变更前数量 */
    private Integer beforeQty;
    /** 变更后数量 */
    private Integer afterQty;
    /** 关联订单号 */
    private String relatedOrderNo;
}
```

**订单状态变更消息**：

```java
@Data
public class OrderStatusChangedMessage {
    private String messageType = "ORDER_STATUS_CHANGED";
    private Long timestamp;
    private String source = "order-svc";
    private String traceId;
    private Long orderId;
    private String orderNo;
    private String fromStatus;
    private String toStatus;
    private String remark;
}
```

### 6.3 消费者组定义

**命名规范**：`{环境}_{消费者服务名}_{业务场景}_consumer`

| Topic | 消费者组 | 说明 |
|-------|----------|------|
| `{env}_order_created` | `{env}_wms_service_order_consumer` | WMS消费订单创建消息，准备出库 |
| `{env}_order_created` | `{env}_finance_service_order_consumer` | 财务消费订单创建消息，记录待收 |
| `{env}_order_created` | `{env}_crm_service_order_consumer` | CRM消费订单创建消息，更新客户活跃度 |
| `{env}_order_cancelled` | `{env}_wms_service_order_consumer` | WMS消费订单取消消息，释放库存 |
| `{env}_order_shipped` | `{env}_crm_service_order_consumer` | CRM消费发货消息，通知客户 |
| `{env}_order_delivered` | `{env}_order_service_delivery_consumer` | 订单服务消费签收消息，更新状态 |
| `{env}_order_delivered` | `{env}_finance_service_delivery_consumer` | 财务消费签收消息，生成应收 |
| `{env}_inventory_updated` | `{env}_order_service_inventory_consumer` | 订单服务消费库存更新，判断缺货 |

### 6.4 Topic规划汇总表

| Topic名称 | 生产者 | 消费者 | 说明 |
|-----------|--------|--------|------|
| `{env}_order_created` | order-svc | wms-svc, finance-svc, crm-svc | 订单创建通知 |
| `{env}_order_cancelled` | order-svc | wms-svc, finance-svc | 订单取消通知 |
| `{env}_order_shipped` | wms-svc | order-svc, crm-svc | 订单发货通知 |
| `{env}_order_delivered` | wms-svc | order-svc, finance-svc, crm-svc | 订单签收通知 |
| `{env}_inventory_updated` | wms-svc | order-svc, report-svc | 库存变更通知 |
| `{env}_payment_completed` | finance-svc | order-svc, crm-svc | 收款完成通知 |

---

## 7. 错误处理规范

### 7.1 内部接口错误码

**错误码规则**：沿用架构规范的6位数字错误码

| 错误码范围 | 服务 | 示例 |
|------------|------|------|
| 100000-109999 | 网关 | 100001-系统繁忙 |
| 200000-209999 | 基础资料服务 | 200101-商品编码已存在 |
| 300000-309999 | 订单服务 | 300101-订单不存在 |
| 400000-409999 | 仓储服务 | 400101-库存不足 |
| 500000-509999 | 财务服务 | 500101-客户信用额度不足 |
| 600000-609999 | 营销服务 | 600101-优惠券已过期 |
| 900000-909999 | 系统服务 | 900101-登录令牌无效 |

**内部接口专用错误码**：

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| 100101 | 服务调用超时 | 重试或降级处理 |
| 100102 | 服务不可用 | 熔断降级 |
| 100103 | 参数校验失败 | 检查请求参数 |
| 100104 | 资源不存在 | 检查资源ID |
| 100105 | 并发冲突 | 重试或提示用户 |

### 7.2 异常处理机制

**Feign调用异常处理**：

```java
@Component
@Slf4j
public class FeignErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();

        if (status >= 400 && status < 500) {
            // 4xx 客户端错误
            return new BusinessException(100103, "请求参数错误");
        } else if (status >= 500) {
            // 5xx 服务端错误
            return new BusinessException(100102, "服务暂不可用，请稍后重试");
        }

        return new Default().decode(methodKey, response);
    }
}
```

**全局异常处理**：

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(100001, "系统繁忙，请稍后重试");
    }
}
```

### 7.3 重试策略

**Feign重试配置**：

```java
@Configuration
public class FeignRetryConfig {

    @Bean
    public Retryer retryer() {
        // 最大重试次数3次，初始间隔100ms，最大间隔1s
        return new Retryer.Default(100, SECONDS.toMillis(1), 3);
    }
}
```

**重试场景说明**：

| 场景 | 是否重试 | 重试次数 | 说明 |
|------|----------|----------|------|
| 网络超时 | 是 | 3次 | 网络抖动导致的超时可重试 |
| 服务不可用 | 是 | 2次 | 服务短暂不可用可重试 |
| 业务异常 | 否 | - | 业务校验失败不应重试 |
| 参数错误 | 否 | - | 请求参数错误不应重试 |

**幂等性保证**：

对于需要重试的接口，必须保证幂等性：
1. 使用唯一请求ID（requestId）
2. 服务端检查requestId是否已处理
3. 已处理的请求直接返回之前的结果

```java
@PostMapping("/inventory/reserve")
public Result<InventoryReserveResultDTO> reserveInventory(
    @RequestHeader("X-Request-Id") String requestId,
    @RequestBody InventoryReserveRequestDTO request) {

    // 检查幂等性
    String cacheKey = "reserve:" + requestId;
    InventoryReserveResultDTO cached = redisCache.get(cacheKey);
    if (cached != null) {
        return Result.success(cached);
    }

    // 执行业务逻辑
    InventoryReserveResultDTO result = inventoryService.reserve(request);

    // 缓存结果
    redisCache.set(cacheKey, result, 24 * 60 * 60);

    return Result.success(result);
}
```

---

## 8. 接口调用示例

### 8.1 Feign Client 使用示例

**定义Feign Client**：

```java
@FeignClient(
    name = "basics-svc",
    contextId = "basicsInternalClient",
    path = "/basics/internal",
    configuration = FeignConfig.class
)
public interface BasicsInternalClient {

    @GetMapping("/products/{id}")
    Result<ProductDTO> getProductById(@PathVariable("id") Long id);

    @PostMapping("/products/batch")
    Result<List<ProductDTO>> batchGetProducts(@RequestBody List<Long> ids);

    @GetMapping("/warehouses/{id}")
    Result<WarehouseDTO> getWarehouseById(@PathVariable("id") Long id);
}
```

**在Service中使用**：

```java
@Service
@Slf4j
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private BasicsInternalClient basicsInternalClient;

    @Autowired
    private CrmInternalClient crmInternalClient;

    public OrderDTO createOrder(OrderCreateRequestDTO request) {
        // 1. 查询客户信息
        Result<CustomerDTO> customerResult = crmInternalClient
            .getCustomerById(request.getCustomerId());
        if (customerResult.getCode() != 200) {
            throw new BusinessException(300102, "客户信息查询失败");
        }
        CustomerDTO customer = customerResult.getData();

        // 2. 批量查询商品信息
        List<Long> skuIds = request.getItems().stream()
            .map(OrderItemCreateDTO::getSkuId)
            .collect(Collectors.toList());

        Result<List<ProductDTO>> productsResult = basicsInternalClient
            .batchGetProducts(skuIds);
        if (productsResult.getCode() != 200) {
            throw new BusinessException(300103, "商品信息查询失败");
        }

        // 3. 构建订单...
        return buildOrder(request, customer, productsResult.getData());
    }
}
```

### 8.2 分布式事务使用示例

**完整示例**：

```java
@Service
@Slf4j
public class OrderServiceImpl implements IOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private WmsInternalClient wmsInternalClient;

    @Autowired
    private CrmInternalClient crmInternalClient;

    /**
     * 创建销售订单（完整流程）
     */
    @GlobalTransactional(
        name = "create-sales-order",
        rollbackFor = Exception.class,
        timeoutMills = 30000
    )
    @Transactional(rollbackFor = Exception.class)
    public OrderDTO createSalesOrder(OrderCreateRequestDTO request) {
        log.info("开始创建销售订单, XID: {}", RootContext.getXID());

        // 1. 校验客户信用额度
        Result<CreditDTO> creditResult = crmInternalClient
            .getCustomerCredit(request.getCustomerId());
        if (creditResult.getData().getAvailableCredit().compareTo(request.getTotalAmount()) < 0) {
            throw new BusinessException(500101, "客户信用额度不足");
        }

        // 2. 冻结信用额度
        CreditDeductRequestDTO creditRequest = new CreditDeductRequestDTO();
        creditRequest.setAmount(request.getTotalAmount());
        creditRequest.setOperateType("FREEZE");
        crmInternalClient.deductCredit(request.getCustomerId(), creditRequest);

        // 3. 创建订单
        OrderEntity order = new OrderEntity();
        order.setOrderNo(generateOrderNo());
        order.setCustomerId(request.getCustomerId());
        order.setWarehouseId(request.getWarehouseId());
        order.setOrderStatus("DRAFT");
        order.setTotalAmount(request.getTotalAmount());
        orderMapper.insert(order);

        // 4. 创建订单明细
        List<OrderItemEntity> items = request.getItems().stream()
            .map(item -> {
                OrderItemEntity entity = new OrderItemEntity();
                entity.setOrderId(order.getId());
                entity.setSkuId(item.getSkuId());
                entity.setQuantity(item.getQuantity());
                entity.setUnitPrice(item.getUnitPrice());
                return entity;
            })
            .collect(Collectors.toList());
        orderItemMapper.insertBatch(items);

        // 5. 预留库存
        InventoryReserveRequestDTO reserveRequest = new InventoryReserveRequestDTO();
        reserveRequest.setOrderId(order.getId());
        reserveRequest.setOrderNo(order.getOrderNo());
        reserveRequest.setWarehouseId(request.getWarehouseId());
        reserveRequest.setItems(items.stream()
            .map(i -> new ReserveItemDTO(i.getSkuId(), i.getQuantity()))
            .collect(Collectors.toList()));

        Result<InventoryReserveResultDTO> reserveResult = wmsInternalClient
            .reserveInventory(reserveRequest);
        if (!reserveResult.getData().getSuccess()) {
            throw new BusinessException(400101, "库存预留失败");
        }

        // 6. 更新订单预留ID
        order.setReserveId(reserveResult.getData().getReserveId());
        order.setOrderStatus("CONFIRMED");
        orderMapper.updateById(order);

        log.info("销售订单创建成功, orderId: {}", order.getId());
        return convertToDTO(order);
    }
}
```

### 8.3 消息发送使用示例

**发送订单创建消息**：

```java
@Service
@Slf4j
public class OrderMessageService {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Value("${erp.rocketmq.topics.order-created}")
    private String orderCreatedTopic;

    /**
     * 发送订单创建消息
     */
    public void sendOrderCreatedMessage(OrderEntity order) {
        OrderCreatedMessage message = new OrderCreatedMessage();
        message.setMessageType("ORDER_CREATED");
        message.setTimestamp(System.currentTimeMillis());
        message.setSource("order-svc");
        message.setTraceId(MDC.get("traceId"));
        message.setOrderId(order.getId());
        message.setOrderNo(order.getOrderNo());
        message.setCustomerId(order.getCustomerId());
        message.setTotalAmount(order.getTotalAmount());
        message.setCreatedAt(order.getCreatedAt().toString());
        message.setCreatedBy(order.getCreatedBy());

        rocketMQTemplate.asyncSend(orderCreatedTopic, message, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                log.info("订单创建消息发送成功: orderId={}, msgId={}",
                    order.getId(), sendResult.getMsgId());
            }

            @Override
            public void onException(Throwable e) {
                log.error("订单创建消息发送失败: orderId={}", order.getId(), e);
            }
        });
    }
}
```

**消费消息**：

```java
@Component
@RocketMQMessageListener(
    topic = "${erp.rocketmq.topics.order-created}",
    consumerGroup = "${erp.rocketmq.consumer-group-prefix}_wms_service_order_consumer"
)
@Slf4j
public class OrderCreatedConsumer implements RocketMQListener<OrderCreatedMessage> {

    @Autowired
    private OutboundService outboundService;

    @Override
    public void onMessage(OrderCreatedMessage message) {
        log.info("收到订单创建消息: orderId={}", message.getOrderId());

        try {
            // 创建出库单
            outboundService.createOutboundFromOrder(message);
        } catch (Exception e) {
            log.error("处理订单创建消息失败: orderId={}", message.getOrderId(), e);
            throw e; // 抛出异常让MQ重试
        }
    }
}
```

---

## 9. 附录

### 9.1 接口清单汇总

| 服务 | 接口数量 | 主要功能 |
|------|----------|----------|
| system-svc | 6 | 用户查询、组织查询、权限校验 |
| basics-svc | 8 | 商品查询、SKU查询、供应商查询、仓库查询、车辆查询 |
| crm-svc | 4 | 客户查询、信用额度查询与扣减 |
| order-svc | 4 | 订单查询、订单状态更新 |
| wms-svc | 6 | 库存查询、库存预留、库存扣减、配送单查询 |
| finance-svc | 4 | 应收查询与创建、应付查询、凭证创建 |
| marketing-svc | 3 | 促销查询、价格计算、优惠券核销 |
| **合计** | **35** | |

### 9.2 DTO清单汇总

| 类别 | DTO名称 | 用途 |
|------|---------|------|
| 基础 | Result<T> | 统一响应结构 |
| 用户 | UserDTO | 用户完整信息 |
| 用户 | UserSimpleDTO | 用户简要信息 |
| 组织 | OrganizationDTO | 组织信息 |
| 组织 | OrganizationTreeDTO | 组织树结构 |
| 商品 | ProductDTO | 商品信息 |
| 商品 | SkuDTO | SKU信息 |
| 客户 | CustomerDTO | 客户信息 |
| 客户 | CreditDTO | 信用额度信息 |
| 订单 | OrderDTO | 订单详情 |
| 订单 | OrderItemDTO | 订单明细 |
| 库存 | InventoryDTO | 库存信息 |
| 库存 | InventoryReserveRequestDTO | 库存预留请求 |
| 库存 | InventoryReserveResultDTO | 库存预留结果 |
| 财务 | ReceivableDTO | 应收账款 |
| 财务 | PayableDTO | 应付账款 |

### 9.3 消息Topic汇总

| Topic | 消息类型 | 生产者 | 消费者 |
|-------|----------|--------|--------|
| `{env}_order_created` | ORDER_CREATED | order-svc | wms-svc, finance-svc, crm-svc |
| `{env}_order_cancelled` | ORDER_CANCELLED | order-svc | wms-svc, finance-svc |
| `{env}_order_shipped` | ORDER_SHIPPED | wms-svc | order-svc, crm-svc |
| `{env}_order_delivered` | ORDER_DELIVERED | wms-svc | order-svc, finance-svc, crm-svc |
| `{env}_inventory_updated` | INVENTORY_UPDATED | wms-svc | order-svc, report-svc |
| `{env}_payment_completed` | PAYMENT_COMPLETED | finance-svc | order-svc, crm-svc |

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本，定义7个服务的35个内部接口 |
