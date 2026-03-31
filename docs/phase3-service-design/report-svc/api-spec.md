# report-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-31
> **适用范围**：快消品供应链ERP系统报表服务

---

## 1. 接口概述

### 1.1 接口规范说明

**基础路径**：`/report`

**接口分类**：
- **对外接口**：供前端调用，路径格式 `/report/v1/{resource}`
- **内部接口**：供服务间调用，路径格式 `/report/internal/v1/{resource}`

### 1.2 响应格式定义

**成功响应**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2026-03-31T10:00:00Z"
}
```

**失败响应**：

```json
{
  "code": 800101,
  "message": "报表模板不存在",
  "data": null,
  "timestamp": "2026-03-31T10:00:00Z"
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
  "timestamp": "2026-03-31T10:00:00Z"
}
```

### 1.3 错误码规范

**错误码结构**：6位数字，系统码为 80

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 800101 | 报表模板不存在 | 404 |
| 800102 | 报表模板编码已存在 | 409 |
| 800103 | 报表查询参数无效 | 400 |
| 800104 | 报表数据缓存不存在 | 404 |
| 800105 | 报表任务执行失败 | 500 |
| 800106 | 数据源服务不可用 | 503 |
| 800201 | 库存报表查询失败 | 500 |
| 800202 | 库存预警数据获取失败 | 500 |
| 800203 | 库存周转数据计算失败 | 500 |
| 800301 | 财务报表查询失败 | 500 |
| 800302 | 应收账龄数据获取失败 | 500 |
| 800303 | 应付账龄数据获取失败 | 500 |
| 800401 | 运营数据聚合失败 | 500 |
| 800402 | Dashboard数据获取失败 | 500 |
| 800501 | 数据聚合超时 | 504 |
| 800502 | 缓存刷新失败 | 500 |

---

## 2. 销售报表接口

### 2.1 销售日报

**接口说明**：查询每日销售数据汇总

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/sales/daily` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| date | string | 否 | 查询日期，默认当天 |
| salespersonId | long | 否 | 销售员ID |
| warehouseId | long | 否 | 仓库ID |
| customerId | long | 否 | 客户ID |

**请求示例**：

```
GET /report/v1/sales/daily?date=2026-03-31&warehouseId=123
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "reportDate": "2026-03-31",
    "summary": {
      "orderCount": 50,
      "totalAmount": 150000.00,
      "totalQuantity": 5000,
      "customerCount": 30,
      "avgOrderAmount": 3000.00
    },
    "byHour": [
      {"hour": 8, "orderCount": 5, "amount": 15000.00},
      {"hour": 9, "orderCount": 8, "amount": 24000.00},
      {"hour": 10, "orderCount": 12, "amount": 36000.00}
    ],
    "byCustomer": [
      {"customerId": 1001, "customerName": "幸福超市", "orderCount": 3, "amount": 25000.00},
      {"customerId": 1002, "customerName": "天天便利店", "orderCount": 2, "amount": 18000.00}
    ],
    "topProducts": [
      {"productId": 2001, "productName": "可口可乐500ml", "quantity": 500, "amount": 25000.00},
      {"productId": 2002, "productName": "百事可乐500ml", "quantity": 400, "amount": 20000.00}
    ],
    "generatedAt": "2026-03-31T06:00:00Z"
  }
}
```

---

### 2.2 销售月报

**接口说明**：查询月度销售数据汇总

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/sales/monthly` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| year | int | 否 | 年份，默认当前年 |
| month | int | 否 | 月份，默认当前月 |
| salespersonId | long | 否 | 销售员ID |
| warehouseId | long | 否 | 仓库ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "reportMonth": "2026-03",
    "summary": {
      "orderCount": 1200,
      "totalAmount": 4500000.00,
      "totalQuantity": 150000,
      "customerCount": 150,
      "avgOrderAmount": 3750.00,
      "growthRate": 15.5
    },
    "byWeek": [
      {"week": 1, "orderCount": 280, "amount": 1050000.00},
      {"week": 2, "orderCount": 310, "amount": 1162500.00},
      {"week": 3, "orderCount": 295, "amount": 1106250.00},
      {"week": 4, "orderCount": 315, "amount": 1181250.00}
    ],
    "bySalesperson": [
      {"salespersonId": 1001, "salespersonName": "张三", "orderCount": 150, "amount": 562500.00},
      {"salespersonId": 1002, "salespersonName": "李四", "orderCount": 120, "amount": 450000.00}
    ],
    "topCustomers": [
      {"customerId": 2001, "customerName": "幸福超市", "orderCount": 45, "amount": 225000.00},
      {"customerId": 2002, "customerName": "天天便利店", "orderCount": 38, "amount": 190000.00}
    ],
    "topProducts": [
      {"productId": 3001, "productName": "可口可乐500ml", "quantity": 15000, "amount": 750000.00}
    ]
  }
}
```

---

### 2.3 客户销售排行

