# finance-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统财务服务

---

## 1. 接口设计原则

### 1.1 RESTful规范

| 规则 | 说明 | 示例 |
|------|------|------|
| 使用小写字母 | URL 不区分大小写 | /finance/receivables |
| 用 - 分隔 | 多单词用连字符 | /finance/receipt-records |
| 用 / 分层 | 层级反映资源关系 | /finance/receivables/123 |
| 用复数名词 | 资源使用复数形式 | /finance/receivables |
| 避免动词 | 用 HTTP 方法表示操作 | GET /finance/receivables |
| 用 query 参数 | 过滤、排序、分页用参数 | /finance/receivables?status=1 |

### 1.2 HTTP 方法映射

| 方法 | 语义 | 路径示例 | 说明 |
|------|------|----------|------|
| GET | 查询 | GET /finance/receivables | 查询列表 |
| GET | 查询 | GET /finance/receivables/123 | 查询详情 |
| POST | 创建 | POST /finance/receipts | 创建资源 |
| PUT | 完整更新 | PUT /finance/receipts/123 | 提交完整资源 |
| PATCH | 部分更新 | PATCH /finance/receivables/123 | 更新部分字段 |
| DELETE | 删除 | DELETE /finance/receipts/123 | 软删除资源 |

### 1.3 响应格式统一

**成功响应格式 - 单条数据**：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "id": 3333444455556666777,
    "receivableNo": "AR202603300001",
    "customerName": "XX超市"
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

**成功响应格式 - 分页数据**：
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
  "timestamp": "2026-03-30T10:30:00Z"
}
```

**错误响应格式**：
```json
{
  "code": 500101,
  "message": "应收账款不存在",
  "data": null,
  "timestamp": "2026-03-30T10:30:00Z"
}
```

---

## 2. 对外接口（Web管理端）

### 2.1 应收账款接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/finance/receivables` | 分页查询应收账款列表 |
| 2 | GET | `/finance/receivables/{id}` | 查询应收账款详情 |
| 3 | GET | `/finance/receivables/overdue` | 查询逾期应收账款 |
| 4 | GET | `/finance/receivables/statistics` | 应收账款统计 |
| 5 | POST | `/finance/receivables/{id}/adjust` | 应收账款调整 |

#### 2.1.1 分页查询应收账款列表

```
GET /finance/receivables?page=1&size=10&customerId=xxx&status=1&startDate=2026-03-01&endDate=2026-03-31
```

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10，最大100 |
| customerId | Long | 否 | 客户ID |
| status | Integer | 否 | 状态 |
| startDate | String | 否 | 开票开始日期 |
| endDate | String | 否 | 开票结束日期 |
| keyword | String | 否 | 关键词（客户名称/订单号） |
| overdueStatus | Integer | 否 | 逾期状态（1-正常 2-逾期） |

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": "3333444455556666777",
        "receivableNo": "AR202603300001",
        "customerId": "6666666666666666666",
        "customerName": "XX超市",
        "orderId": "7777777777777777777",
        "orderNo": "SO20260330001",
        "outboundNo": "OUT20260330001",
        "receivableType": 1,
        "receivableTypeName": "销售应收",
        "originalAmount": 9500.00,
        "receivedAmount": 0.00,
        "remainingAmount": 9500.00,
        "discountAmount": 0.00,
        "status": 1,
        "statusName": "待收款",
        "billingDate": "2026-03-30",
        "dueDate": "2026-04-06",
        "overdueDays": 0,
        "createdAt": "2026-03-30T10:30:00"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

#### 2.1.2 查询应收账款详情

