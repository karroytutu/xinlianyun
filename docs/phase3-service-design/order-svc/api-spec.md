# order-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统订单管理模块

---

## 1. 接口概述

### 1.1 接口规范说明

**基础路径**：`/order`

**接口分类**：
- **对外接口**：供前端调用，路径格式 `/order/v1/{resource}`
- **内部接口**：供服务间调用，路径格式 `/order/internal/v1/{resource}`

### 1.2 响应格式定义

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

**分页响应**：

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
  "timestamp": "2026-03-30T10:00:00Z"
}
```

### 1.3 错误码规范

**错误码结构**：6位数字，系统码为 30

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 300101 | 订单不存在 | 404 |
| 300102 | 订单状态不允许操作 | 400 |
| 300103 | 订单明细为空 | 400 |
| 300104 | 订单金额计算错误 | 400 |
| 300105 | 客户信用额度不足 | 400 |
| 300106 | 商品库存不足 | 400 |
| 300107 | 订单号已存在 | 400 |
| 300108 | 订单已存在关联数据 | 400 |
| 300201 | 采购订单不存在 | 404 |
| 300202 | 采购订单状态不允许操作 | 400 |
| 300301 | 退货单不存在 | 404 |
| 300302 | 退货单状态不允许操作 | 400 |
| 300303 | 退货数量超过可退数量 | 400 |

---

## 2. 销售订单管理接口

### 2.1 销售订单列表查询

**接口说明**：分页查询销售订单列表

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/sales-orders` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| orderNo | string | 否 | 订单号（模糊查询） |
| customerId | long | 否 | 客户ID |
| customerName | string | 否 | 客户名称（模糊查询） |
| salespersonId | long | 否 | 销售员ID |
| warehouseId | long | 否 | 仓库ID |
| orderStatus | int | 否 | 订单状态 |
| paymentStatus | int | 否 | 支付状态 |
| deliveryStatus | int | 否 | 配送状态 |
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |
| source | int | 否 | 订单来源 |

**请求示例**：

```
GET /order/v1/sales-orders?page=1&size=10&customerName=超市&orderStatus=3
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "orderNo": "SO202603300001",
        "customerId": 1111111111111111111,
        "customerName": "幸福超市",
        "salespersonId": 2222222222222222222,
        "salespersonName": "张三",
        "warehouseId": 3333333333333333333,
        "warehouseName": "主仓库",
        "orderDate": "2026-03-30",
        "orderStatus": 3,
        "orderStatusName": "已确认",
        "paymentStatus": 1,
        "paymentStatusName": "未支付",
        "deliveryStatus": 1,
        "deliveryStatusName": "待配送",
        "itemCount": 5,
        "totalQuantity": 100,
        "orderAmount": 5000.00,
        "discountAmount": 200.00,
        "actualAmount": 4800.00,
        "paidAmount": 0,
        "receivableAmount": 4800.00,
        "receiverName": "李四",
        "receiverPhone": "13800138000",
        "createdAt": "2026-03-30T09:00:00Z"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  }
}
```

---

### 2.2 销售订单详情查询