**接口说明**：按销售额查询客户排名

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/sales/ranking/customers` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| limit | int | 否 | 返回条数，默认10，最大100 |
| sortField | string | 否 | 排序字段：amount/quantity/orderCount，默认amount |
| sortOrder | string | 否 | 排序方向：asc/desc，默认desc |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "ranking": [
      {
        "rank": 1,
        "customerId": 1001,
        "customerName": "幸福超市",
        "orderCount": 45,
        "totalQuantity": 5000,
        "totalAmount": 250000.00,
        "avgOrderAmount": 5555.56,
        "growthRate": 12.5
      },
      {
        "rank": 2,
        "customerId": 1002,
        "customerName": "天天便利店",
        "orderCount": 38,
        "totalQuantity": 4200,
        "totalAmount": 210000.00,
        "avgOrderAmount": 5526.32,
        "growthRate": 8.3
      }
    ]
  }
}
```

---

### 2.4 商品销售排行

**接口说明**：按销售额查询商品排名

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/sales/ranking/products` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| categoryId | long | 否 | 商品分类ID |
| limit | int | 否 | 返回条数，默认10 |
| sortField | string | 否 | 排序字段：amount/quantity，默认amount |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "ranking": [
      {
        "rank": 1,
        "productId": 2001,
        "productCode": "P001",
        "productName": "可口可乐500ml",
        "categoryName": "饮料",
        "quantity": 15000,
        "totalAmount": 750000.00,
        "orderCount": 500,
        "avgPrice": 50.00
      },
      {
        "rank": 2,
        "productId": 2002,
        "productCode": "P002",
        "productName": "百事可乐500ml",
        "categoryName": "饮料",
        "quantity": 12000,
        "totalAmount": 600000.00,
        "orderCount": 400,
        "avgPrice": 50.00
      }
    ]
  }
}
```

---

### 2.5 销售员业绩统计

**接口说明**：查询销售员业绩数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/sales/salesperson-performance` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| organizationId | long | 否 | 组织机构ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "performance": [
      {
        "salespersonId": 1001,
        "salespersonName": "张三",
        "organizationName": "销售一部",
        "orderCount": 150,
        "totalAmount": 562500.00,
        "totalQuantity": 18750,
        "customerCount": 35,
        "newCustomerCount": 5,
        "completionRate": 112.5,
        "avgOrderAmount": 3750.00
      },
      {
        "salespersonId": 1002,
        "salespersonName": "李四",
        "organizationName": "销售一部",
        "orderCount": 120,
        "totalAmount": 450000.00,
        "totalQuantity": 15000,
        "customerCount": 28,
        "newCustomerCount": 3,
        "completionRate": 90.0,
        "avgOrderAmount": 3750.00
      }
    ]
  }
}
```

---

### 2.6 销售趋势分析

**接口说明**：查询销售趋势数据（支持日/周/月粒度）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/sales/trend` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| granularity | string | 否 | 粒度：day/week/month，默认day |
| warehouseId | long | 否 | 仓库ID |
| customerId | long | 否 | 客户ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "granularity": "day",
    "trend": [
      {"date": "2026-03-01", "orderCount": 45, "amount": 135000.00, "quantity": 4500},
      {"date": "2026-03-02", "orderCount": 52, "amount": 156000.00, "quantity": 5200},
      {"date": "2026-03-03", "orderCount": 38, "amount": 114000.00, "quantity": 3800}
    ],
    "comparison": {
      "currentPeriod": {"totalAmount": 4500000.00, "orderCount": 1200},
      "previousPeriod": {"totalAmount": 3900000.00, "orderCount": 1050},
      "growthRate": 15.38
    }
  }
}
```

---

## 3. 库存报表接口

### 3.1 库存统计表

**接口说明**：查询库存统计数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/inventory/statistics` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | long | 否 | 仓库ID，不传查询全部 |
| categoryId | long | 否 | 商品分类ID |
| productCode | string | 否 | 商品编码（模糊查询） |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "summary": {
      "totalSkus": 1500,
      "totalQuantity": 500000,
      "totalAmount": 15000000.00,
      "alertCount": 25
    },
    "byWarehouse": [
      {
        "warehouseId": 1001,
        "warehouseName": "主仓库",
        "skuCount": 1200,
        "totalQuantity": 400000,
        "totalAmount": 12000000.00,
        "alertCount": 20
      },
      {
        "warehouseId": 1002,
        "warehouseName": "分仓库",
        "skuCount": 300,
        "totalQuantity": 100000,
        "totalAmount": 3000000.00,
        "alertCount": 5
      }
    ],
    "byCategory": [
      {
        "categoryId": 2001,
        "categoryName": "饮料",
        "skuCount": 500,
        "totalQuantity": 200000,
        "totalAmount": 6000000.00
      }
    ],
    "generatedAt": "2026-03-31T10:00:00Z"
  }
}
```

---

### 3.2 库存预警报表