```
GET /finance/receivables/{id}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": "3333444455556666777",
    "receivableNo": "AR202603300001",
    "customerId": "6666666666666666666",
    "customerName": "XX超市",
    "orderId": "7777777777777777777",
    "orderNo": "SO20260330001",
    "outboundId": "8888888888888888888",
    "outboundNo": "OUT20260330001",
    "receivableType": 1,
    "receivableTypeName": "销售应收",
    "originalAmount": 9500.00,
    "receivedAmount": 0.00,
    "remainingAmount": 9500.00,
    "discountAmount": 0.00,
    "status": 1,
    "statusName": "待收款",
    "billingDate": "2026-03-30",
    "dueDate": "2026-04-06",
    "overdueDays": 0,
    "remark": "销售订单发货应收",
    "createdAt": "2026-03-30T10:30:00",
    "createdBy": "1111111111111111111",
    "settlementLogs": [
      {
        "settlementNo": "ST20260330000001",
        "settlementType": 1,
        "settlementTypeName": "收款核销",
        "settlementAmount": 5000.00,
        "settlementDate": "2026-04-01",
        "receiptNo": "RC202604010001"
      }
    ]
  }
}
```

#### 2.1.3 查询逾期应收账款

```
GET /finance/receivables/overdue?page=1&size=10&overdueDays=30
```

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| overdueDays | Integer | 否 | 最小逾期天数 |
| customerId | Long | 否 | 客户ID |

#### 2.1.4 应收账款统计

```
GET /finance/receivables/statistics?customerId=xxx&startDate=2026-03-01&endDate=2026-03-31
```

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "totalOriginalAmount": 100000.00,
    "totalReceivedAmount": 60000.00,
    "totalRemainingAmount": 40000.00,
    "totalDiscountAmount": 500.00,
    "pendingCount": 30,
    "pendingAmount": 25000.00,
    "partialReceivedCount": 10,
    "partialReceivedAmount": 15000.00,
    "overdueCount": 5,
    "overdueAmount": 8000.00,
    "completedCount": 50,
    "completedAmount": 52000.00
  }
}
```

---

### 2.2 应付账款接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/finance/payables` | 分页查询应付账款列表 |
| 2 | GET | `/finance/payables/{id}` | 查询应付账款详情 |
| 3 | GET | `/finance/payables/statistics` | 应付账款统计 |

#### 2.2.1 分页查询应付账款列表

```
GET /finance/payables?page=1&size=10&supplierId=xxx&status=1
```

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| supplierId | Long | 否 | 供应商ID |
| status | Integer | 否 | 状态 |
| startDate | String | 否 | 入账开始日期 |
| endDate | String | 否 | 入账结束日期 |
| keyword | String | 否 | 关键词 |

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": "4444555566667777888",
        "payableNo": "AP202603300001",
        "supplierId": "5555555555555555555",
        "supplierName": "XX供应商",
        "orderId": "6666666666666666666",
        "orderNo": "PO20260330001",
        "inboundNo": "IN20260330001",
        "payableType": 1,
        "payableTypeName": "采购应付",
        "originalAmount": 50000.00,
        "paidAmount": 0.00,
        "remainingAmount": 50000.00,
        "status": 1,
        "statusName": "待付款",
        "billingDate": "2026-03-30",
        "dueDate": "2026-04-30"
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

### 2.3 收款单接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | POST | `/finance/receipts` | 创建收款单 |
| 2 | GET | `/finance/receipts` | 分页查询收款单列表 |
| 3 | GET | `/finance/receipts/{id}` | 查询收款单详情 |
| 4 | PUT | `/finance/receipts/{id}` | 修改收款单 |
| 5 | DELETE | `/finance/receipts/{id}` | 删除收款单 |
| 6 | POST | `/finance/receipts/{id}/approve` | 审核通过 |
| 7 | POST | `/finance/receipts/{id}/reject` | 审核驳回 |
| 8 | POST | `/finance/receipts/{id}/settle` | 核销应收账款 |
| 9 | POST | `/finance/receipts/{id}/cancel` | 取消收款单 |

#### 2.3.1 创建收款单

```
POST /finance/receipts
```

