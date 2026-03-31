# wms-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统仓储物流服务

---

## 1. 接口概述

### 1.1 基础路径

| 路径类型 | 前缀 | 说明 |
|----------|------|------|
| 对外接口 | `/wms/v1` | 前端直接调用 |
| 内部接口 | `/wms/internal/v1` | 服务间Feign调用 |

### 1.2 响应格式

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
  "code": 400101,
  "message": "库存不足",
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

### 1.3 分页参数

| 参数名 | 类型 | 默认值 | 说明 |
|--------|------|--------|------|
| page | int | 1 | 页码，从1开始 |
| size | int | 10 | 每页条数，最大100 |
| sort | string | - | 排序字段，如`createdAt,desc` |

### 1.4 错误码范围

| 错误码范围 | 说明 |
|------------|------|
| 400101-400108 | 库存相关错误 |
| 400201-400206 | 入库单相关错误 |
| 400301-400308 | 出库单相关错误 |
| 400401-400404 | 配送单相关错误 |
| 400501-400504 | 盘点单相关错误 |

---

## 2. 入库管理接口

### 2.1 创建入库单

**接口说明**：创建入库单，支持采购入库、退货入库、调拨入库三种类型。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/v1/inbounds` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 是 | 仓库ID |
| inboundType | Integer | 是 | 入库类型（1-采购 2-退货 3-调拨） |
| sourceId | Long | 否 | 来源单据ID |
| sourceNo | String | 否 | 来源单据编号 |
| supplierId | Long | 否 | 供应商ID |
| remark | String | 否 | 备注 |
| items | Array | 是 | 入库明细列表 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| skuId | Long | 是 | SKU ID |
| batchNo | String | 否 | 批次号 |
| productionDate | Date | 否 | 生产日期 |
| expiryDate | Date | 否 | 有效期至 |
| expectQty | Decimal | 是 | 预期数量 |
| unitPrice | Decimal | 否 | 单价 |
| locationCode | String | 否 | 库位编码 |

**请求示例**：

```json
{
  "warehouseId": 5555555555555555555,
  "inboundType": 1,
  "sourceId": 1111111111111111111,
  "sourceNo": "PO20260330001",
  "supplierId": 2222222222222222222,
  "remark": "采购订单PO20260330001入库",
  "items": [
    {
      "skuId": 3333333333333333333,
      "batchNo": "B20260330001",
      "productionDate": "2026-03-30",
      "expiryDate": "2027-03-30",
      "expectQty": 100,
      "unitPrice": 35.00,
      "locationCode": "A-01-01"
    }
  ]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "inboundType": 1,
    "status": 1,
    "totalQty": 100,
    "totalAmount": 3500.00,
    "createdAt": "2026-03-30T10:00:00Z"
  }
}
```

---

### 2.2 查询入库单列表

**接口说明**：分页查询入库单列表。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/inbounds` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| inboundType | Integer | 否 | 入库类型 |
| status | Integer | 否 | 状态 |
| inboundNo | String | 否 | 入库单号（模糊查询） |
| sourceNo | String | 否 | 来源单据编号 |
| startDate | Date | 否 | 开始日期 |
| endDate | Date | 否 | 结束日期 |
| page | Integer | 否 | 页码，默认1 |
| size | Integer | 否 | 每页条数，默认10 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 6666666666666666666,
        "inboundNo": "IN202603300001",
        "warehouseId": 5555555555555555555,
        "warehouseName": "主仓库",
        "inboundType": 1,
        "inboundTypeName": "采购入库",
        "sourceNo": "PO20260330001",
        "status": 4,
        "statusName": "已完成",
        "totalQty": 100,
        "receivedQty": 100,
        "totalAmount": 3500.00,
        "createdAt": "2026-03-30T10:00:00Z",
        "createdByName": "张三"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 2.3 查询入库单详情