**接口说明**：查询库存预警数据（实时查询）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/inventory/alerts` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | long | 否 | 仓库ID |
| alertType | string | 否 | 预警类型：low/overdue/all，默认all |
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认20 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "skuId": 3001,
        "skuCode": "P001-500ml",
        "productName": "可口可乐500ml",
        "warehouseId": 1001,
        "warehouseName": "主仓库",
        "currentQuantity": 50,
        "safetyStock": 100,
        "alertType": "low",
        "alertLevel": "warning",
        "shortageQuantity": 50,
        "suggestedPurchaseQty": 500,
        "lastInboundDate": "2026-03-25",
        "dailySalesAvg": 30
      },
      {
        "skuId": 3002,
        "skuCode": "P002-500ml",
        "productName": "百事可乐500ml",
        "warehouseId": 1001,
        "warehouseName": "主仓库",
        "currentQuantity": 20,
        "safetyStock": 80,
        "alertType": "low",
        "alertLevel": "critical",
        "shortageQuantity": 60,
        "suggestedPurchaseQty": 600,
        "lastInboundDate": "2026-03-20",
        "dailySalesAvg": 25
      }
    ],
    "total": 25,
    "size": 20,
    "current": 1,
    "pages": 2,
    "summary": {
      "totalAlerts": 25,
      "criticalCount": 5,
      "warningCount": 20
    }
  }
}
```

---

### 3.3 库存周转分析

**接口说明**：查询库存周转率数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/inventory/turnover` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| warehouseId | long | 否 | 仓库ID |
| categoryId | long | 否 | 商品分类ID |
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "avgTurnoverRate": 4.5,
      "avgTurnoverDays": 6.89,
      "slowMovingCount": 120,
      "deadStockCount": 35
    },
    "records": [
      {
        "skuId": 3001,
        "skuCode": "P001-500ml",
        "productName": "可口可乐500ml",
        "categoryName": "饮料",
        "avgInventory": 1000,
        "salesQuantity": 4500,
        "turnoverRate": 4.5,
        "turnoverDays": 6.89,
        "status": "normal"
      },
      {
        "skuId": 3010,
        "skuCode": "P010-1L",
        "productName": "某滞销商品",
        "categoryName": "饮料",
        "avgInventory": 500,
        "salesQuantity": 50,
        "turnoverRate": 0.1,
        "turnoverDays": 310,
        "status": "slow_moving"
      }
    ],
    "total": 500,
    "size": 20,
    "current": 1
  }
}
```

---

### 3.4 仓库库存汇总

**接口说明**：查询各仓库库存详情

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/inventory/warehouse-summary` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | long | 否 | 仓库ID，不传查询全部 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "warehouses": [
      {
        "warehouseId": 1001,
        "warehouseName": "主仓库",
        "address": "杭州市西湖区",
        "skuCount": 1200,
        "totalQuantity": 400000,
        "totalAmount": 12000000.00,
        "utilizationRate": 75.5,
        "alertCount": 20,
        "lastInboundTime": "2026-03-31T08:00:00Z",
        "lastOutboundTime": "2026-03-31T09:30:00Z"
      },
      {
        "warehouseId": 1002,
        "warehouseName": "分仓库",
        "address": "杭州市余杭区",
        "skuCount": 300,
        "totalQuantity": 100000,
        "totalAmount": 3000000.00,
        "utilizationRate": 45.2,
        "alertCount": 5,
        "lastInboundTime": "2026-03-30T14:00:00Z",
        "lastOutboundTime": "2026-03-31T08:00:00Z"
      }
    ]
  }
}
```

---

## 4. 财务报表接口

### 4.1 财务收支报表

**接口说明**：查询财务收支数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/finance/income-expense` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| type | string | 否 | 类型：income/expense/all，默认all |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "totalIncome": 5000000.00,
      "totalExpense": 3500000.00,
      "netIncome": 1500000.00,
      "profitMargin": 30.0
    },
    "byType": [
      {
        "type": "sales_income",
        "typeName": "销售收入",
        "amount": 4800000.00,
        "percentage": 96.0
      },
      {
        "type": "other_income",
        "typeName": "其他收入",
        "amount": 200000.00,
        "percentage": 4.0
      }
    ],
    "expenseBreakdown": [
      {
        "type": "purchase_cost",
        "typeName": "采购成本",
        "amount": 2800000.00,
        "percentage": 80.0
      },
      {
        "type": "logistics_cost",
        "typeName": "物流成本",
        "amount": 350000.00,
        "percentage": 10.0
      },
      {
        "type": "operation_cost",
        "typeName": "运营成本",
        "amount": 350000.00,
        "percentage": 10.0
      }
    ],
    "trend": [
      {"date": "2026-03-01", "income": 150000.00, "expense": 100000.00, "net": 50000.00},
      {"date": "2026-03-02", "income": 180000.00, "expense": 120000.00, "net": 60000.00}
    ]
  }
}
```

---

### 4.2 应收账龄分析