**接口说明**：查询单个销售订单详细信息（含明细）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/sales-orders/{id}` |
| 方法 | GET |
| 认证 | 需要登录 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 订单ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "orderNo": "SO202603300001",
    "customerId": 1111111111111111111,
    "customerName": "幸福超市",
    "salespersonId": 2222222222222222222,
    "salespersonName": "张三",
    "warehouseId": 3333333333333333333,
    "warehouseName": "主仓库",
    "orderDate": "2026-03-30",
    "orderStatus": 3,
    "orderStatusName": "已确认",
    "paymentStatus": 1,
    "paymentStatusName": "未支付",
    "deliveryStatus": 1,
    "deliveryStatusName": "待配送",
    "itemCount": 2,
    "totalQuantity": 100,
    "orderAmount": 5000.00,
    "discountAmount": 200.00,
    "actualAmount": 4800.00,
    "paidAmount": 0,
    "receivableAmount": 4800.00,
    "deliveryFee": 0,
    "receiverName": "李四",
    "receiverPhone": "13800138000",
    "receiverAddress": "杭州市西湖区文三路100号",
    "province": "浙江省",
    "city": "杭州市",
    "district": "西湖区",
    "expectedDeliveryDate": "2026-04-01",
    "approvalStatus": 1,
    "source": 1,
    "sourceName": "PC端",
    "remark": "加急订单",
    "createdAt": "2026-03-30T09:00:00Z",
    "createdBy": 2222222222222222222,
    "createdByName": "张三",
    "items": [
      {
        "id": 4444444444444444444,
        "orderId": 1234567890123456789,
        "orderNo": "SO202603300001",
        "itemNo": 1,
        "productId": 5555555555555555555,
        "productCode": "P001",
        "productName": "可口可乐",
        "skuId": 6666666666666666666,
        "skuCode": "P001-500ml",
        "skuName": "可口可乐500ml",
        "spec": "500ml/瓶",
        "unit": "瓶",
        "barcode": "6901234567890",
        "quantity": 50,
        "unitPrice": 50.00,
        "costPrice": 35.00,
        "minPrice": 40.00,
        "discountRate": 0,
        "discountAmount": 0,
        "amount": 2500.00,
        "deliveredQuantity": 0,
        "returnedQuantity": 0,
        "isGift": 0
      },
      {
        "id": 4444444444444444445,
        "orderId": 1234567890123456789,
        "orderNo": "SO202603300001",
        "itemNo": 2,
        "productId": 5555555555555555556,
        "productCode": "P002",
        "productName": "百事可乐",
        "skuId": 6666666666666666667,
        "skuCode": "P002-500ml",
        "skuName": "百事可乐500ml",
        "spec": "500ml/瓶",
        "unit": "瓶",
        "barcode": "6901234567891",
        "quantity": 50,
        "unitPrice": 50.00,
        "costPrice": 35.00,
        "minPrice": 40.00,
        "discountRate": 0,
        "discountAmount": 0,
        "amount": 2500.00,
        "deliveredQuantity": 0,
        "returnedQuantity": 0,
        "isGift": 0
      }
    ]
  }
}
```

---

### 2.3 销售订单创建

**接口说明**：创建新的销售订单

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /order/v1/sales-orders` |
| 方法 | POST |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "customerId": 1111111111111111111,
  "salespersonId": 2222222222222222222,
  "warehouseId": 3333333333333333333,
  "orderDate": "2026-03-30",
  "expectedDeliveryDate": "2026-04-01",
  "receiverName": "李四",
  "receiverPhone": "13800138000",
  "province": "浙江省",
  "city": "杭州市",
  "district": "西湖区",
  "receiverAddress": "文三路100号",
  "remark": "加急订单",
  "items": [
    {
      "skuId": 6666666666666666666,
      "quantity": 50,
      "unitPrice": 50.00,
      "discountRate": 0
    },
    {
      "skuId": 6666666666666666667,
      "quantity": 50,
      "unitPrice": 50.00,
      "discountRate": 0
    }
  ]
}
```

**请求字段说明**：

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | long | 是 | 客户ID |
| salespersonId | long | 否 | 销售员ID，默认当前用户 |
| warehouseId | long | 是 | 仓库ID |
| orderDate | string | 否 | 订单日期，默认当天 |
| expectedDeliveryDate | string | 否 | 预计送达日期 |
| receiverName | string | 否 | 收货人姓名，默认客户联系人 |
| receiverPhone | string | 否 | 收货人电话 |
| province | string | 否 | 省份 |
| city | string | 否 | 城市 |
| district | string | 否 | 区县 |
| receiverAddress | string | 否 | 详细地址 |
| remark | string | 否 | 备注 |
| items | array | 是 | 订单明细列表 |
| items[].skuId | long | 是 | SKU ID |
| items[].quantity | decimal | 是 | 数量 |
| items[].unitPrice | decimal | 是 | 单价 |
| items[].discountRate | decimal | 否 | 折扣率，默认0 |
| items[].isGift | int | 否 | 是否赠品，默认0 |

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1234567890123456789,
    "orderNo": "SO202603300001"
  }
}
```

---

### 2.4 销售订单更新

**接口说明**：更新销售订单信息（仅草稿状态可更新）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/sales-orders/{id}` |
| 方法 | PUT |
| 认证 | 需要登录 |
| Content-Type | application/json |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 订单ID |