**接口说明**：查询入库单完整信息，包含入库明细。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/inbounds/{id}` |
| 认证 | 需要登录 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 入库单ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "inboundType": 1,
    "inboundTypeName": "采购入库",
    "sourceId": 1111111111111111111,
    "sourceNo": "PO20260330001",
    "supplierId": 2222222222222222222,
    "supplierName": "供应商A",
    "status": 4,
    "statusName": "已完成",
    "totalQty": 100,
    "receivedQty": 100,
    "totalAmount": 3500.00,
    "remark": "采购订单入库",
    "createdAt": "2026-03-30T10:00:00Z",
    "createdByName": "张三",
    "completedAt": "2026-03-30T11:00:00Z",
    "items": [
      {
        "id": 7777777777777777777,
        "skuId": 3333333333333333333,
        "skuCode": "P001-500ML",
        "skuName": "可口可乐500ml*24瓶/箱",
        "unit": "箱",
        "batchNo": "B20260330001",
        "productionDate": "2026-03-30",
        "expiryDate": "2027-03-30",
        "expectQty": 100,
        "receivedQty": 100,
        "unitPrice": 35.00,
        "amount": 3500.00,
        "locationCode": "A-01-01"
      }
    ]
  }
}
```

---

### 2.4 修改入库单

**接口说明**：修改入库单信息，仅草稿状态可修改。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/inbounds/{id}` |
| 认证 | 需要登录 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 入库单ID |

**请求参数**：同创建入库单

**响应示例**：

```json
{
  "code": 200,
  "message": "修改成功",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "status": 1
  }
}
```

**错误情况**：

| 错误码 | 说明 |
|--------|------|
| 400201 | 入库单不存在 |
| 400202 | 入库单状态不允许操作 |

---

### 2.5 提交入库单

**接口说明**：提交入库单，状态变更为待收货。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/inbounds/{id}/submit` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "提交成功",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "status": 2,
    "statusName": "待收货"
  }
}
```

---

### 2.6 开始收货

**接口说明**：开始收货作业，状态变更为收货中。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/inbounds/{id}/receive` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| items | Array | 是 | 收货明细列表 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| itemId | Long | 是 | 入库明细ID |
| receivedQty | Decimal | 是 | 本次收货数量 |

**请求示例**：

```json
{
  "items": [
    {
      "itemId": 7777777777777777777,
      "receivedQty": 50
    }
  ]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "收货成功",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "status": 3,
    "statusName": "收货中",
    "receivedQty": 50
  }
}
```

---

### 2.7 完成入库

**接口说明**：确认入库完成，更新库存，状态变更为已完成。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/inbounds/{id}/complete` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "入库完成",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "status": 4,
    "statusName": "已完成",
    "completedAt": "2026-03-30T11:00:00Z"
  }
}
```

---

### 2.8 取消入库单

**接口说明**：取消入库单，仅草稿或待收货状态可取消。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `DELETE /wms/v1/inbounds/{id}` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | String | 否 | 取消原因 |

**响应示例**：

```json
{
  "code": 200,
  "message": "取消成功",
  "data": {
    "id": 6666666666666666666,
    "inboundNo": "IN202603300001",
    "status": 5,
    "statusName": "已取消"
  }
}
```

---

## 3. 出库管理接口

### 3.1 创建出库单

**接口说明**：创建出库单，支持销售出库、调拨出库、报损出库三种类型。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/v1/outbounds` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 是 | 仓库ID |
| outboundType | Integer | 是 | 出库类型（1-销售 2-调拨 3-报损） |
| orderId | Long | 否 | 关联订单ID（销售出库时必填） |
| orderNo | String | 否 | 关联订单编号 |
| customerId | Long | 否 | 客户ID（销售出库时必填） |
| reserveId | Long | 否 | 库存预留ID |
| remark | String | 否 | 备注 |
| items | Array | 是 | 出库明细列表 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| skuId | Long | 是 | SKU ID |
| quantity | Decimal | 是 | 需求数量 |
| batchNo | String | 否 | 批次号（指定批次出库时填写） |

**请求示例**：

```json
{
  "warehouseId": 5555555555555555555,
  "outboundType": 1,
  "orderId": 7777777777777777777,
  "orderNo": "SO20260330001",
  "customerId": 8888888888888888888,
  "reserveId": 9999999999999999999,
  "remark": "销售订单发货",
  "items": [
    {
      "skuId": 3333333333333333333,
      "quantity": 50
    }
  ]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "outboundType": 1,
    "status": 1,
    "totalQty": 50,
    "createdAt": "2026-03-30T10:00:00Z"
  }
}
```

---

### 3.2 查询出库单列表

**接口说明**：分页查询出库单列表。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/outbounds` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| outboundType | Integer | 否 | 出库类型 |
| status | Integer | 否 | 状态 |
| outboundNo | String | 否 | 出库单号（模糊查询） |
| orderNo | String | 否 | 订单编号 |
| customerId | Long | 否 | 客户ID |
| startDate | Date | 否 | 开始日期 |
| endDate | Date | 否 | 结束日期 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1111222233334444555,
        "outboundNo": "OUT202603300001",
        "warehouseName": "主仓库",
        "outboundType": 1,
        "outboundTypeName": "销售出库",
        "orderNo": "SO20260330001",
        "customerName": "客户A",
        "status": 7,
        "statusName": "已送达",
        "totalQty": 50,
        "shippedQty": 50,
        "shippedAt": "2026-03-30T14:00:00Z",
        "createdAt": "2026-03-30T10:00:00Z"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 3.3 查询出库单详情