**接口说明**：查询应收账款账龄分布

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/finance/receivable-aging` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | long | 否 | 客户ID，不传查询全部 |
| asOfDate | string | 否 | 截止日期，默认当天 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "asOfDate": "2026-03-31",
    "summary": {
      "totalReceivable": 2500000.00,
      "customerCount": 85,
      "overdueAmount": 350000.00,
      "overdueRate": 14.0
    },
    "agingDistribution": [
      {"range": "0-30天", "amount": 1500000.00, "percentage": 60.0, "customerCount": 50},
      {"range": "31-60天", "amount": 500000.00, "percentage": 20.0, "customerCount": 20},
      {"range": "61-90天", "amount": 350000.00, "percentage": 14.0, "customerCount": 10},
      {"range": "90天以上", "amount": 150000.00, "percentage": 6.0, "customerCount": 5}
    ],
    "topOverdue": [
      {
        "customerId": 1001,
        "customerName": "XX客户",
        "totalReceivable": 150000.00,
        "overdueAmount": 80000.00,
        "overdueDays": 45,
        "lastPaymentDate": "2026-02-14"
      }
    ]
  }
}
```

---

### 4.3 应付账龄分析

**接口说明**：查询应付账款账龄分布

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/finance/payable-aging` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| supplierId | long | 否 | 供应商ID |
| asOfDate | string | 否 | 截止日期 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "asOfDate": "2026-03-31",
    "summary": {
      "totalPayable": 1800000.00,
      "supplierCount": 25,
      "overdueAmount": 200000.00,
      "overdueRate": 11.1
    },
    "agingDistribution": [
      {"range": "0-30天", "amount": 1200000.00, "percentage": 66.7, "supplierCount": 15},
      {"range": "31-60天", "amount": 400000.00, "percentage": 22.2, "supplierCount": 7},
      {"range": "61-90天", "amount": 150000.00, "percentage": 8.3, "supplierCount": 2},
      {"range": "90天以上", "amount": 50000.00, "percentage": 2.8, "supplierCount": 1}
    ],
    "bySupplier": [
      {
        "supplierId": 2001,
        "supplierName": "XX供应商",
        "totalPayable": 300000.00,
        "overdueAmount": 50000.00,
        "overdueDays": 15
      }
    ]
  }
}
```

---

### 4.4 现金流量表

**接口说明**：查询现金流量数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/finance/cashflow` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "openingBalance": 500000.00,
      "closingBalance": 850000.00,
      "netCashFlow": 350000.00
    },
    "operatingActivities": {
      "cashInflow": 4500000.00,
      "cashOutflow": 3800000.00,
      "netCashFlow": 700000.00,
      "details": [
        {"item": "销售收现", "amount": 4300000.00},
        {"item": "其他收入", "amount": 200000.00},
        {"item": "采购付现", "amount": -3000000.00},
        {"item": "工资支出", "amount": -500000.00},
        {"item": "其他支出", "amount": -300000.00}
      ]
    },
    "investingActivities": {
      "cashInflow": 0,
      "cashOutflow": -200000.00,
      "netCashFlow": -200000.00
    },
    "financingActivities": {
      "cashInflow": 0,
      "cashOutflow": -150000.00,
      "netCashFlow": -150000.00
    }
  }
}
```

---

## 5. 运营报表接口

### 5.1 运营概览Dashboard

**接口说明**：获取运营核心指标汇总

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/operation/dashboard` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| date | string | 否 | 查询日期，默认当天 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "reportDate": "2026-03-31",
    "sales": {
      "todayAmount": 150000.00,
      "todayOrders": 50,
      "monthAmount": 4500000.00,
      "monthGrowth": 15.5,
      "targetCompletion": 85.0
    },
    "inventory": {
      "totalSkus": 1500,
      "totalAmount": 15000000.00,
      "alertCount": 25,
      "turnoverRate": 4.5
    },
    "finance": {
      "receivable": 2500000.00,
      "payable": 1800000.00,
      "todayCollection": 80000.00,
      "todayPayment": 50000.00
    },
    "delivery": {
      "pendingOrders": 15,
      "inTransitOrders": 20,
      "todayDelivered": 45,
      "avgDeliveryTime": 4.5
    },
    "trends": {
      "salesTrend": [
        {"date": "2026-03-25", "amount": 140000.00},
        {"date": "2026-03-26", "amount": 145000.00},
        {"date": "2026-03-27", "amount": 155000.00},
        {"date": "2026-03-28", "amount": 160000.00},
        {"date": "2026-03-29", "amount": 148000.00},
        {"date": "2026-03-30", "amount": 152000.00},
        {"date": "2026-03-31", "amount": 150000.00}
      ],
      "orderTrend": [
        {"date": "2026-03-25", "count": 48},
        {"date": "2026-03-26", "count": 50},
        {"date": "2026-03-27", "count": 52},
        {"date": "2026-03-28", "count": 55},
        {"date": "2026-03-29", "count": 49},
        {"date": "2026-03-30", "count": 51},
        {"date": "2026-03-31", "count": 50}
      ]
    },
    "generatedAt": "2026-03-31T10:00:00Z"
  }
}
```

---

### 5.2 订单完成率统计