**请求体**：

```json
{
  "warehouseId": 3333333333333333334,
  "expectedDeliveryDate": "2026-04-02",
  "receiverName": "王五",
  "receiverPhone": "13900139000",
  "remark": "修改收货人",
  "items": [
    {
      "skuId": 6666666666666666666,
      "quantity": 60,
      "unitPrice": 50.00
    },
    {
      "skuId": 6666666666666666667,
      "quantity": 40,
      "unitPrice": 50.00
    }
  ]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "更新成功",
  "data": null
}
```

---

### 2.5 销售订单删除

**接口说明**：删除销售订单（仅草稿状态可删除）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `DELETE /order/v1/sales-orders/{id}` |
| 方法 | DELETE |
| 认证 | 需要登录 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 订单ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 2.6 提交订单

**接口说明**：提交销售订单（草稿→已提交）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/sales-orders/{id}/submit` |
| 方法 | PUT |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "提交成功",
  "data": {
    "orderId": 1234567890123456789,
    "orderNo": "SO202603300001",
    "orderStatus": 2,
    "approvalStatus": 1
  }
}
```

**业务规则**：
- 订单状态必须为"草稿"
- 校验订单明细不为空
- 校验客户状态为"正式客户"
- 校验客户信用额度是否充足
- 若存在低于最低价的商品，设置审批状态为"待审批"

---

### 2.7 确认订单

**接口说明**：确认销售订单（已提交→已确认）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/sales-orders/{id}/confirm` |
| 方法 | PUT |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "确认成功",
  "data": null
}
```

**业务规则**：
- 订单状态必须为"已提交"
- 若审批状态为"待审批"，需要先审批通过
- 确认后触发库存预留（调用 wms-svc）
- 发送订单确认消息

---

### 2.8 取消订单

**接口说明**：取消销售订单

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/sales-orders/{id}/cancel` |
| 方法 | PUT |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "cancelReason": "客户取消订单"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "取消成功",
  "data": null
}
```

**业务规则**：
- 草稿/已提交状态：直接取消
- 已确认/仓库处理中状态：需要审批，释放库存和信用额度
- 已发货状态：不允许取消

---

### 2.9 审批订单

**接口说明**：审批销售订单

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/sales-orders/{id}/approve` |
| 方法 | PUT |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "approved": true,
  "remark": "同意低价销售"
}
```

**请求字段说明**：

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| approved | boolean | 是 | 是否通过 |
| remark | string | 否 | 审批备注 |

**响应示例**：

```json
{
  "code": 200,
  "message": "审批成功",
  "data": null
}
```

---

### 2.10 订单统计

**接口说明**：统计销售订单数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/sales-orders/statistics` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | string | 是 | 统计类型：daily/monthly/customer/salesperson |
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "totalOrders": 150,
    "totalAmount": 750000.00,
    "totalActualAmount": 720000.00,
    "avgOrderAmount": 5000.00,
    "statusDistribution": {
      "draft": 10,
      "submitted": 5,
      "confirmed": 20,
      "inWarehouse": 15,
      "shipped": 30,
      "delivered": 40,
      "completed": 25,
      "cancelled": 5
    }
  }
}
```

---

## 3. 采购订单管理接口

### 3.1 采购订单列表查询

**接口说明**：分页查询采购订单列表

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/purchase-orders` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| orderNo | string | 否 | 采购单号 |
| supplierId | long | 否 | 供应商ID |
| supplierName | string | 否 | 供应商名称 |
| warehouseId | long | 否 | 仓库ID |
| orderStatus | int | 否 | 订单状态 |
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456790,
        "orderNo": "PO202603300001",
        "supplierId": 1111111111111111112,
        "supplierName": "XX供应商",
        "warehouseId": 3333333333333333333,
        "warehouseName": "主仓库",
        "buyerId": 2222222222222222222,
        "buyerName": "张三",
        "orderDate": "2026-03-30",
        "orderStatus": 3,
        "orderStatusName": "已确认",
        "paymentStatus": 1,
        "paymentStatusName": "未支付",
        "itemCount": 3,
        "totalQuantity": 500,
        "orderAmount": 25000.00,
        "actualAmount": 25000.00,
        "paidAmount": 0,
        "payableAmount": 25000.00,
        "createdAt": "2026-03-30T09:00:00Z"
      }
    ],
    "total": 30,
    "size": 10,
    "current": 1,
    "pages": 3
  }
}
```

