# crm-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统客户关系管理模块

---

## 1. 接口概述

### 1.1 接口规范说明

**基础路径**：`/crm`

**接口分类**：
- **对外接口**：供前端调用，路径格式 `/crm/v1/{resource}`
- **内部接口**：供服务间调用，路径格式 `/crm/internal/v1/{resource}`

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
  "code": 250101,
  "message": "客户编码已存在",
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

**错误码结构**：6位数字，系统码为 25

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 250101 | 客户编码已存在 | 400 |
| 250102 | 客户不存在 | 404 |
| 250103 | 客户状态不允许操作 | 400 |
| 250104 | 信用额度不足 | 400 |
| 250105 | 客户存在关联订单，无法删除 | 400 |
| 250201 | 联系人不存在 | 404 |
| 250301 | 拜访记录不存在 | 404 |
| 250401 | 投诉建议不存在 | 404 |
| 250402 | 投诉状态不允许操作 | 400 |

---

## 2. 客户管理接口

### 2.1 客户列表查询

**接口说明**：分页查询客户列表

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/customers` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| customerName | string | 否 | 客户名称（模糊查询） |
| customerType | int | 否 | 客户类型 |
| status | int | 否 | 状态 |
| salespersonId | long | 否 | 销售员ID |
| city | string | 否 | 城市 |

**请求示例**：

```
GET /crm/v1/customers?page=1&size=10&customerName=超市&status=2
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
        "customerCode": "CUS001",
        "customerName": "幸福超市",
        "customerType": 1,
        "customerTypeName": "超市",
        "status": 2,
        "statusName": "正式客户",
        "creditLimit": 50000.00,
        "creditUsed": 12000.00,
        "availableCredit": 38000.00,
        "paymentDays": 30,
        "salespersonId": 9876543210987654321,
        "salespersonName": "张三",
        "phone": "13800138000",
        "city": "杭州",
        "address": "杭州市西湖区文三路100号",
        "totalOrderCount": 15,
        "totalOrderAmount": 125000.00,
        "lastOrderTime": "2026-03-28T14:30:00Z"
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

### 2.2 客户详情查询

**接口说明**：查询单个客户详细信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/customers/{id}` |
| 方法 | GET |
| 认证 | 需要登录 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 客户ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "customerCode": "CUS001",
    "customerName": "幸福超市",
    "customerType": 1,
    "customerTypeName": "超市",
    "status": 2,
    "statusName": "正式客户",
    "creditLimit": 50000.00,
    "creditUsed": 12000.00,
    "availableCredit": 38000.00,
    "paymentDays": 30,
    "salespersonId": 9876543210987654321,
    "salespersonName": "张三",
    "province": "浙江省",
    "city": "杭州市",
    "district": "西湖区",
    "address": "文三路100号",
    "phone": "13800138000",
    "email": "xfcs@example.com",
    "businessLicense": "91330100XXXXXX",
    "taxNumber": "91330100XXXXXX",
    "bankName": "工商银行西湖支行",
    "bankAccount": "1234567890",
    "totalOrderCount": 15,
    "totalOrderAmount": 125000.00,
    "totalPaidAmount": 100000.00,
    "lastOrderTime": "2026-03-28T14:30:00Z",
    "lastPaymentTime": "2026-03-25T10:00:00Z",
    "remark": "优质客户",
    "createdAt": "2025-06-15T09:00:00Z",
    "createdBy": 1111111111111111111,
    "createdByName": "管理员"
  }
}
```

---

### 2.3 客户创建

**接口说明**：创建新客户

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/v1/customers` |
| 方法 | POST |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "customerCode": "CUS002",
  "customerName": "便民便利店",
  "customerType": 2,
  "creditLimit": 10000.00,
  "paymentDays": 15,
  "salespersonId": 9876543210987654321,
  "province": "浙江省",
  "city": "杭州市",
  "district": "余杭区",
  "address": "仓前街道XXX号",
  "phone": "13900139000",
  "email": "bmcs@example.com",
  "remark": "新开发客户"
}
```

**请求字段说明**：

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerCode | string | 是 | 客户编码，唯一 |
| customerName | string | 是 | 客户名称 |
| customerType | int | 是 | 客户类型 |
| creditLimit | decimal | 是 | 信用额度 |
| paymentDays | int | 是 | 账期（天） |
| salespersonId | long | 否 | 销售员ID |
| province | string | 否 | 省份 |
| city | string | 否 | 城市 |
| district | string | 否 | 区/县 |
| address | string | 否 | 详细地址 |
| phone | string | 否 | 联系电话 |
| email | string | 否 | 邮箱 |

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1234567890123456790,
    "customerCode": "CUS002",
    "customerName": "便民便利店"
  }
}
```

---

### 2.4 客户更新

**接口说明**：更新客户信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/customers/{id}` |
| 方法 | PUT |
| 认证 | 需要登录 |
| Content-Type | application/json |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 客户ID |