**接口说明**：查询订单完成情况统计

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/operation/order-completion` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| granularity | string | 否 | 粒度：day/week/month，默认day |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "totalOrders": 1500,
      "completedOrders": 1350,
      "cancelledOrders": 50,
      "pendingOrders": 100,
      "completionRate": 90.0,
      "cancelRate": 3.3
    },
    "byStatus": [
      {"status": "已完成", "count": 1350, "percentage": 90.0},
      {"status": "配送中", "count": 80, "percentage": 5.3},
      {"status": "待处理", "count": 20, "percentage": 1.3},
      {"status": "已取消", "count": 50, "percentage": 3.3}
    ],
    "trend": [
      {"date": "2026-03-01", "total": 50, "completed": 45, "rate": 90.0},
      {"date": "2026-03-02", "total": 52, "completed": 48, "rate": 92.3}
    ]
  }
}
```

---

### 5.3 配送效率分析

**接口说明**：查询配送时效统计数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/operation/delivery-efficiency` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| vehicleId | long | 否 | 车辆ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "totalDeliveries": 1200,
      "onTimeDeliveries": 1080,
      "onTimeRate": 90.0,
      "avgDeliveryTime": 4.5,
      "avgDistance": 15.5
    },
    "byTimeSlot": [
      {"timeSlot": "08:00-10:00", "count": 300, "avgTime": 3.8, "onTimeRate": 95.0},
      {"timeSlot": "10:00-12:00", "count": 350, "avgTime": 4.2, "onTimeRate": 92.0},
      {"timeSlot": "14:00-16:00", "count": 280, "avgTime": 4.5, "onTimeRate": 88.0},
      {"timeSlot": "16:00-18:00", "count": 270, "avgTime": 5.2, "onTimeRate": 85.0}
    ],
    "byDriver": [
      {
        "driverId": 1001,
        "driverName": "司机A",
        "deliveryCount": 150,
        "avgTime": 4.2,
        "onTimeRate": 93.0,
        "totalDistance": 2325.0
      }
    ]
  }
}
```

---

## 6. 采购报表接口

### 6.1 采购统计表

**接口说明**：查询采购统计数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/purchase/statistics` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| supplierId | long | 否 | 供应商ID |
| warehouseId | long | 否 | 仓库ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "totalOrders": 80,
      "totalAmount": 2500000.00,
      "totalQuantity": 100000,
      "avgOrderAmount": 31250.00
    },
    "bySupplier": [
      {
        "supplierId": 1001,
        "supplierName": "供应商A",
        "orderCount": 25,
        "totalAmount": 800000.00,
        "percentage": 32.0
      }
    ],
    "byCategory": [
      {
        "categoryId": 2001,
        "categoryName": "饮料",
        "orderCount": 40,
        "totalAmount": 1200000.00,
        "percentage": 48.0
      }
    ],
    "trend": [
      {"date": "2026-03-01", "orderCount": 3, "amount": 90000.00},
      {"date": "2026-03-02", "orderCount": 2, "amount": 65000.00}
    ]
  }
}
```

---

### 6.2 供应商采购汇总

**接口说明**：查询各供应商采购情况

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/purchase/supplier-summary` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "supplierId": 1001,
        "supplierName": "供应商A",
        "orderCount": 25,
        "totalAmount": 800000.00,
        "paidAmount": 600000.00,
        "payableAmount": 200000.00,
        "productCount": 50,
        "avgDeliveryDays": 3.5,
        "onTimeRate": 95.0
      }
    ],
    "total": 25,
    "size": 10,
    "current": 1
  }
}
```

---

## 7. 客户分析报表接口

### 7.1 客户分析报表

**接口说明**：查询客户消费行为分析

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/customer/analysis` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| customerLevel | string | 否 | 客户等级 |
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "summary": {
      "totalCustomers": 500,
      "activeCustomers": 350,
      "newCustomers": 30,
      "lostCustomers": 10
    },
    "byLevel": [
      {"level": "A", "count": 50, "totalAmount": 2000000.00, "percentage": 40.0},
      {"level": "B", "count": 150, "totalAmount": 2250000.00, "percentage": 45.0},
      {"level": "C", "count": 300, "totalAmount": 750000.00, "percentage": 15.0}
    ],
    "records": [
      {
        "customerId": 1001,
        "customerName": "幸福超市",
        "level": "A",
        "orderCount": 45,
        "totalAmount": 250000.00,
        "avgOrderAmount": 5555.56,
        "lastOrderDate": "2026-03-30",
        "activeDays": 25,
        "favoriteCategory": "饮料",
        "growthRate": 12.5
      }
    ],
    "total": 500,
    "size": 20,
    "current": 1
  }
}
```

---

### 7.2 客户信用分析