---

### 3.2 采购订单详情查询

**接口说明**：查询单个采购订单详细信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/purchase-orders/{id}` |
| 方法 | GET |
| 认证 | 需要登录 |

**响应示例**：包含采购订单主表信息和明细列表

---

### 3.3 采购订单创建

**接口说明**：创建新的采购订单

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /order/v1/purchase-orders` |
| 方法 | POST |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "supplierId": 1111111111111111112,
  "warehouseId": 3333333333333333333,
  "orderDate": "2026-03-30",
  "expectedArrivalDate": "2026-04-02",
  "remark": "补货采购",
  "items": [
    {
      "skuId": 6666666666666666666,
      "quantity": 200,
      "unitPrice": 35.00
    },
    {
      "skuId": 6666666666666666667,
      "quantity": 300,
      "unitPrice": 35.00
    }
  ]
}
```

---

### 3.4 采购订单更新

**接口说明**：更新采购订单信息（仅草稿状态可更新）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/purchase-orders/{id}` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

### 3.5 采购订单删除

**接口说明**：删除采购订单（仅草稿状态可删除）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `DELETE /order/v1/purchase-orders/{id}` |
| 方法 | DELETE |
| 认证 | 需要登录 |

---

### 3.6 提交采购订单

**接口说明**：提交采购订单（草稿→已提交）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/purchase-orders/{id}/submit` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

### 3.7 确认采购订单

**接口说明**：确认采购订单（已提交→已确认）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/purchase-orders/{id}/confirm` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

### 3.8 取消采购订单

**接口说明**：取消采购订单

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/purchase-orders/{id}/cancel` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

## 4. 退换货管理接口

### 4.1 退换货列表查询

**接口说明**：分页查询退换货列表

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/returns` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| returnNo | string | 否 | 退货单号 |
| customerId | long | 否 | 客户ID |
| originalOrderNo | string | 否 | 原订单号 |
| returnType | int | 否 | 退货类型：1-退货 2-换货 |
| returnStatus | int | 否 | 退货状态 |
| startDate | string | 否 | 开始日期 |
| endDate | string | 否 | 结束日期 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456791,
        "returnNo": "RT202603300001",
        "returnType": 1,
        "returnTypeName": "退货",
        "originalOrderId": 1234567890123456789,
        "originalOrderNo": "SO202603300001",
        "customerId": 1111111111111111111,
        "customerName": "幸福超市",
        "returnStatus": 1,
        "returnStatusName": "待审核",
        "returnAmount": 500.00,
        "refundAmount": 0,
        "applyTime": "2026-03-30T10:00:00Z",
        "returnReason": "商品破损"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 4.2 退换货详情查询

**接口说明**：查询单个退换货详细信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/v1/returns/{id}` |
| 方法 | GET |
| 认证 | 需要登录 |

---

### 4.3 创建退货申请

**接口说明**：创建退货申请

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /order/v1/returns` |
| 方法 | POST |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "returnType": 1,
  "originalOrderId": 1234567890123456789,
  "warehouseId": 3333333333333333333,
  "returnReason": "商品破损，客户拒收",
  "items": [
    {
      "orderItemId": 4444444444444444444,
      "skuId": 6666666666666666666,
      "quantity": 10,
      "unitPrice": 50.00,
      "amount": 500.00
    }
  ]
}
```

---

### 4.4 审核退货申请

**接口说明**：审核退货申请

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/returns/{id}/approve` |
| 方法 | PUT |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "approved": true,
  "remark": "同意退货"
}
```

---

### 4.5 确认退货入库

**接口说明**：确认退货商品入库

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/returns/{id}/receive` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

### 4.6 完成退货