**接口说明**：查询出库单完整信息，包含出库明细。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/outbounds/{id}` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "outboundType": 1,
    "outboundTypeName": "销售出库",
    "orderId": 7777777777777777777,
    "orderNo": "SO20260330001",
    "customerId": 8888888888888888888,
    "customerName": "客户A",
    "status": 7,
    "statusName": "已送达",
    "totalQty": 50,
    "pickedQty": 50,
    "shippedQty": 50,
    "reserveId": 9999999999999999999,
    "shippedAt": "2026-03-30T14:00:00Z",
    "createdAt": "2026-03-30T10:00:00Z",
    "items": [
      {
        "id": 2222333344445555666,
        "skuId": 3333333333333333333,
        "skuCode": "P001-500ML",
        "skuName": "可口可乐500ml*24瓶/箱",
        "unit": "箱",
        "batchNo": "B20260330001",
        "quantity": 50,
        "pickedQty": 50,
        "shippedQty": 50,
        "locationCode": "A-01-01"
      }
    ]
  }
}
```

---

### 3.4 开始拣货

**接口说明**：开始拣货作业，状态变更为拣货中。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/outbounds/{id}/pick` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| items | Array | 是 | 拣货明细列表 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| itemId | Long | 是 | 出库明细ID |
| pickedQty | Decimal | 是 | 拣货数量 |
| batchNo | String | 否 | 批次号 |
| locationCode | String | 否 | 库位编码 |

**请求示例**：

```json
{
  "items": [
    {
      "itemId": 2222333344445555666,
      "pickedQty": 50,
      "batchNo": "B20260330001",
      "locationCode": "A-01-01"
    }
  ]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "拣货成功",
  "data": {
    "id": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "status": 3,
    "statusName": "拣货中",
    "pickedQty": 50
  }
}
```

---

### 3.5 核对出库

**接口说明**：核对拣货数量，状态变更为待核对。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/outbounds/{id}/verify` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "核对成功",
  "data": {
    "id": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "status": 4,
    "statusName": "待核对"
  }
}
```

---

### 3.6 发货出库

**接口说明**：确认发货，扣减库存，状态变更为已发货。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/outbounds/{id}/ship` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "发货成功",
  "data": {
    "id": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "status": 5,
    "statusName": "已发货",
    "shippedAt": "2026-03-30T14:00:00Z"
  }
}
```

---

### 3.7 取消出库单

**接口说明**：取消出库单，仅草稿或待拣货状态可取消。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `DELETE /wms/v1/outbounds/{id}` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | String | 否 | 取消原因 |

**响应示例**：

```json
{
  "code": 200,
  "message": "取消成功",
  "data": {
    "id": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "status": 8,
    "statusName": "已取消"
  }
}
```

---

## 4. 库存管理接口

### 4.1 查询库存

**接口说明**：多维度查询库存信息。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/inventory` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| skuId | Long | 否 | SKU ID |
| skuCode | String | 否 | SKU编码 |
| skuName | String | 否 | SKU名称（模糊查询） |
| batchNo | String | 否 | 批次号 |
| hasStock | Boolean | 否 | 是否有库存 |
| lowStock | Boolean | 否 | 是否低库存 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1111222233334444555,
        "warehouseId": 5555555555555555555,
        "warehouseName": "主仓库",
        "skuId": 3333333333333333333,
        "skuCode": "P001-500ML",
        "skuName": "可口可乐500ml*24瓶/箱",
        "batchNo": "B20260330001",
        "actualQty": 1000,
        "reservedQty": 200,
        "frozenQty": 0,
        "availableQty": 800,
        "inTransitQty": 100,
        "minStock": 100,
        "maxStock": 2000,
        "costPrice": 35.00,
        "productionDate": "2026-03-30",
        "expiryDate": "2027-03-30",
        "locationCode": "A-01-01",
        "isLowStock": false
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