**请求体**：

```json
{
  "customerName": "便民便利店（余杭店）",
  "creditLimit": 15000.00,
  "paymentDays": 30,
  "phone": "13900139001",
  "address": "仓前街道YYY号"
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

### 2.5 客户删除

**接口说明**：软删除客户（仅潜在客户可删除）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `DELETE /crm/v1/customers/{id}` |
| 方法 | DELETE |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

---

### 2.6 客户状态变更

**接口说明**：变更客户状态

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/customers/{id}/status` |
| 方法 | PUT |
| 认证 | 需要登录 |
| Content-Type | application/json |

**请求体**：

```json
{
  "status": 2,
  "remark": "客户资质审核通过，转为正式客户"
}
```

**状态变更规则**：

| 当前状态 | 可变更状态 |
|----------|------------|
| 潜在客户(1) | 正式客户(2) |
| 正式客户(2) | 停用客户(3)、黑名单(4) |
| 停用客户(3) | 正式客户(2)、黑名单(4) |
| 黑名单(4) | 无 |

---

### 2.7 客户下拉列表

**接口说明**：获取客户下拉选项（用于订单选择客户等场景）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/customers/options` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerName | string | 否 | 客户名称（模糊查询） |
| status | int | 否 | 状态，默认查询正式客户 |
| salespersonId | long | 否 | 销售员ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1234567890123456789,
      "customerCode": "CUS001",
      "customerName": "幸福超市",
      "phone": "13800138000"
    },
    {
      "id": 1234567890123456790,
      "customerCode": "CUS002",
      "customerName": "便民便利店",
      "phone": "13900139000"
    }
  ]
}
```

---

## 3. 联系人管理接口

### 3.1 联系人列表查询

**接口说明**：查询客户下的联系人列表

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/customers/{customerId}/contacts` |
| 方法 | GET |
| 认证 | 需要登录 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1111111111111111111,
      "customerId": 1234567890123456789,
      "customerName": "幸福超市",
      "contactName": "李四",
      "position": "店长",
      "phone": "0571-88888888",
      "mobile": "13700137000",
      "email": "lisi@example.com",
      "isDefault": 1,
      "isDecisionMaker": 1
    }
  ]
}
```

---

### 3.2 联系人创建

**接口说明**：创建客户联系人

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/v1/customers/{customerId}/contacts` |
| 方法 | POST |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "contactName": "王五",
  "position": "采购经理",
  "phone": "0571-88888889",
  "mobile": "13800138001",
  "email": "wangwu@example.com",
  "isDefault": 0,
  "isDecisionMaker": 1
}
```

---

### 3.3 联系人更新

**接口说明**：更新联系人信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/contacts/{id}` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

### 3.4 联系人删除

**接口说明**：删除联系人

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `DELETE /crm/v1/contacts/{id}` |
| 方法 | DELETE |
| 认证 | 需要登录 |

---

### 3.5 设置默认联系人

**接口说明**：设置客户的默认联系人

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/contacts/{id}/default` |
| 方法 | PUT |
| 认证 | 需要登录 |

---

## 4. 拜访记录接口

### 4.1 拜访记录列表

**接口说明**：分页查询拜访记录

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/visits` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| customerId | long | 否 | 客户ID |
| salespersonId | long | 否 | 拜访人ID |
| visitType | int | 否 | 拜访类型 |
| startTime | string | 否 | 开始时间 |
| endTime | string | 否 | 结束时间 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 2222222222222222222,
        "customerId": 1234567890123456789,
        "customerName": "幸福超市",
        "salespersonId": 9876543210987654321,
        "salespersonName": "张三",
        "visitType": 1,
        "visitTypeName": "上门拜访",
        "visitTime": "2026-03-28T14:00:00Z",
        "visitDuration": 45,
        "visitPurpose": 1,
        "visitPurposeName": "日常维护",
        "content": "了解近期销售情况，客户反馈良好",
        "result": "客户满意，计划增加订单量",
        "nextAction": "下周送新品样品",
        "nextVisitTime": "2026-04-04T14:00:00Z"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1
  }
}
```

---

### 4.2 拜访记录创建

**接口说明**：创建拜访记录

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/v1/visits` |
| 方法 | POST |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "customerId": 1234567890123456789,
  "visitType": 1,
  "visitTime": "2026-03-28T14:00:00Z",
  "visitDuration": 45,
  "visitPurpose": 1,
  "content": "了解近期销售情况",
  "result": "客户反馈良好",
  "nextAction": "下周送新品样品",
  "nextVisitTime": "2026-04-04T14:00:00Z",
  "location": "杭州市西湖区文三路100号",
  "latitude": 30.287601,
  "longitude": 120.127912,
  "photos": [
    "https://oss.example.com/visit/photo1.jpg",
    "https://oss.example.com/visit/photo2.jpg"
  ]
}
```