**请求体**：
```json
{
  "customerId": "6666666666666666666",
  "receiptType": 1,
  "receiptMethod": 2,
  "accountId": "1111111111111111111",
  "totalAmount": 10000.00,
  "receiptDate": "2026-03-30",
  "remark": "客户付款",
  "items": [
    {
      "receivableId": "3333444455556666777",
      "settlementAmount": 9500.00,
      "discountAmount": 500.00
    }
  ]
}
```

**请求参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | Long | 是 | 客户ID |
| receiptType | Integer | 是 | 收款类型 |
| receiptMethod | Integer | 是 | 收款方式 |
| accountId | Long | 否 | 收款账户ID |
| totalAmount | BigDecimal | 是 | 收款总金额 |
| receiptDate | String | 是 | 收款日期 |
| remark | String | 否 | 备注 |
| items | List | 否 | 核销明细（可后续核销） |

**响应示例**：
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": "4444555566667777888",
    "receiptNo": "RC202603300001",
    "customerId": "6666666666666666666",
    "customerName": "XX超市",
    "totalAmount": 10000.00,
    "unsettledAmount": 10000.00,
    "status": 1,
    "statusName": "待审核"
  }
}
```

#### 2.3.2 核销应收账款

```
POST /finance/receipts/{id}/settle
```

**请求体**：
```json
{
  "items": [
    {
      "receivableId": "3333444455556666777",
      "settlementAmount": 9500.00,
      "discountAmount": 500.00
    }
  ]
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "核销成功",
  "data": {
    "receiptId": "4444555566667777888",
    "receiptNo": "RC202603300001",
    "settledAmount": 9500.00,
    "unsettledAmount": 500.00,
    "settlementCount": 1
  }
}
```

---

### 2.4 付款单接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | POST | `/finance/payments` | 创建付款单 |
| 2 | GET | `/finance/payments` | 分页查询付款单列表 |
| 3 | GET | `/finance/payments/{id}` | 查询付款单详情 |
| 4 | PUT | `/finance/payments/{id}` | 修改付款单 |
| 5 | DELETE | `/finance/payments/{id}` | 删除付款单 |
| 6 | POST | `/finance/payments/{id}/submit` | 提交审批 |
| 7 | POST | `/finance/payments/{id}/approve` | 审批通过 |
| 8 | POST | `/finance/payments/{id}/reject` | 审批驳回 |
| 9 | POST | `/finance/payments/{id}/pay` | 确认付款 |
| 10 | POST | `/finance/payments/{id}/settle` | 核销应付账款 |
| 11 | POST | `/finance/payments/{id}/cancel` | 取消付款单 |

#### 2.4.1 创建付款单

```
POST /finance/payments
```

**请求体**：
```json
{
  "supplierId": "5555555555555555555",
  "paymentType": 1,
  "paymentMethod": 2,
  "accountId": "1111111111111111111",
  "totalAmount": 50000.00,
  "remark": "供应商付款",
  "items": [
    {
      "payableId": "4444555566667777888",
      "settlementAmount": 50000.00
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
    "id": "5555666677778888999",
    "paymentNo": "PY202603300001",
    "supplierId": "5555555555555555555",
    "supplierName": "XX供应商",
    "totalAmount": 50000.00,
    "status": 1,
    "statusName": "草稿"
  }
}
```

#### 2.4.2 确认付款

```
POST /finance/payments/{id}/pay
```

**请求体**：
```json
{
  "paymentDate": "2026-04-01",
  "accountId": "1111111111111111111"
}
```

---

### 2.5 会计凭证接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/finance/vouchers` | 分页查询凭证列表 |
| 2 | GET | `/finance/vouchers/{id}` | 查询凭证详情 |
| 3 | GET | `/finance/vouchers/{id}/entries` | 查询凭证分录 |
| 4 | POST | `/finance/vouchers/{id}/approve` | 审核凭证 |
| 5 | POST | `/finance/vouchers/{id}/void` | 作废凭证 |

#### 2.5.1 分页查询凭证列表

```
GET /finance/vouchers?page=1&size=10&voucherType=1&startDate=2026-03-01&endDate=2026-03-31
```

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| voucherType | Integer | 否 | 凭证类型 |
| accountingPeriod | String | 否 | 会计期间（YYYY-MM） |
| startDate | String | 否 | 开始日期 |
| endDate | String | 否 | 结束日期 |
| status | Integer | 否 | 状态 |

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": "6666777788889999000",
        "voucherNo": "VQ2026030001",
        "voucherType": 4,
        "voucherTypeName": "销售凭证",
        "voucherDate": "2026-03-30",
        "accountingPeriod": "2026-03",
        "sourceType": "OUTBOUND",
        "sourceNo": "OUT20260330001",
        "totalDebit": 9500.00,
        "totalCredit": 9500.00,
        "entryCount": 2,
        "status": 1,
        "statusName": "待审核",
        "description": "销售出库凭证"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  }
}
```

#### 2.5.2 查询凭证详情（含分录）

```
GET /finance/vouchers/{id}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": "6666777788889999000",
    "voucherNo": "VQ2026030001",
    "voucherType": 4,
    "voucherTypeName": "销售凭证",
    "voucherDate": "2026-03-30",
    "accountingPeriod": "2026-03",
    "sourceType": "OUTBOUND",
    "sourceId": "8888888888888888888",
    "sourceNo": "OUT20260330001",
    "totalDebit": 9500.00,
    "totalCredit": 9500.00,
    "entryCount": 2,
    "status": 1,
    "statusName": "待审核",
    "description": "销售出库凭证",
    "entries": [
      {
        "entryNo": 1,
        "accountCode": "1122",
        "accountName": "应收账款",
        "debitAmount": 9500.00,
        "creditAmount": 0.00,
        "customerId": "6666666666666666666",
        "description": "应收XX超市货款"
      },
      {
        "entryNo": 2,
        "accountCode": "6001",
        "accountName": "主营业务收入",
        "debitAmount": 0.00,
        "creditAmount": 9500.00,
        "description": "销售出库收入"
      }
    ]
  }
}
```

---

### 2.6 财务账户接口

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | POST | `/finance/accounts` | 创建财务账户 |
| 2 | GET | `/finance/accounts` | 查询账户列表 |
| 3 | GET | `/finance/accounts/{id}` | 查询账户详情 |
| 4 | PUT | `/finance/accounts/{id}` | 修改账户信息 |
| 5 | DELETE | `/finance/accounts/{id}` | 删除账户 |
| 6 | POST | `/finance/accounts/{id}/enable` | 启用账户 |
| 7 | POST | `/finance/accounts/{id}/disable` | 禁用账户 |

---

## 3. 内部接口（服务间调用）

### 3.1 内部接口清单

**服务名称**：`finance-svc`  
**Feign Client 名称**：`FinanceInternalClient`

| 序号 | 方法 | 路径 | 说明 | 调用方 |
|------|------|------|------|--------|
| 1 | GET | `/finance/internal/receivables/{id}` | 查询应收账款 | order-svc, wms-svc, report-svc |
| 2 | POST | `/finance/internal/receivables` | 创建应收账款 | wms-svc |
| 3 | POST | `/finance/internal/receivables/batch` | 批量创建应收账款 | wms-svc |
| 4 | PUT | `/finance/internal/receivables/{id}/offset` | 冲抵应收账款 | order-svc |
| 5 | GET | `/finance/internal/payables/{id}` | 查询应付账款 | order-svc, wms-svc, report-svc |
| 6 | POST | `/finance/internal/payables` | 创建应付账款 | wms-svc |
| 7 | PUT | `/finance/internal/payables/{id}/offset` | 冲抵应付账款 | order-svc |
| 8 | POST | `/finance/internal/vouchers` | 创建凭证 | 内部服务 |
| 9 | GET | `/finance/internal/customers/{id}/receivable-summary` | 查询客户应收汇总 | crm-svc, report-svc |
| 10 | GET | `/finance/internal/suppliers/{id}/payable-summary` | 查询供应商应付汇总 | basics-svc, report-svc |

### 3.2 创建应收账款（内部接口）

```
POST /finance/internal/receivables
```

**请求头**：
```
Content-Type: application/json
X-Internal-Call: true
```

**请求体**：
```json
{
  "customerId": "6666666666666666666",
  "customerName": "XX超市",
  "orderId": "7777777777777777777",
  "orderNo": "SO20260330001",
  "outboundId": "8888888888888888888",
  "outboundNo": "OUT20260330001",
  "receivableType": 1,
  "originalAmount": 9500.00,
  "billingDate": "2026-03-30",
  "dueDate": "2026-04-06",
  "remark": "销售订单发货应收"
}
```

**请求参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | Long | 是 | 客户ID |
| customerName | String | 否 | 客户名称 |
| orderId | Long | 是 | 订单ID |
| orderNo | String | 是 | 订单编号 |
| outboundId | Long | 否 | 出库单ID |
| outboundNo | String | 否 | 出库单编号 |
| receivableType | Integer | 是 | 应收类型 |
| originalAmount | BigDecimal | 是 | 原始金额 |
| billingDate | String | 是 | 开票日期 |
| dueDate | String | 是 | 到期日期 |
| remark | String | 否 | 备注 |

**响应示例**：
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": "3333444455556666777",
    "receivableNo": "AR202603300001",
    "customerId": "6666666666666666666",
    "customerName": "XX超市",
    "orderId": "7777777777777777777",
    "orderNo": "SO20260330001",
    "originalAmount": 9500.00,
    "remainingAmount": 9500.00,
    "status": 1
  }
}
```