**接口说明**：完成退货流程

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/v1/returns/{id}/complete` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

## 5. 内部接口（Feign Client）

### 5.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/order/internal/v1/sales-orders/{id}` | 查询销售订单详情 |
| 2 | POST | `/order/internal/v1/sales-orders/batch` | 批量查询销售订单 |
| 3 | PUT | `/order/internal/v1/sales-orders/{id}/status` | 更新订单状态 |
| 4 | PUT | `/order/internal/v1/sales-orders/{id}/delivery-status` | 更新配送状态 |
| 5 | PUT | `/order/internal/v1/sales-orders/{id}/payment` | 更新支付信息 |
| 6 | GET | `/order/internal/v1/purchase-orders/{id}` | 查询采购订单详情 |
| 7 | PUT | `/order/internal/v1/purchase-orders/{id}/receive` | 更新采购入库信息 |

### 5.2 查询销售订单详情

**接口说明**：根据ID查询销售订单信息（供 wms-svc、finance-svc 等调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /order/internal/v1/sales-orders/{id}` |
| 方法 | GET |

**Feign Client 定义**：

```java
@FeignClient(name = "order-svc", contextId = "orderInternalClient")
public interface OrderInternalClient {

    /**
     * 根据ID查询销售订单
     * @param id 订单ID
     * @return 订单信息
     */
    @GetMapping("/order/internal/v1/sales-orders/{id}")
    Result<SalesOrderDTO> getSalesOrderById(@PathVariable("id") Long id);
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "orderNo": "SO202603300001",
    "customerId": 1111111111111111111,
    "customerName": "幸福超市",
    "warehouseId": 3333333333333333333,
    "warehouseName": "主仓库",
    "orderStatus": 3,
    "paymentStatus": 1,
    "deliveryStatus": 1,
    "actualAmount": 4800.00,
    "paidAmount": 0,
    "receivableAmount": 4800.00,
    "items": [
      {
        "skuId": 6666666666666666666,
        "skuCode": "P001-500ml",
        "quantity": 50,
        "unitPrice": 50.00,
        "amount": 2500.00
      }
    ]
  }
}
```

---

### 5.3 批量查询销售订单

**接口说明**：批量查询销售订单信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /order/internal/v1/sales-orders/batch` |
| 方法 | POST |
| Content-Type | application/json |

**Feign Client 定义**：

```java
/**
 * 批量查询销售订单
 * @param ids 订单ID列表
 * @return 订单列表
 */
@PostMapping("/order/internal/v1/sales-orders/batch")
Result<List<SalesOrderDTO>> batchGetSalesOrders(@RequestBody List<Long> ids);
```

**请求体**：

```json
[1234567890123456789, 1234567890123456790]
```

---

### 5.4 更新订单状态

**接口说明**：更新销售订单状态（供 wms-svc 调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/internal/v1/sales-orders/{id}/status` |
| 方法 | PUT |
| Content-Type | application/json |

**Feign Client 定义**：

```java
/**
 * 更新订单状态
 * @param id 订单ID
 * @param dto 状态更新请求
 * @return 更新结果
 */
@PutMapping("/order/internal/v1/sales-orders/{id}/status")
Result<Void> updateOrderStatus(
    @PathVariable("id") Long id,
    @RequestBody OrderStatusUpdateDTO dto
);
```

**请求体**：

```json
{
  "orderStatus": 5,
  "remark": "仓库已发货"
}
```

---

### 5.5 更新配送状态

**接口说明**：更新订单配送状态（供 wms-svc 调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/internal/v1/sales-orders/{id}/delivery-status` |
| 方法 | PUT |
| Content-Type | application/json |

**请求体**：

```json
{
  "deliveryStatus": 3,
  "actualDeliveryTime": "2026-04-01T14:00:00Z",
  "remark": "客户已签收"
}
```

---

### 5.6 更新支付信息