---

### 4.2 批次库存查询

**接口说明**：按批次查询库存明细。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/inventory/batch` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 是 | 仓库ID |
| skuId | Long | 否 | SKU ID |
| expirySoon | Boolean | 否 | 即将过期 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1111222233334444555,
        "skuId": 3333333333333333333,
        "skuCode": "P001-500ML",
        "skuName": "可口可乐500ml*24瓶/箱",
        "batchNo": "B20260330001",
        "actualQty": 1000,
        "availableQty": 800,
        "productionDate": "2026-03-30",
        "expiryDate": "2027-03-30",
        "daysToExpiry": 365,
        "isExpirySoon": false
      }
    ],
    "total": 1
  }
}
```

---

### 4.3 库存预警列表

**接口说明**：查询库存预警信息。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/inventory/alerts` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| alertType | Integer | 否 | 预警类型（1-低库存 2-缺货 3-超库存 4-效期） |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1111222233334444555,
        "warehouseName": "主仓库",
        "skuCode": "P002-1L",
        "skuName": "农夫山泉1L*12瓶/箱",
        "alertType": 1,
        "alertTypeName": "低库存预警",
        "actualQty": 50,
        "availableQty": 30,
        "minStock": 100,
        "alertLevel": "YELLOW",
        "createdAt": "2026-03-30T10:00:00Z"
      }
    ],
    "total": 1
  }
}
```

---

### 4.4 库存调整

**接口说明**：手动调整库存数量。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/inventory/{id}/adjust` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| adjustType | Integer | 是 | 调整类型（1-增加 2-减少） |
| adjustQty | Decimal | 是 | 调整数量 |
| reason | String | 是 | 调整原因 |

**请求示例**：

```json
{
  "adjustType": 1,
  "adjustQty": 10,
  "reason": "盘点差异调整"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "调整成功",
  "data": {
    "id": 1111222233334444555,
    "beforeQty": 1000,
    "afterQty": 1010,
    "adjustQty": 10
  }
}
```

---

## 5. 配送管理接口

### 5.1 创建配送单

**接口说明**：创建配送单，关联出库单。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/v1/deliveries` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| outboundId | Long | 是 | 出库单ID |
| deliveryPersonId | Long | 否 | 配送员ID |
| deliveryPerson | String | 否 | 配送员姓名 |
| deliveryPhone | String | 否 | 配送员电话 |
| vehicleId | Long | 否 | 车辆ID |
| remark | String | 否 | 备注 |

**请求示例**：

```json
{
  "outboundId": 1111222233334444555,
  "deliveryPersonId": 1234567890123456789,
  "deliveryPerson": "李四",
  "deliveryPhone": "13900139000",
  "vehicleId": 9876543210987654321
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 2222333344445555666,
    "deliveryNo": "DL202603300001",
    "outboundId": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "orderId": 7777777777777777777,
    "orderNo": "SO20260330001",
    "status": 1,
    "statusName": "待发货",
    "createdAt": "2026-03-30T14:00:00Z"
  }
}
```

---

### 5.2 查询配送单列表

**接口说明**：分页查询配送单列表。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/deliveries` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| status | Integer | 否 | 状态 |
| deliveryNo | String | 否 | 配送单号 |
| orderNo | String | 否 | 订单编号 |
| customerId | Long | 否 | 客户ID |
| deliveryPersonId | Long | 否 | 配送员ID |
| startDate | Date | 否 | 开始日期 |
| endDate | Date | 否 | 结束日期 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 2222333344445555666,
        "deliveryNo": "DL202603300001",
        "orderNo": "SO20260330001",
        "customerName": "客户A",
        "destination": "XX市XX区XX路XX号",
        "deliveryPerson": "李四",
        "deliveryPhone": "13900139000",
        "status": 3,
        "statusName": "已送达",
        "totalQty": 50,
        "shippedAt": "2026-03-30T14:30:00Z",
        "deliveredAt": "2026-03-30T16:00:00Z"
      }
    ],
    "total": 1
  }
}
```

---

### 5.3 查询配送单详情