### 3.3 冲抵应收账款（内部接口）

```
PUT /finance/internal/receivables/{id}/offset
```

**请求体**：
```json
{
  "offsetAmount": 2000.00,
  "returnOrderId": "9999999999999999999",
  "returnOrderNo": "RT202603300001",
  "remark": "客户退货冲抵"
}
```

**响应示例**：
```json
{
  "code": 200,
  "message": "冲抵成功",
  "data": {
    "receivableId": "3333444455556666777",
    "originalAmount": 9500.00,
    "offsetAmount": 2000.00,
    "remainingAmount": 7500.00,
    "status": 2
  }
}
```

### 3.4 创建应付账款（内部接口）

```
POST /finance/internal/payables
```

**请求体**：
```json
{
  "supplierId": "5555555555555555555",
  "supplierName": "XX供应商",
  "orderId": "6666666666666666666",
  "orderNo": "PO20260330001",
  "inboundId": "7777777777777777777",
  "inboundNo": "IN20260330001",
  "payableType": 1,
  "originalAmount": 50000.00,
  "billingDate": "2026-03-30",
  "dueDate": "2026-04-30",
  "remark": "采购入库应付"
}
```

### 3.5 查询客户应收汇总（内部接口）

```
GET /finance/internal/customers/{id}/receivable-summary
```