**接口说明**：更新订单支付信息（供 finance-svc 调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /order/internal/v1/sales-orders/{id}/payment` |
| 方法 | PUT |
| Content-Type | application/json |

**请求体**：

```json
{
  "paidAmount": 3000.00,
  "paymentStatus": 2,
  "remark": "客户支付3000元"
}
```

---

## 6. 公共 DTO 定义

### 6.1 SalesOrderDTO

```java
@Data
public class SalesOrderDTO {
    private Long id;
    private String orderNo;
    private Long customerId;
    private String customerName;
    private Long salespersonId;
    private String salespersonName;
    private Long warehouseId;
    private String warehouseName;
    private LocalDate orderDate;
    private Integer orderStatus;
    private String orderStatusName;
    private Integer paymentStatus;
    private String paymentStatusName;
    private Integer deliveryStatus;
    private String deliveryStatusName;
    private Integer itemCount;
    private BigDecimal totalQuantity;
    private BigDecimal orderAmount;
    private BigDecimal discountAmount;
    private BigDecimal actualAmount;
    private BigDecimal paidAmount;
    private BigDecimal receivableAmount;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String province;
    private String city;
    private String district;
    private LocalDate expectedDeliveryDate;
    private LocalDateTime actualDeliveryTime;
    private Integer approvalStatus;
    private Integer source;
    private String remark;
    private LocalDateTime createdAt;
    private List<SalesOrderItemDTO> items;
}
```

### 6.2 SalesOrderItemDTO

```java
@Data
public class SalesOrderItemDTO {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Integer itemNo;
    private Long productId;
    private String productCode;
    private String productName;
    private Long skuId;
    private String skuCode;
    private String skuName;
    private String spec;
    private String unit;
    private String barcode;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal costPrice;
    private BigDecimal minPrice;
    private BigDecimal discountRate;
    private BigDecimal discountAmount;
    private BigDecimal amount;
    private BigDecimal deliveredQuantity;
    private BigDecimal returnedQuantity;
    private Integer isGift;
}
```

### 6.3 SalesOrderCreateDTO

```java
@Data
public class SalesOrderCreateDTO {
    
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    private Long salespersonId;
    
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;
    
    private LocalDate orderDate;
    
    private LocalDate expectedDeliveryDate;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String province;
    
    private String city;
    
    private String district;
    
    private String receiverAddress;
    
    private String remark;
    
    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<SalesOrderItemCreateDTO> items;
}
```

### 6.4 SalesOrderItemCreateDTO

```java
@Data
public class SalesOrderItemCreateDTO {
    
    @NotNull(message = "SKU ID不能为空")
    private Long skuId;
    
    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.01", message = "数量必须大于0")
    private BigDecimal quantity;
    
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    private BigDecimal unitPrice;
    
    private BigDecimal discountRate = BigDecimal.ZERO;
    
    private Integer isGift = 0;
}
```

### 6.5 OrderStatusUpdateDTO

```java
@Data
public class OrderStatusUpdateDTO {
    
    @NotNull(message = "订单状态不能为空")
    private Integer orderStatus;
    
    private String remark;
}
```

### 6.6 PurchaseOrderDTO

```java
@Data
public class PurchaseOrderDTO {
    private Long id;
    private String orderNo;
    private Long supplierId;
    private String supplierName;
    private Long warehouseId;
    private String warehouseName;
    private Long buyerId;
    private String buyerName;
    private LocalDate orderDate;
    private LocalDate expectedArrivalDate;
    private Integer orderStatus;
    private String orderStatusName;
    private Integer paymentStatus;
    private String paymentStatusName;
    private Integer itemCount;
    private BigDecimal totalQuantity;
    private BigDecimal orderAmount;
    private BigDecimal taxAmount;
    private BigDecimal actualAmount;
    private BigDecimal paidAmount;
    private BigDecimal payableAmount;
    private BigDecimal receivedQuantity;
    private String remark;
    private LocalDateTime createdAt;
    private List<PurchaseOrderItemDTO> items;
}
```

### 6.7 ReturnOrderDTO

```java
@Data
public class ReturnOrderDTO {
    private Long id;
    private String returnNo;
    private Integer returnType;
    private String returnTypeName;
    private Long originalOrderId;
    private String originalOrderNo;
    private Long customerId;
    private String customerName;
    private Long warehouseId;
    private String warehouseName;
    private Integer returnStatus;
    private String returnStatusName;
    private String returnReason;
    private BigDecimal returnAmount;
    private BigDecimal refundAmount;
    private Integer refundStatus;
    private LocalDateTime applyTime;
    private LocalDateTime approvalTime;
    private LocalDateTime receiveTime;
    private LocalDateTime completeTime;
    private String remark;
}
```

---

## 7. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [数据模型设计](./data-model.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