**接口说明**：查询客户信用额度使用情况

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/customer/credit-analysis` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | long | 否 | 客户ID |
| alertType | string | 否 | 预警类型：warning/critical/all |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "summary": {
      "totalCreditLimit": 10000000.00,
      "totalUsedCredit": 6000000.00,
      "totalAvailableCredit": 4000000.00,
      "utilizationRate": 60.0,
      "warningCount": 15
    },
    "records": [
      {
        "customerId": 1001,
        "customerName": "幸福超市",
        "creditLimit": 200000.00,
        "usedCredit": 180000.00,
        "availableCredit": 20000.00,
        "utilizationRate": 90.0,
        "overdueAmount": 0,
        "status": "warning"
      },
      {
        "customerId": 1002,
        "customerName": "天天便利店",
        "creditLimit": 100000.00,
        "usedCredit": 95000.00,
        "availableCredit": 5000.00,
        "utilizationRate": 95.0,
        "overdueAmount": 20000.00,
        "status": "critical"
      }
    ]
  }
}
```

---

## 8. 供应商分析报表接口

### 8.1 供应商分析报表

**接口说明**：查询供应商合作情况分析

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/supplier/analysis` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| supplierId | long | 否 | 供应商ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "summary": {
      "totalSuppliers": 50,
      "activeSuppliers": 40,
      "newSuppliers": 5
    },
    "records": [
      {
        "supplierId": 1001,
        "supplierName": "供应商A",
        "orderCount": 25,
        "totalAmount": 800000.00,
        "productCount": 50,
        "avgDeliveryDays": 3.5,
        "onTimeRate": 95.0,
        "returnRate": 1.5,
        "qualityScore": 98.0,
        "cooperationMonths": 24
      }
    ]
  }
}
```

---

### 8.2 供应商交付分析

**接口说明**：查询供应商交付及时率

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/supplier/delivery-analysis` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "summary": {
      "totalOrders": 80,
      "onTimeOrders": 72,
      "delayedOrders": 8,
      "onTimeRate": 90.0
    },
    "bySupplier": [
      {
        "supplierId": 1001,
        "supplierName": "供应商A",
        "orderCount": 25,
        "onTimeCount": 24,
        "delayedCount": 1,
        "onTimeRate": 96.0,
        "avgDelayDays": 0.5
      }
    ]
  }
}
```

---

## 9. 车辆配送报表接口

### 9.1 车辆配送统计

**接口说明**：查询车辆配送数据汇总

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/delivery/statistics` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| vehicleId | long | 否 | 车辆ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "summary": {
      "totalVehicles": 20,
      "activeVehicles": 18,
      "totalTrips": 500,
      "totalDistance": 15000.0,
      "totalDeliveries": 1200
    },
    "byVehicle": [
      {
        "vehicleId": 1001,
        "vehicleNo": "浙A12345",
        "driverName": "司机A",
        "tripCount": 25,
        "deliveryCount": 150,
        "totalDistance": 750.0,
        "totalWeight": 15000.0,
        "avgDeliveryTime": 4.2,
        "fuelConsumption": 150.0
      }
    ]
  }
}
```

---

### 9.2 车辆配送效率

**接口说明**：查询车辆配送时效分析

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/delivery/efficiency` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| startDate | string | 是 | 开始日期 |
| endDate | string | 是 | 结束日期 |
| vehicleId | long | 否 | 车辆ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "period": {"startDate": "2026-03-01", "endDate": "2026-03-31"},
    "summary": {
      "avgDeliveriesPerTrip": 6.0,
      "avgTimePerDelivery": 0.7,
      "avgDistancePerTrip": 30.0,
      "fuelEfficiency": 5.0
    },
    "efficiencyRanking": [
      {
        "rank": 1,
        "vehicleId": 1001,
        "vehicleNo": "浙A12345",
        "efficiency": 95.0,
        "deliveriesPerTrip": 6.5,
        "avgTime": 0.65,
        "onTimeRate": 98.0
      }
    ]
  }
}
```

---

## 10. 报表模板管理接口

### 10.1 模板列表查询

**接口说明**：分页查询报表模板列表

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/templates` |
| 方法 | GET |
| 认证 | 需要登录（管理员权限） |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| templateCode | string | 否 | 模板编码 |
| templateName | string | 否 | 模板名称（模糊查询） |
| reportType | string | 否 | 报表类型 |
| isActive | int | 否 | 是否启用 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 800101,
        "templateCode": "SALES_DAILY",
        "templateName": "销售日报",
        "reportType": "SALES",
        "reportCategory": "DAILY",
        "cacheStrategy": "SCHEDULED",
        "cacheExpireMinutes": 60,
        "scheduleCron": "0 6 * * *",
        "isActive": 1,
        "createdAt": "2026-03-31T00:00:00Z"
      }
    ],
    "total": 20,
    "size": 10,
    "current": 1,
    "pages": 2
  }
}
```

---

### 10.2 模板详情查询

**接口说明**：查询单个报表模板详细信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/v1/templates/{id}` |
| 方法 | GET |
| 认证 | 需要登录 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 模板ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 800101,
    "templateCode": "SALES_DAILY",
    "templateName": "销售日报",
    "reportType": "SALES",
    "reportCategory": "DAILY",
    "description": "每日销售数据汇总报表",
    "dataSource": {
      "services": [
        {"name": "order-svc", "endpoint": "/order/internal/v1/sales-orders/statistics"}
      ],
      "aggregation": "single"
    },
    "cacheStrategy": "SCHEDULED",
    "cacheExpireMinutes": 60,
    "scheduleCron": "0 6 * * *",
    "isActive": 1,
    "remark": "每天早上6点自动生成",
    "createdAt": "2026-03-31T00:00:00Z",
    "updatedAt": "2026-03-31T00:00:00Z"
  }
}
```