**响应示例**：
```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "customerId": "6666666666666666666",
    "totalReceivableAmount": 100000.00,
    "totalReceivedAmount": 60000.00,
    "totalRemainingAmount": 40000.00,
    "overdueAmount": 8000.00,
    "pendingCount": 10,
    "overdueCount": 2
  }
}
```

### 3.6 创建凭证（内部接口）

```
POST /finance/internal/vouchers
```

**请求体**：
```json
{
  "voucherType": 4,
  "voucherDate": "2026-03-30",
  "sourceType": "OUTBOUND",
  "sourceId": "8888888888888888888",
  "sourceNo": "OUT20260330001",
  "description": "销售出库凭证",
  "entries": [
    {
      "accountCode": "1122",
      "accountName": "应收账款",
      "debitAmount": 9500.00,
      "creditAmount": 0.00,
      "customerId": "6666666666666666666",
      "description": "应收XX超市货款"
    },
    {
      "accountCode": "6001",
      "accountName": "主营业务收入",
      "debitAmount": 0.00,
      "creditAmount": 9500.00,
      "description": "销售出库收入"
    }
  ]
}
```

**请求参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| voucherType | Integer | 是 | 凭证类型 |
| voucherDate | String | 是 | 凭证日期 |
| sourceType | String | 否 | 来源类型 |
| sourceId | Long | 否 | 来源单据ID |
| sourceNo | String | 否 | 来源单据编号 |
| description | String | 否 | 摘要 |
| entries | List | 是 | 分录列表 |