---

### 4.3 拜访记录详情

**接口说明**：查询拜访记录详情

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/visits/{id}` |
| 方法 | GET |
| 认证 | 需要登录 |

---

### 4.4 拜访统计

**接口说明**：统计拜访数据

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/visits/statistics` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | string | 是 | 统计维度：salesperson/customer |
| startTime | string | 是 | 开始时间 |
| endTime | string | 是 | 结束时间 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "dimensionId": 9876543210987654321,
      "dimensionName": "张三",
      "totalCount": 25,
      "visitTypeDistribution": {
        "上门拜访": 15,
        "电话沟通": 8,
        "微信沟通": 2
      }
    }
  ]
}
```

---

## 5. 投诉建议接口

### 5.1 投诉建议列表

**接口说明**：分页查询投诉建议

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/v1/complaints` |
| 方法 | GET |
| 认证 | 需要登录 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| customerId | long | 否 | 客户ID |
| complaintType | int | 否 | 投诉类型 |
| status | int | 否 | 状态 |
| handlerId | long | 否 | 处理人ID |
| startTime | string | 否 | 开始时间 |
| endTime | string | 否 | 结束时间 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 3333333333333333333,
        "complaintNo": "CP202603280001",
        "customerId": 1234567890123456789,
        "customerName": "幸福超市",
        "contactName": "李四",
        "contactPhone": "13700137000",
        "complaintType": 1,
        "complaintTypeName": "投诉",
        "complaintCategory": 1,
        "complaintCategoryName": "产品质量",
        "priority": 2,
        "priorityName": "普通",
        "status": 2,
        "statusName": "处理中",
        "title": "饮料瓶身破损",
        "orderNo": "SO202603270001",
        "handlerId": 9876543210987654321,
        "handlerName": "张三",
        "handleTime": "2026-03-28T10:00:00Z",
        "createdAt": "2026-03-28T08:30:00Z"
      }
    ],
    "total": 20,
    "size": 10,
    "current": 1
  }
}
```

---

### 5.2 投诉建议创建

**接口说明**：创建投诉或建议

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/v1/complaints` |
| 方法 | POST |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "customerId": 1234567890123456789,
  "contactName": "李四",
  "contactPhone": "13700137000",
  "complaintType": 1,
  "complaintCategory": 1,
  "priority": 2,
  "title": "饮料瓶身破损",
  "content": "3月27日送货的饮料中，有5瓶瓶身破损，请处理",
  "orderNo": "SO202603270001",
  "attachments": [
    "https://oss.example.com/complaint/img1.jpg"
  ]
}
```

---

### 5.3 投诉处理

**接口说明**：处理投诉建议

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/complaints/{id}/handle` |
| 方法 | PUT |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "handleResult": "已安排换货，预计明天送达。同时已通知仓库加强出货检查。",
  "handleAttachments": [
    "https://oss.example.com/complaint/handle1.jpg"
  ]
}
```

---

### 5.4 投诉状态变更

**接口说明**：变更投诉状态

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/complaints/{id}/status` |
| 方法 | PUT |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "status": 3
}
```

---

### 5.5 投诉满意度评价

**接口说明**：客户对投诉处理进行满意度评价

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `PUT /crm/v1/complaints/{id}/satisfaction` |
| 方法 | PUT |
| 认证 | 需要登录 |

**请求体**：

```json
{
  "satisfaction": 4,
  "feedback": "处理及时，服务态度好"
}
```

---

## 6. 内部接口（Feign Client）

### 6.1 接口清单

| 序号 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 1 | GET | `/crm/internal/v1/customers/{id}` | 查询客户信息 |
| 2 | POST | `/crm/internal/v1/customers/batch` | 批量查询客户 |
| 3 | GET | `/crm/internal/v1/customers/{id}/credit` | 查询客户信用额度 |
| 4 | POST | `/crm/internal/v1/customers/{id}/credit/deduct` | 扣减信用额度 |
| 5 | POST | `/crm/internal/v1/customers/{id}/credit/release` | 释放信用额度 |

### 6.2 查询客户信息

**接口说明**：根据ID查询客户信息（供 order-svc、finance-svc 等调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/internal/v1/customers/{id}` |
| 方法 | GET |

**Feign Client 定义**：