---

### 10.3 创建模板

**接口说明**：创建新的报表模板

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /report/v1/templates` |
| 方法 | POST |
| 认证 | 需要登录（管理员权限） |
| Content-Type | application/json |

**请求体**：

```json
{
  "templateCode": "CUSTOM_REPORT_001",
  "templateName": "自定义报表",
  "reportType": "SALES",
  "reportCategory": "DAILY",
  "description": "自定义销售报表",
  "dataSource": "{\"services\":[{\"name\":\"order-svc\",\"endpoint\":\"/order/internal/v1/statistics\"}]}",
  "cacheStrategy": "MANUAL",
  "cacheExpireMinutes": 30,
  "isActive": 1,
  "remark": "手动触发生成"
}
```

**请求字段说明**：

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| templateCode | string | 是 | 模板编码，唯一标识 |
| templateName | string | 是 | 模板名称 |
| reportType | string | 是 | 报表类型 |
| reportCategory | string | 否 | 报表分类，默认DAILY |
| description | string | 否 | 描述 |
| dataSource | string | 否 | 数据源配置（JSON格式） |
| cacheStrategy | string | 否 | 缓存策略，默认SCHEDULED |
| cacheExpireMinutes | int | 否 | 缓存过期时间，默认60 |
| scheduleCron | string | 否 | 定时调度表达式 |
| isActive | int | 否 | 是否启用，默认1 |
| remark | string | 否 | 备注 |

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 800201,
    "templateCode": "CUSTOM_REPORT_001"
  }
}
```

---

### 10.4 更新模板

**接口说明**：更新报表模板信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /report/v1/templates/{id}` |
| 方法 | PUT |
| 认证 | 需要登录（管理员权限） |
| Content-Type | application/json |

**请求体**：

```json
{
  "templateName": "销售日报（修改版）",
  "cacheExpireMinutes": 120,
  "isActive": 1,
  "remark": "更新缓存时间"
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

### 10.5 删除模板

**接口说明**：删除报表模板（软删除）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `DELETE /report/v1/templates/{id}` |
| 方法 | DELETE |
| 认证 | 需要登录（管理员权限） |

**响应示例**：

```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 10.6 刷新缓存

**接口说明**：手动刷新报表缓存

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /report/v1/templates/{id}/refresh` |
| 方法 | POST |
| 认证 | 需要登录（管理员权限） |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 模板ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "刷新任务已提交",
  "data": {
    "taskId": "task_20260331_001",
    "status": "PENDING"
  }
}
```

---

## 11. 内部接口（Feign Client）

### 11.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/report/internal/v1/templates/{code}` | 根据编码查询模板 |
| 2 | GET | `/report/internal/v1/cache/{templateCode}` | 查询缓存数据 |
| 3 | POST | `/report/internal/v1/cache/refresh` | 批量刷新缓存 |
| 4 | GET | `/report/internal/v1/statistics/summary` | 获取汇总统计数据 |

### 11.2 根据编码查询模板

**接口说明**：根据模板编码查询模板信息（供其他服务调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/internal/v1/templates/{code}` |
| 方法 | GET |

**Feign Client 定义**：

```java
@FeignClient(name = "report-svc", contextId = "reportTemplateClient")
public interface ReportTemplateClient {

    /**
     * 根据编码查询报表模板
     * @param code 模板编码
     * @return 模板信息
     */
    @GetMapping("/report/internal/v1/templates/{code}")
    Result<ReportTemplateDTO> getTemplateByCode(@PathVariable("code") String code);
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 800101,
    "templateCode": "SALES_DAILY",
    "templateName": "销售日报",
    "reportType": "SALES",
    "cacheStrategy": "SCHEDULED",
    "isActive": 1
  }
}
```

---

### 11.3 查询缓存数据

**接口说明**：查询报表缓存数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/internal/v1/cache/{templateCode}` |
| 方法 | GET |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| cacheKey | string | 否 | 缓存键 |

**Feign Client 定义**：

```java
/**
 * 查询报表缓存数据
 * @param templateCode 模板编码
 * @param cacheKey 缓存键
 * @return 缓存数据
 */
@GetMapping("/report/internal/v1/cache/{templateCode}")
Result<ReportCacheDTO> getCacheData(
    @PathVariable("templateCode") String templateCode,
    @RequestParam(value = "cacheKey", required = false) String cacheKey
);
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "templateCode": "SALES_DAILY",
    "cacheKey": "20260331",
    "cacheData": {
      "orderCount": 50,
      "totalAmount": 150000.00
    },
    "cacheTime": "2026-03-31T06:00:00Z",
    "expireTime": "2026-03-31T07:00:00Z"
  }
}
```

---

### 11.4 批量刷新缓存