**分录参数说明**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountCode | String | 是 | 科目编码 |
| accountName | String | 是 | 科目名称 |
| debitAmount | BigDecimal | 是 | 借方金额 |
| creditAmount | BigDecimal | 是 | 贷方金额 |
| customerId | Long | 否 | 往来客户ID |
| supplierId | Long | 否 | 往来供应商ID |
| description | String | 否 | 摘要 |

**响应示例**：
```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": "6666777788889999000",
    "voucherNo": "VQ2026030001",
    "voucherType": 4,
    "voucherDate": "2026-03-30",
    "accountingPeriod": "2026-03",
    "totalDebit": 9500.00,
    "totalCredit": 9500.00,
    "entryCount": 2,
    "status": 1
  }
}
```

---

## 4. 公共DTO定义

### 4.1 应收账款DTO

```java
/**
 * 应收账款查询DTO
 */
@Data
public class ReceivableQueryDTO {
    private Long customerId;
    private Integer status;
    private String startDate;
    private String endDate;
    private String keyword;
    private Integer overdueStatus;
}

/**
 * 应收账款创建DTO（内部接口）
 */
@Data
public class ReceivableCreateDTO {
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    private String customerName;
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;
    private Long outboundId;
    private String outboundNo;
    @NotNull(message = "应收类型不能为空")
    private Integer receivableType;
    @NotNull(message = "原始金额不能为空")
    @DecimalMin(value = "0.01", message = "原始金额必须大于0")
    private BigDecimal originalAmount;
    @NotNull(message = "开票日期不能为空")
    private String billingDate;
    @NotNull(message = "到期日期不能为空")
    private String dueDate;
    private String remark;
}

/**
 * 应收账款VO
 */
@Data
public class ReceivableVO {
    private String id;
    private String receivableNo;
    private Long customerId;
    private String customerName;
    private Long orderId;
    private String orderNo;
    private String outboundNo;
    private Integer receivableType;
    private String receivableTypeName;
    private BigDecimal originalAmount;
    private BigDecimal receivedAmount;
    private BigDecimal remainingAmount;
    private BigDecimal discountAmount;
    private Integer status;
    private String statusName;
    private String billingDate;
    private String dueDate;
    private Integer overdueDays;
    private String remark;
    private String createdAt;
}
```

### 4.2 收款单DTO

```java
/**
 * 收款单创建DTO
 */
@Data
public class ReceiptCreateDTO {
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    @NotNull(message = "收款类型不能为空")
    private Integer receiptType;
    @NotNull(message = "收款方式不能为空")
    private Integer receiptMethod;
    private Long accountId;
    private String accountName;
    @NotNull(message = "收款金额不能为空")
    @DecimalMin(value = "0.01", message = "收款金额必须大于0")
    private BigDecimal totalAmount;
    @NotNull(message = "收款日期不能为空")
    private String receiptDate;
    private String remark;
    private List<ReceiptItemDTO> items;
}

/**
 * 收款单核销明细DTO
 */
@Data
public class ReceiptItemDTO {
    @NotNull(message = "应收账款ID不能为空")
    private Long receivableId;
    @NotNull(message = "核销金额不能为空")
    @DecimalMin(value = "0.01", message = "核销金额必须大于0")
    private BigDecimal settlementAmount;
    private BigDecimal discountAmount;
}

/**
 * 收款单核销DTO
 */
@Data
public class ReceiptSettleDTO {
    @NotEmpty(message = "核销明细不能为空")
    private List<ReceiptItemDTO> items;
}
```