```java
@FeignClient(name = "crm-svc", contextId = "crmInternalClient")
public interface CrmInternalClient {

    /**
     * 根据ID查询客户
     * @param id 客户ID
     * @return 客户信息
     */
    @GetMapping("/crm/internal/v1/customers/{id}")
    Result<CustomerDTO> getCustomerById(@PathVariable("id") Long id);
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "customerCode": "CUS001",
    "customerName": "幸福超市",
    "customerType": 1,
    "status": 2,
    "creditLimit": 50000.00,
    "creditUsed": 12000.00,
    "paymentDays": 30,
    "salespersonId": 9876543210987654321,
    "salespersonName": "张三",
    "phone": "13800138000",
    "address": "杭州市西湖区文三路100号"
  }
}
```

---

### 6.3 批量查询客户

**接口说明**：批量查询客户信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/internal/v1/customers/batch` |
| 方法 | POST |
| Content-Type | application/json |

**Feign Client 定义**：

```java
/**
 * 批量查询客户
 * @param ids 客户ID列表
 * @return 客户列表
 */
@PostMapping("/crm/internal/v1/customers/batch")
Result<List<CustomerDTO>> batchGetCustomers(@RequestBody List<Long> ids);
```

**请求体**：

```json
[1234567890123456789, 1234567890123456790]
```

---

### 6.4 查询客户信用额度

**接口说明**：查询客户信用额度信息

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `GET /crm/internal/v1/customers/{id}/credit` |
| 方法 | GET |

**Feign Client 定义**：

```java
/**
 * 查询客户信用额度
 * @param id 客户ID
 * @return 信用额度信息
 */
@GetMapping("/crm/internal/v1/customers/{id}/credit")
Result<CustomerCreditDTO> getCustomerCredit(@PathVariable("id") Long id);
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "customerId": 1234567890123456789,
    "customerName": "幸福超市",
    "creditLimit": 50000.00,
    "creditUsed": 12000.00,
    "availableCredit": 38000.00,
    "paymentDays": 30
  }
}
```

---

### 6.5 扣减信用额度

**接口说明**：扣减客户信用额度（订单创建时调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/internal/v1/customers/{id}/credit/deduct` |
| 方法 | POST |
| Content-Type | application/json |

**Feign Client 定义**：

```java
/**
 * 扣减信用额度
 * @param id 客户ID
 * @param dto 扣减请求
 * @return 扣减结果
 */
@PostMapping("/crm/internal/v1/customers/{id}/credit/deduct")
Result<Void> deductCredit(
    @PathVariable("id") Long id,
    @RequestBody CreditDeductDTO dto
);
```

**请求体**：

```json
{
  "amount": 5000.00,
  "orderId": 1111111111111111111,
  "orderNo": "SO202603280001",
  "remark": "销售订单占用"
}
```

**请求字段说明**：

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| amount | decimal | 是 | 扣减金额 |
| orderId | long | 是 | 关联订单ID |
| orderNo | string | 是 | 关联订单号 |
| remark | string | 否 | 备注 |

**业务规则**：
- 扣减前校验可用额度是否充足
- 可用额度 = 信用额度 - 已用额度
- 若可用额度 < 扣减金额，返回错误 250104

---

### 6.6 释放信用额度

**接口说明**：释放信用额度（订单取消时调用）

**请求信息**：

| 项目 | 说明 |
|------|------|
| URL | `POST /crm/internal/v1/customers/{id}/credit/release` |
| 方法 | POST |
| Content-Type | application/json |

**请求体**：

```json
{
  "amount": 5000.00,
  "orderId": 1111111111111111111,
  "orderNo": "SO202603280001",
  "remark": "订单取消释放"
}
```

---

## 7. 公共 DTO 定义

### 7.1 CustomerDTO

```java
@Data
public class CustomerDTO {
    private Long id;
    private String customerCode;
    private String customerName;
    private Integer customerType;
    private String customerTypeName;
    private Integer status;
    private String statusName;
    private BigDecimal creditLimit;
    private BigDecimal creditUsed;
    private BigDecimal availableCredit;
    private Integer paymentDays;
    private Long salespersonId;
    private String salespersonName;
    private String province;
    private String city;
    private String district;
    private String address;
    private String phone;
    private String email;
}
```

### 7.2 CustomerCreditDTO

```java
@Data
public class CustomerCreditDTO {
    private Long customerId;
    private String customerName;
    private BigDecimal creditLimit;
    private BigDecimal creditUsed;
    private BigDecimal availableCredit;
    private Integer paymentDays;
}
```

### 7.3 CreditDeductDTO

```java
@Data
public class CreditDeductDTO {
    @NotNull(message = "扣减金额不能为空")
    @DecimalMin(value = "0.01", message = "扣减金额必须大于0")
    private BigDecimal amount;
    
    @NotNull(message = "订单ID不能为空")
    private Long orderId;
    
    @NotBlank(message = "订单号不能为空")
    private String orderNo;
    
    private String remark;
}
```

---

## 8. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [数据模型设计](./data-model.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