**接口说明**：查询配送单完整信息。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/deliveries/{id}` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 2222333344445555666,
    "deliveryNo": "DL202603300001",
    "outboundId": 1111222233334444555,
    "outboundNo": "OUT202603300001",
    "orderId": 7777777777777777777,
    "orderNo": "SO20260330001",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "customerId": 8888888888888888888,
    "customerName": "客户A",
    "customerPhone": "13800138000",
    "destination": "XX市XX区XX路XX号",
    "deliveryPersonId": 1234567890123456789,
    "deliveryPerson": "李四",
    "deliveryPhone": "13900139000",
    "vehicleId": 9876543210987654321,
    "vehicleNo": "京A12345",
    "status": 3,
    "statusName": "已送达",
    "totalQty": 50,
    "shippedAt": "2026-03-30T14:30:00Z",
    "deliveredAt": "2026-03-30T16:00:00Z",
    "signedQty": 50,
    "signedBy": "王五",
    "signedAt": "2026-03-30T16:00:00Z",
    "createdAt": "2026-03-30T14:00:00Z"
  }
}
```

---

### 5.4 发货配送

**接口说明**：开始配送，状态变更为配送中。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/deliveries/{id}/ship` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "发货成功",
  "data": {
    "id": 2222333344445555666,
    "deliveryNo": "DL202603300001",
    "status": 2,
    "statusName": "配送中",
    "shippedAt": "2026-03-30T14:30:00Z"
  }
}
```

---

### 5.5 签收确认

**接口说明**：确认签收，状态变更为已送达或签收异常。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/deliveries/{id}/confirm` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| signedQty | Decimal | 是 | 签收数量 |
| signedBy | String | 是 | 签收人 |
| signRemark | String | 否 | 签收备注 |
| isException | Boolean | 否 | 是否异常签收 |

**请求示例**：

```json
{
  "signedQty": 50,
  "signedBy": "王五",
  "signRemark": "包装完好，签收确认",
  "isException": false
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "签收成功",
  "data": {
    "id": 2222333344445555666,
    "deliveryNo": "DL202603300001",
    "status": 3,
    "statusName": "已送达",
    "signedQty": 50,
    "signedBy": "王五",
    "signedAt": "2026-03-30T16:00:00Z"
  }
}
```

---

## 6. 库存盘点接口

### 6.1 创建盘点单

**接口说明**：创建库存盘点单。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/v1/stock-checks` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 是 | 仓库ID |
| checkType | Integer | 是 | 盘点类型（1-全盘 2-抽盘 3-循环盘） |
| skuIds | Array | 否 | 盘点SKU列表（抽盘时必填） |
| remark | String | 否 | 备注 |

**请求示例**：

```json
{
  "warehouseId": 5555555555555555555,
  "checkType": 2,
  "skuIds": [3333333333333333333, 3333333333333333334],
  "remark": "月度抽盘"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 3333444455556666777,
    "checkNo": "CK202603300001",
    "warehouseId": 5555555555555555555,
    "warehouseName": "主仓库",
    "checkType": 2,
    "checkTypeName": "抽盘",
    "status": 1,
    "statusName": "待盘点",
    "totalSkuCount": 2,
    "createdAt": "2026-03-30T10:00:00Z"
  }
}
```

---

### 6.2 查询盘点单列表

**接口说明**：分页查询盘点单列表。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/v1/stock-checks` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| status | Integer | 否 | 状态 |
| checkNo | String | 否 | 盘点单号 |
| checkType | Integer | 否 | 盘点类型 |
| startDate | Date | 否 | 开始日期 |
| endDate | Date | 否 | 结束日期 |
| page | Integer | 否 | 页码 |
| size | Integer | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 3333444455556666777,
        "checkNo": "CK202603300001",
        "warehouseName": "主仓库",
        "checkType": 2,
        "checkTypeName": "抽盘",
        "status": 4,
        "statusName": "已完成",
        "totalSkuCount": 2,
        "checkedSkuCount": 2,
        "diffCount": 1,
        "totalBookQty": 200,
        "totalActualQty": 195,
        "totalDiffQty": -5,
        "createdAt": "2026-03-30T10:00:00Z",
        "completedAt": "2026-03-30T12:00:00Z"
      }
    ],
    "total": 1
  }
}
```

---

### 6.3 执行盘点