### 4.3 凭证DTO

```java
/**
 * 凭证创建DTO
 */
@Data
public class VoucherCreateDTO {
    @NotNull(message = "凭证类型不能为空")
    private Integer voucherType;
    @NotNull(message = "凭证日期不能为空")
    private String voucherDate;
    private String sourceType;
    private Long sourceId;
    private String sourceNo;
    private String description;
    @NotEmpty(message = "凭证分录不能为空")
    @Valid
    private List<VoucherEntryDTO> entries;
}

/**
 * 凭证分录DTO
 */
@Data
public class VoucherEntryDTO {
    @NotBlank(message = "科目编码不能为空")
    private String accountCode;
    @NotBlank(message = "科目名称不能为空")
    private String accountName;
    @NotNull(message = "借方金额不能为空")
    private BigDecimal debitAmount;
    @NotNull(message = "贷方金额不能为空")
    private BigDecimal creditAmount;
    private Long customerId;
    private Long supplierId;
    private String description;
}
```

---

## 5. Feign Client定义

### 5.1 FinanceInternalClient

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 财务服务内部接口客户端
 */
@FeignClient(name = "finance-svc", contextId = "financeInternalClient")
public interface FinanceInternalClient {

    /**
     * 查询应收账款
     */
    @GetMapping("/finance/internal/receivables/{id}")
    Result<ReceivableVO> getReceivable(@PathVariable("id") Long id);

    /**
     * 创建应收账款
     */
    @PostMapping("/finance/internal/receivables")
    Result<ReceivableVO> createReceivable(@RequestBody ReceivableCreateDTO dto);

    /**
     * 批量创建应收账款
     */
    @PostMapping("/finance/internal/receivables/batch")
    Result<List<ReceivableVO>> batchCreateReceivables(@RequestBody List<ReceivableCreateDTO> dtoList);

    /**
     * 冲抵应收账款
     */
    @PutMapping("/finance/internal/receivables/{id}/offset")
    Result<ReceivableVO> offsetReceivable(@PathVariable("id") Long id, @RequestBody ReceivableOffsetDTO dto);

    /**
     * 查询应付账款
     */
    @GetMapping("/finance/internal/payables/{id}")
    Result<PayableVO> getPayable(@PathVariable("id") Long id);

    /**
     * 创建应付账款
     */
    @PostMapping("/finance/internal/payables")
    Result<PayableVO> createPayable(@RequestBody PayableCreateDTO dto);

    /**
     * 冲抵应付账款
     */
    @PutMapping("/finance/internal/payables/{id}/offset")
    Result<PayableVO> offsetPayable(@PathVariable("id") Long id, @RequestBody PayableOffsetDTO dto);

    /**
     * 创建凭证
     */
    @PostMapping("/finance/internal/vouchers")
    Result<VoucherVO> createVoucher(@RequestBody VoucherCreateDTO dto);

    /**
     * 查询客户应收汇总
     */
    @GetMapping("/finance/internal/customers/{id}/receivable-summary")
    Result<CustomerReceivableSummaryVO> getCustomerReceivableSummary(@PathVariable("id") Long customerId);

    /**
     * 查询供应商应付汇总
     */
    @GetMapping("/finance/internal/suppliers/{id}/payable-summary")
    Result<SupplierPayableSummaryVO> getSupplierPayableSummary(@PathVariable("id") Long supplierId);
}
```

---

## 6. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [业务流程总览](../01-business-process-overview.md)
- [数据模型设计](./data-model.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