**接口说明**：批量刷新报表缓存

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /report/internal/v1/cache/refresh` |
| 方法 | POST |
| Content-Type | application/json |

**请求体**：

```json
{
  "templateCodes": ["SALES_DAILY", "INVENTORY_STAT"],
  "forceRefresh": true
}
```

**Feign Client 定义**：

```java
/**
 * 批量刷新报表缓存
 * @param request 刷新请求
 * @return 刷新结果
 */
@PostMapping("/report/internal/v1/cache/refresh")
Result<BatchRefreshResultDTO> batchRefreshCache(@RequestBody CacheRefreshRequest request);
```

---

### 11.5 获取汇总统计数据

**接口说明**：获取多维度汇总统计（供Dashboard使用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /report/internal/v1/statistics/summary` |
| 方法 | GET |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| types | string | 是 | 统计类型，逗号分隔：sales,inventory,finance,delivery |
| date | string | 否 | 查询日期，默认当天 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "date": "2026-03-31",
    "sales": {
      "todayAmount": 150000.00,
      "todayOrders": 50
    },
    "inventory": {
      "totalSkus": 1500,
      "alertCount": 25
    },
    "finance": {
      "receivable": 2500000.00,
      "payable": 1800000.00
    },
    "delivery": {
      "pendingOrders": 15,
      "inTransitOrders": 20
    }
  }
}
```

---

## 12. 公共 DTO 定义

### 12.1 ReportTemplateDTO

```java
@Data
public class ReportTemplateDTO {
    private Long id;
    private String templateCode;
    private String templateName;
    private String reportType;
    private String reportCategory;
    private String description;
    private String dataSource;
    private String cacheStrategy;
    private Integer cacheExpireMinutes;
    private String scheduleCron;
    private Integer isActive;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### 12.2 ReportCacheDTO

```java
@Data
public class ReportCacheDTO {
    private Long id;
    private Long templateId;
    private String templateCode;
    private String cacheKey;
    private Object cacheData;
    private LocalDateTime cacheTime;
    private LocalDateTime expireTime;
    private Integer isValid;
}
```

### 12.3 SalesReportDTO

```java
@Data
public class SalesReportDTO {
    private String reportDate;
    private SalesSummaryDTO summary;
    private List<HourlyDataDTO> byHour;
    private List<CustomerDataDTO> byCustomer;
    private List<ProductDataDTO> topProducts;
    private LocalDateTime generatedAt;
}

@Data
public class SalesSummaryDTO {
    private Integer orderCount;
    private BigDecimal totalAmount;
    private BigDecimal totalQuantity;
    private Integer customerCount;
    private BigDecimal avgOrderAmount;
}
```

### 12.4 InventoryReportDTO

```java
@Data
public class InventoryReportDTO {
    private InventorySummaryDTO summary;
    private List<WarehouseDataDTO> byWarehouse;
    private List<CategoryDataDTO> byCategory;
    private LocalDateTime generatedAt;
}

@Data
public class InventorySummaryDTO {
    private Integer totalSkus;
    private BigDecimal totalQuantity;
    private BigDecimal totalAmount;
    private Integer alertCount;
}
```

### 12.5 DashboardDTO

```java
@Data
public class DashboardDTO {
    private String reportDate;
    private SalesMetricsDTO sales;
    private InventoryMetricsDTO inventory;
    private FinanceMetricsDTO finance;
    private DeliveryMetricsDTO delivery;
    private Map<String, List<TrendDataDTO>> trends;
    private LocalDateTime generatedAt;
}
```

### 12.6 CacheRefreshRequest

```java
@Data
public class CacheRefreshRequest {
    @NotEmpty(message = "模板编码不能为空")
    private List<String> templateCodes;

    private Boolean forceRefresh = false;
}
```

---

## 13. API 接口汇总

### 13.1 对外接口汇总

| 模块 | 接口数量 | 主要接口 |
|------|----------|----------|
| 销售报表 | 6 | 日报、月报、排行、趋势 |
| 库存报表 | 4 | 统计、预警、周转、汇总 |
| 财务报表 | 4 | 收支、账龄、现金流 |
| 运营报表 | 3 | Dashboard、完成率、效率 |
| 采购报表 | 2 | 统计、供应商汇总 |
| 客户分析 | 2 | 分析、信用 |
| 供应商分析 | 2 | 分析、交付 |
| 车辆配送 | 2 | 统计、效率 |
| 模板管理 | 6 | CRUD、刷新缓存 |
| **总计** | **31** | |

### 13.2 内部接口汇总

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/report/internal/v1/templates/{code}` | 根据编码查询模板 |
| 2 | GET | `/report/internal/v1/cache/{templateCode}` | 查询缓存数据 |
| 3 | POST | `/report/internal/v1/cache/refresh` | 批量刷新缓存 |
| 4 | GET | `/report/internal/v1/statistics/summary` | 获取汇总统计 |

---

## 14. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [数据模型设计](./data-model.md)
- [业务逻辑设计](./business-logic.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-31 | Qoder | 初始版本 |