**接口说明**：执行盘点作业，录入实盘数量。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/stock-checks/{id}/execute` |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| items | Array | 是 | 盘点明细列表 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| itemId | Long | 是 | 盘点明细ID |
| actualQty | Decimal | 是 | 实盘数量 |
| remark | String | 否 | 备注 |

**请求示例**：

```json
{
  "items": [
    {
      "itemId": 4444555566667777888,
      "actualQty": 95,
      "remark": "少5件"
    }
  ]
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "盘点成功",
  "data": {
    "id": 3333444455556666777,
    "checkNo": "CK202603300001",
    "status": 2,
    "statusName": "盘点中",
    "checkedSkuCount": 1
  }
}
```

---

### 6.4 确认盘点

**接口说明**：确认盘点结果，更新库存。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `PUT /wms/v1/stock-checks/{id}/confirm` |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "确认成功",
  "data": {
    "id": 3333444455556666777,
    "checkNo": "CK202603300001",
    "status": 4,
    "statusName": "已完成",
    "completedAt": "2026-03-30T12:00:00Z"
  }
}
```

---

## 7. 内部接口（服务间调用）

### 7.1 查询库存

**接口说明**：服务间查询库存信息。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/internal/v1/inventory` |
| 认证 | 内部调用 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 是 | 仓库ID |
| skuId | Long | 是 | SKU ID |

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

---

### 7.2 预留库存

**接口说明**：订单确认时预留库存。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/internal/v1/inventory/reserve` |
| 认证 | 内部调用 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |
| orderNo | String | 是 | 订单编号 |
| warehouseId | Long | 是 | 仓库ID |
| items | Array | 是 | 预留明细列表 |
| reserveType | Integer | 否 | 预留类型，默认1-订单预留 |
| expireAt | DateTime | 否 | 过期时间 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| skuId | Long | 是 | SKU ID |
| quantity | Decimal | 是 | 预留数量 |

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
  "reserveType": 1,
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
    "reserveNo": "RS202603300001",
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

**错误情况**：

| 错误码 | 说明 |
|--------|------|
| 400101 | 库存不足 |

---

### 7.3 释放库存预留

**接口说明**：订单取消时释放库存预留。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `DELETE /wms/internal/v1/inventory/reserve/{reserveId}` |
| 认证 | 内部调用 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reserveId | Long | 是 | 预留ID |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | String | 否 | 释放原因 |

**响应示例**：

```json
{
  "code": 200,
  "data": true
}
```

---

### 7.4 扣减库存

**接口说明**：发货时扣减库存。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/internal/v1/inventory/deduct` |
| 认证 | 内部调用 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |
| orderNo | String | 是 | 订单编号 |
| warehouseId | Long | 是 | 仓库ID |
| reserveId | Long | 否 | 预留ID |
| items | Array | 是 | 扣减明细列表 |
| deductType | Integer | 否 | 扣减类型，默认1-出库扣减 |

**items 字段**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| skuId | Long | 是 | SKU ID |
| quantity | Decimal | 是 | 扣减数量 |
| batchNo | String | 否 | 批次号 |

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
  "deductType": 1
}
```

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "success": true,
    "deductItems": [
      {
        "skuId": 3333333333333333333,
        "deductQty": 100,
        "success": true
      }
    ]
  }
}
```

---

### 7.5 批量查询库存

**接口说明**：批量查询多个SKU的库存信息。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `POST /wms/internal/v1/inventory/batch` |
| 认证 | 内部调用 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 是 | 仓库ID |
| skuIds | Array | 是 | SKU ID列表 |

**请求示例**：

```json
{
  "warehouseId": 5555555555555555555,
  "skuIds": [3333333333333333333, 3333333333333333334]
}
```

**响应示例**：

```json
{
  "code": 200,
  "data": [
    {
      "skuId": 3333333333333333333,
      "skuCode": "P001-500ML",
      "skuName": "可口可乐500ml*24瓶/箱",
      "totalQty": 1000,
      "availableQty": 800
    },
    {
      "skuId": 3333333333333333334,
      "skuCode": "P002-1L",
      "skuName": "农夫山泉1L*12瓶/箱",
      "totalQty": 500,
      "availableQty": 400
    }
  ]
}
```

---

### 7.6 查询配送单

**接口说明**：服务间查询配送单信息。

**请求信息**：

| 项目 | 值 |
|------|------|
| URL | `GET /wms/internal/v1/deliveries/{id}` |
| 认证 | 内部调用 |

**响应示例**：

```json
{
  "code": 200,
  "data": {
    "id": 2222333344445555666,
    "deliveryNo": "DL202603300001",
    "orderId": 7777777777777777777,
    "orderNo": "SO20260330001",
    "status": 3,
    "statusName": "已送达",
    "destination": "XX市XX区XX路XX号",
    "deliveryPerson": "李四",
    "deliveryPhone": "13900139000"
  }
}
```

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
