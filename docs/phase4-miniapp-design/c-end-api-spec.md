# C端API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-04-01
> **适用范围**：快消品供应链ERP系统微信小程序商城C端接口

---

## 1. 接口概述

### 1.1 C端API设计原则

| 原则 | 说明 |
|------|------|
| 路径隔离 | 所有C端API统一使用 `/app/` 路径前缀，与B端API完全隔离 |
| 认证隔离 | C端使用微信授权登录，签发独立JWT Token，与B端Token隔离 |
| 数据隔离 | C端用户仅能访问自己的数据，强制数据权限控制 |
| 简化设计 | C端接口设计简洁，减少请求次数，优化移动端体验 |

### 1.2 接口基础信息

| 属性 | 值 |
|------|------|
| 基础路径 | `/app` |
| 协议 | HTTPS |
| 数据格式 | JSON |
| 字符编码 | UTF-8 |
| 认证方式 | Bearer Token (JWT) - C端专用 |

### 1.3 服务模块划分

| 服务 | 路径前缀 | 说明 |
|------|----------|------|
| 认证服务 | `/app/auth` | 微信登录、Token管理 |
| 商品服务 | `/app/products` | 商品浏览、分类、搜索 |
| 客户服务 | `/app/customer` | 客户信息、收货地址 |
| 订单服务 | `/app/orders` | 订单创建、查询、操作 |
| 营销服务 | `/app/marketing` | 促销活动、优惠券 |

---

## 2. 认证规范

### 2.1 微信小程序登录流程

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│  小程序端    │     │  后端服务    │     │  微信服务器  │     │   数据库    │
└──────┬──────┘     └──────┬──────┘     └──────┬──────┘     └──────┬──────┘
       │                    │                    │                    │
       │ 1. wx.login()      │                    │                    │
       │ ─────────────────> │                    │                    │
       │                    │                    │                    │
       │     返回 code      │                    │                    │
       │ <───────────────── │                    │                    │
       │                    │                    │                    │
       │ 2. POST /app/auth/wx-login              │                    │
       │    {code, encryptedData, iv}            │                    │
       │ ───────────────────────────────────────>│                    │
       │                    │                    │                    │
       │                    │ 3. code2Session    │                    │
       │                    │ ──────────────────>│                    │
       │                    │                    │                    │
       │                    │  openid, session_key                    │
       │                    │ <──────────────────│                    │
       │                    │                    │                    │
       │                    │ 4. 查询/创建用户   │                    │
       │                    │ ──────────────────────────────────────>│
       │                    │                    │                    │
       │                    │      用户信息      │                    │
       │                    │ <──────────────────────────────────────│
       │                    │                    │                    │
       │ 5. JWT Token + 客户信息                  │                    │
       │ <───────────────────────────────────────│                    │
       │                    │                    │                    │
```

### 2.2 Token规范

**Token生成规则：**

| 属性 | B端Token | C端Token |
|------|----------|----------|
| 前缀 | `erp_b_` | `erp_c_` |
| 用户标识 | userId | customerId |
| 有效期 | 2小时 | 7天 |
| 刷新周期 | 30天 | 30天 |

**JWT Payload结构（C端）：**

```json
{
  "sub": "1234567890123456789",
  "type": "customer",
  "openid": "oXXXX_xxxxxxxxxxxxxx",
  "exp": 1712000000,
  "iat": 1711395200,
  "jti": "unique-token-id"
}
```

### 2.3 请求头规范

**必需请求头：**

```
Authorization: Bearer {token}
Content-Type: application/json
Accept: application/json
X-Client-Type: miniprogram
X-Client-Version: 1.0.0
```

---

## 3. 通用响应格式

### 3.1 成功响应

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

### 3.2 分页响应

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [ ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

### 3.3 错误响应

```json
{
  "code": 110001,
  "message": "微信登录失败",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

## 4. C端错误码规范

### 4.1 错误码结构

**6位数字错误码结构：**

```
├── 系统码 (2位): 11-C端通用错误
├── 业务域 (2位): 01-认证 02-商品 03-客户 04-订单 05-营销
└── 序号 (2位): 具体错误序号
```

### 4.2 C端错误码定义

**C端通用错误码（11xxxx）：**

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 110001 | 微信登录失败 | 401 |
| 110002 | Token无效或已过期 | 401 |
| 110003 | Token刷新失败 | 401 |
| 110004 | 用户未授权手机号 | 403 |
| 110005 | 客户账号已停用 | 403 |
| 110006 | 请求参数校验失败 | 400 |
| 110007 | 请求过于频繁 | 429 |

**C端商品服务错误码（112xxx）：**

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 112001 | 商品不存在 | 404 |
| 112002 | 商品已下架 | 400 |
| 112003 | 商品库存不足 | 400 |
| 112004 | SKU不存在 | 404 |
| 112005 | 分类不存在 | 404 |

**C端客户服务错误码（113xxx）：**

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 113001 | 客户信息不存在 | 404 |
| 113002 | 收货地址不存在 | 404 |
| 113003 | 收货地址数量超限 | 400 |
| 113004 | 默认地址不能删除 | 400 |
| 113005 | 地址信息不完整 | 400 |

**C端订单服务错误码（114xxx）：**

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 114001 | 订单不存在 | 404 |
| 114002 | 订单状态不允许操作 | 400 |
| 114003 | 订单明细为空 | 400 |
| 114004 | 商品库存不足 | 400 |
| 114005 | 订单金额计算错误 | 400 |
| 114006 | 订单已取消 | 400 |
| 114007 | 订单已完成 | 400 |
| 114008 | 非本人订单 | 403 |

**C端营销服务错误码（115xxx）：**

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 115001 | 优惠券不存在 | 404 |
| 115002 | 优惠券已领完 | 400 |
| 115003 | 优惠券已领取 | 400 |
| 115004 | 优惠券已过期 | 400 |
| 115005 | 优惠券已使用 | 400 |
| 115006 | 不满足使用条件 | 400 |
| 115007 | 促销活动不存在 | 404 |
| 115008 | 促销活动已结束 | 400 |

---

## 5. 接口详细定义

### 5.1 认证服务接口（system-svc）

#### 5.1.1 微信小程序登录

**接口说明**：微信小程序登录，获取Token和客户信息。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /app/auth/wx-login` |
| 认证 | 否（白名单） |
| Content-Type | application/json |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| code | String | 是 | wx.login()返回的code |
| encryptedData | String | 否 | 加密的用户数据（用于获取手机号） |
| iv | String | 否 | 加密算法初始向量 |

**请求示例**：

```json
{
  "code": "081xxxxxx",
  "encryptedData": "xxxxxx",
  "iv": "xxxxxx=="
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "erp_c_eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "erp_c_r_xxxxxxxxxxxxxxxx",
    "expiresIn": 604800,
    "customerInfo": {
      "id": 1234567890123456789,
      "customerCode": "C202604010001",
      "customerName": "幸福超市",
      "phone": "138****8000",
      "avatar": "https://xxx.com/avatar.png",
      "status": 2,
      "isFirstLogin": false
    }
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 110001 | 微信登录失败 |
| 110004 | 用户未授权手机号 |
| 110005 | 客户账号已停用 |

---

#### 5.1.2 刷新Token

**接口说明**：刷新C端Token。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /app/auth/refresh` |
| 认证 | 否（需要refreshToken） |
| Content-Type | application/json |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| refreshToken | String | 是 | 刷新令牌 |

**请求示例**：

```json
{
  "refreshToken": "erp_c_r_xxxxxxxxxxxxxxxx"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "刷新成功",
  "data": {
    "token": "erp_c_eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "erp_c_r_xxxxxxxxxxxxxxxx",
    "expiresIn": 604800
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 110003 | Token刷新失败 |
| 110002 | Token无效或已过期 |

---

#### 5.1.3 获取当前登录客户信息

**接口说明**：获取当前登录客户的详细信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/auth/profile` |
| 认证 | 是 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "customerCode": "C202604010001",
    "customerName": "幸福超市",
    "customerType": 1,
    "customerTypeName": "超市",
    "phone": "13800138000",
    "avatar": "https://xxx.com/avatar.png",
    "status": 2,
    "statusName": "正式客户",
    "creditLimit": 50000.00,
    "creditUsed": 12000.00,
    "availableCredit": 38000.00,
    "paymentDays": 30,
    "province": "浙江省",
    "city": "杭州市",
    "district": "西湖区",
    "address": "文三路100号",
    "totalOrderCount": 56,
    "totalOrderAmount": 125000.00,
    "defaultAddress": {
      "id": 1111111111111111111,
      "receiverName": "李四",
      "receiverPhone": "13900139000",
      "province": "浙江省",
      "city": "杭州市",
      "district": "西湖区",
      "address": "文三路100号",
      "fullAddress": "浙江省杭州市西湖区文三路100号"
    }
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

### 5.2 商品服务接口（basics-svc）

#### 5.2.1 商品分类列表

**接口说明**：获取商品分类树形结构。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/categories` |
| 认证 | 是 |

**请求参数**：无

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1000000000000001,
      "categoryName": "饮料",
      "categoryCode": "CAT001",
      "icon": "https://xxx.com/icon-drink.png",
      "sortOrder": 1,
      "children": [
        {
          "id": 1000000000000002,
          "categoryName": "碳酸饮料",
          "categoryCode": "CAT001-01",
          "parentId": 1000000000000001,
          "icon": "https://xxx.com/icon-cola.png",
          "sortOrder": 1,
          "children": []
        },
        {
          "id": 1000000000000003,
          "categoryName": "果汁饮料",
          "categoryCode": "CAT001-02",
          "parentId": 1000000000000001,
          "icon": "https://xxx.com/icon-juice.png",
          "sortOrder": 2,
          "children": []
        }
      ]
    },
    {
      "id": 1000000000000010,
      "categoryName": "零食",
      "categoryCode": "CAT002",
      "icon": "https://xxx.com/icon-snack.png",
      "sortOrder": 2,
      "children": []
    }
  ],
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.2.2 商品列表

**接口说明**：分页查询商品列表，支持分类筛选和搜索。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/products` |
| 认证 | 是 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10，最大50 |
| categoryId | long | 否 | 分类ID |
| keyword | string | 否 | 搜索关键词（商品名称/编码） |
| sortField | string | 否 | 排序字段：price/sales/createdAt |
| sortOrder | string | 否 | 排序方向：asc/desc |

**请求示例**：

```
GET /app/products?page=1&size=10&categoryId=1000000000000002&keyword=可乐&sortField=sales&sortOrder=desc
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 2000000000000001,
        "productCode": "P001",
        "productName": "可口可乐",
        "categoryId": 1000000000000002,
        "categoryName": "碳酸饮料",
        "mainImage": "https://xxx.com/coke.png",
        "skuList": [
          {
            "id": 3000000000000001,
            "skuCode": "P001-500ml",
            "skuName": "可口可乐500ml",
            "spec": "500ml/瓶",
            "unit": "瓶",
            "barcode": "6901234567890",
            "salePrice": 3.50,
            "minPrice": 3.00,
            "stockQty": 1000,
            "stockStatus": "充足"
          },
          {
            "id": 3000000000000002,
            "skuCode": "P001-1L",
            "skuName": "可口可乐1L",
            "spec": "1L/瓶",
            "unit": "瓶",
            "barcode": "6901234567891",
            "salePrice": 6.00,
            "minPrice": 5.00,
            "stockQty": 500,
            "stockStatus": "充足"
          }
        ],
        "defaultSku": {
          "id": 3000000000000001,
          "skuCode": "P001-500ml",
          "skuName": "可口可乐500ml",
          "spec": "500ml/瓶",
          "unit": "瓶",
          "salePrice": 3.50
        },
        "salesCount": 1500,
        "isHot": true,
        "isNew": false,
        "promotionTag": "满100减10"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.2.3 商品详情

**接口说明**：获取商品详细信息，包含所有SKU和库存状态。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/products/{id}` |
| 认证 | 是 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 商品ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 2000000000000001,
    "productCode": "P001",
    "productName": "可口可乐",
    "categoryId": 1000000000000002,
    "categoryName": "碳酸饮料",
    "categoryPath": "饮料/碳酸饮料",
    "brand": "可口可乐",
    "origin": "中国",
    "mainImage": "https://xxx.com/coke.png",
    "images": [
      "https://xxx.com/coke-1.png",
      "https://xxx.com/coke-2.png"
    ],
    "description": "可口可乐碳酸饮料，经典口味",
    "skuList": [
      {
        "id": 3000000000000001,
        "skuCode": "P001-500ml",
        "skuName": "可口可乐500ml",
        "spec": "500ml/瓶",
        "unit": "瓶",
        "barcode": "6901234567890",
        "salePrice": 3.50,
        "minPrice": 3.00,
        "costPrice": 2.00,
        "stockQty": 1000,
        "stockStatus": "充足",
        "boxSpec": 24,
        "weight": 0.55,
        "volume": 0.0005
      },
      {
        "id": 3000000000000002,
        "skuCode": "P001-1L",
        "skuName": "可口可乐1L",
        "spec": "1L/瓶",
        "unit": "瓶",
        "barcode": "6901234567891",
        "salePrice": 6.00,
        "minPrice": 5.00,
        "costPrice": 3.50,
        "stockQty": 500,
        "stockStatus": "充足",
        "boxSpec": 12,
        "weight": 1.1,
        "volume": 0.001
      }
    ],
    "salesCount": 1500,
    "isHot": true,
    "isNew": false,
    "status": 1,
    "promotionList": [
      {
        "id": 5000000000000001,
        "promotionName": "满减活动",
        "promotionType": "FULL_REDUCTION",
        "promotionTag": "满100减10"
      }
    ],
    "createdAt": "2026-01-01T00:00:00Z"
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 112001 | 商品不存在 |
| 112002 | 商品已下架 |

---

#### 5.2.4 推荐商品列表

**接口说明**：获取推荐商品列表（首页推荐、热销商品）。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/products/recommend` |
| 认证 | 是 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | string | 否 | 推荐类型：hot/new/default，默认default |
| size | int | 否 | 数量，默认10，最大20 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 2000000000000001,
      "productCode": "P001",
      "productName": "可口可乐",
      "mainImage": "https://xxx.com/coke.png",
      "defaultSku": {
        "id": 3000000000000001,
        "skuCode": "P001-500ml",
        "skuName": "可口可乐500ml",
        "spec": "500ml/瓶",
        "salePrice": 3.50
      },
      "salesCount": 1500,
      "isHot": true,
      "promotionTag": "满100减10"
    }
  ],
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.2.5 首页轮播图

**接口说明**：获取首页轮播图列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/banners` |
| 认证 | 是 |

**请求参数**：无

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "title": "春节促销",
      "imageUrl": "https://xxx.com/banner1.png",
      "linkType": "promotion",
      "linkValue": "5000000000000001",
      "sortOrder": 1
    },
    {
      "id": 2,
      "title": "新品上市",
      "imageUrl": "https://xxx.com/banner2.png",
      "linkType": "product",
      "linkValue": "2000000000000010",
      "sortOrder": 2
    }
  ],
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

### 5.3 客户服务接口（crm-svc）

#### 5.3.1 获取客户信息

**接口说明**：获取当前登录客户的详细信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/customer/profile` |
| 认证 | 是 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "customerCode": "C202604010001",
    "customerName": "幸福超市",
    "customerType": 1,
    "customerTypeName": "超市",
    "phone": "13800138000",
    "avatar": "https://xxx.com/avatar.png",
    "status": 2,
    "statusName": "正式客户",
    "creditLimit": 50000.00,
    "creditUsed": 12000.00,
    "availableCredit": 38000.00,
    "paymentDays": 30,
    "province": "浙江省",
    "city": "杭州市",
    "district": "西湖区",
    "address": "文三路100号",
    "businessLicense": "91330000XXXX",
    "totalOrderCount": 56,
    "totalOrderAmount": 125000.00
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.3.2 更新客户信息

**接口说明**：更新当前登录客户的信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /app/customer/profile` |
| 认证 | 是 |
| Content-Type | application/json |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerName | String | 否 | 客户名称 |
| phone | String | 否 | 联系电话 |
| avatar | String | 否 | 头像URL |
| province | String | 否 | 省份 |
| city | String | 否 | 城市 |
| district | String | 否 | 区/县 |
| address | String | 否 | 详细地址 |

**请求示例**：

```json
{
  "customerName": "幸福超市（总店）",
  "phone": "13800138001",
  "province": "浙江省",
  "city": "杭州市",
  "district": "西湖区",
  "address": "文三路200号"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "更新成功",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.3.3 收货地址列表

**接口说明**：获取当前客户的收货地址列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/customer/addresses` |
| 认证 | 是 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1111111111111111111,
      "receiverName": "李四",
      "receiverPhone": "13900139000",
      "province": "浙江省",
      "city": "杭州市",
      "district": "西湖区",
      "address": "文三路100号",
      "fullAddress": "浙江省杭州市西湖区文三路100号",
      "isDefault": true,
      "longitude": 120.130000,
      "latitude": 30.260000
    },
    {
      "id": 1111111111111111112,
      "receiverName": "王五",
      "receiverPhone": "13900139001",
      "province": "浙江省",
      "city": "杭州市",
      "district": "滨江区",
      "address": "江南大道200号",
      "fullAddress": "浙江省杭州市滨江区江南大道200号",
      "isDefault": false,
      "longitude": null,
      "latitude": null
    }
  ],
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.3.4 新增收货地址

**接口说明**：新增收货地址。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /app/customer/addresses` |
| 认证 | 是 |
| Content-Type | application/json |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| receiverName | String | 是 | 收货人姓名 |
| receiverPhone | String | 是 | 收货人电话 |
| province | String | 是 | 省份 |
| city | String | 是 | 城市 |
| district | String | 是 | 区/县 |
| address | String | 是 | 详细地址 |
| isDefault | Boolean | 否 | 是否默认地址，默认false |
| longitude | Double | 否 | 经度 |
| latitude | Double | 否 | 纬度 |

**请求示例**：

```json
{
  "receiverName": "赵六",
  "receiverPhone": "13900139002",
  "province": "浙江省",
  "city": "杭州市",
  "district": "余杭区",
  "address": "文一西路500号",
  "isDefault": false
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "添加成功",
  "data": {
    "id": 1111111111111111113
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 113003 | 收货地址数量超限（最多20个） |
| 113005 | 地址信息不完整 |

---

#### 5.3.5 修改收货地址

**接口说明**：修改收货地址。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /app/customer/addresses/{id}` |
| 认证 | 是 |
| Content-Type | application/json |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 地址ID |

**请求参数**：同新增地址

**响应示例**：

```json
{
  "code": 200,
  "message": "更新成功",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 113002 | 收货地址不存在 |

---

#### 5.3.6 删除收货地址

**接口说明**：删除收货地址。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /app/customer/addresses/{id}` |
| 认证 | 是 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 地址ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 113002 | 收货地址不存在 |
| 113004 | 默认地址不能删除 |

---

#### 5.3.7 设为默认地址

**接口说明**：将指定地址设为默认地址。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /app/customer/addresses/{id}/default` |
| 认证 | 是 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 地址ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "设置成功",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

### 5.4 订单服务接口（order-svc）

#### 5.4.1 创建销售订单

**接口说明**：创建销售订单（购物车结算）。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /app/orders` |
| 认证 | 是 |
| Content-Type | application/json |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| addressId | Long | 是 | 收货地址ID |
| items | Array | 是 | 订单明细列表 |
| couponId | Long | 否 | 优惠券ID |
| remark | String | 否 | 订单备注 |
| expectedDeliveryDate | String | 否 | 期望配送日期 |

**items数组元素**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| skuId | Long | 是 | SKU ID |
| quantity | Integer | 是 | 数量 |

**请求示例**：

```json
{
  "addressId": 1111111111111111111,
  "items": [
    {
      "skuId": 3000000000000001,
      "quantity": 50
    },
    {
      "skuId": 3000000000000002,
      "quantity": 30
    }
  ],
  "couponId": 6000000000000001,
  "remark": "请下午配送",
  "expectedDeliveryDate": "2026-04-03"
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "下单成功",
  "data": {
    "orderId": 4000000000000001,
    "orderNo": "SO202604010001"
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 114003 | 订单明细为空 |
| 114004 | 商品库存不足 |
| 114005 | 订单金额计算错误 |
| 113002 | 收货地址不存在 |

---

#### 5.4.2 订单列表

**接口说明**：分页查询当前客户的订单列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/orders` |
| 认证 | 是 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| orderStatus | int | 否 | 订单状态筛选 |
| paymentStatus | int | 否 | 支付状态筛选 |
| deliveryStatus | int | 否 | 配送状态筛选 |

**订单状态枚举**：

| 值 | 名称 | 说明 |
|----|------|------|
| 1 | 待确认 | 新建订单，待审核 |
| 2 | 已取消 | 订单已取消 |
| 3 | 已确认 | 订单已确认，待配送 |
| 4 | 配送中 | 订单配送中 |
| 5 | 已完成 | 订单已完成 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 4000000000000001,
        "orderNo": "SO202604010001",
        "orderDate": "2026-04-01",
        "orderStatus": 3,
        "orderStatusName": "已确认",
        "paymentStatus": 1,
        "paymentStatusName": "未支付",
        "deliveryStatus": 1,
        "deliveryStatusName": "待配送",
        "itemCount": 2,
        "totalQuantity": 80,
        "orderAmount": 355.00,
        "discountAmount": 10.00,
        "actualAmount": 345.00,
        "paidAmount": 0,
        "receiverName": "李四",
        "receiverPhone": "139****9000",
        "receiverAddress": "浙江省杭州市西湖区文三路100号",
        "createdAt": "2026-04-01T10:00:00Z",
        "items": [
          {
            "skuId": 3000000000000001,
            "skuCode": "P001-500ml",
            "skuName": "可口可乐500ml",
            "mainImage": "https://xxx.com/coke.png",
            "spec": "500ml/瓶",
            "unit": "瓶",
            "quantity": 50,
            "unitPrice": 3.50,
            "amount": 175.00
          },
          {
            "skuId": 3000000000000002,
            "skuCode": "P001-1L",
            "skuName": "可口可乐1L",
            "mainImage": "https://xxx.com/coke.png",
            "spec": "1L/瓶",
            "unit": "瓶",
            "quantity": 30,
            "unitPrice": 6.00,
            "amount": 180.00
          }
        ]
      }
    ],
    "total": 25,
    "size": 10,
    "current": 1,
    "pages": 3
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.4.3 订单详情

**接口说明**：获取订单详细信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/orders/{id}` |
| 认证 | 是 |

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
    "id": 4000000000000001,
    "orderNo": "SO202604010001",
    "customerId": 1234567890123456789,
    "customerName": "幸福超市",
    "orderDate": "2026-04-01",
    "orderStatus": 3,
    "orderStatusName": "已确认",
    "paymentStatus": 1,
    "paymentStatusName": "未支付",
    "deliveryStatus": 1,
    "deliveryStatusName": "待配送",
    "warehouseId": 8000000000000001,
    "warehouseName": "主仓库",
    "itemCount": 2,
    "totalQuantity": 80,
    "orderAmount": 355.00,
    "discountAmount": 10.00,
    "actualAmount": 345.00,
    "paidAmount": 0,
    "receivableAmount": 345.00,
    "deliveryFee": 0,
    "couponId": 6000000000000001,
    "couponName": "新用户满减券",
    "receiverName": "李四",
    "receiverPhone": "13900139000",
    "province": "浙江省",
    "city": "杭州市",
    "district": "西湖区",
    "receiverAddress": "文三路100号",
    "expectedDeliveryDate": "2026-04-03",
    "source": 2,
    "sourceName": "小程序",
    "remark": "请下午配送",
    "createdAt": "2026-04-01T10:00:00Z",
    "items": [
      {
        "id": 4000000000000011,
        "itemNo": 1,
        "skuId": 3000000000000001,
        "skuCode": "P001-500ml",
        "skuName": "可口可乐500ml",
        "productId": 2000000000000001,
        "productCode": "P001",
        "productName": "可口可乐",
        "mainImage": "https://xxx.com/coke.png",
        "spec": "500ml/瓶",
        "unit": "瓶",
        "barcode": "6901234567890",
        "quantity": 50,
        "unitPrice": 3.50,
        "amount": 175.00,
        "deliveredQuantity": 0,
        "isGift": 0
      },
      {
        "id": 4000000000000012,
        "itemNo": 2,
        "skuId": 3000000000000002,
        "skuCode": "P001-1L",
        "skuName": "可口可乐1L",
        "productId": 2000000000000001,
        "productCode": "P001",
        "productName": "可口可乐",
        "mainImage": "https://xxx.com/coke.png",
        "spec": "1L/瓶",
        "unit": "瓶",
        "barcode": "6901234567891",
        "quantity": 30,
        "unitPrice": 6.00,
        "amount": 180.00,
        "deliveredQuantity": 0,
        "isGift": 0
      }
    ]
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 114001 | 订单不存在 |
| 114008 | 非本人订单 |

---

#### 5.4.4 取消订单

**接口说明**：取消订单（仅限未确认状态的订单）。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /app/orders/{id}/cancel` |
| 认证 | 是 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 订单ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "取消成功",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 114001 | 订单不存在 |
| 114002 | 订单状态不允许取消 |
| 114008 | 非本人订单 |

---

#### 5.4.5 确认收货

**接口说明**：确认收货。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /app/orders/confirm-receipt` |
| 认证 | 是 |
| Content-Type | application/json |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderId | Long | 是 | 订单ID |

**请求示例**：

```json
{
  "orderId": 4000000000000001
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "确认成功",
  "data": null,
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 114001 | 订单不存在 |
| 114002 | 订单状态不允许确认收货 |
| 114008 | 非本人订单 |

---

#### 5.4.6 订单数量统计

**接口说明**：统计各状态订单数量，用于订单Tab标签显示。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/orders/count` |
| 认证 | 是 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "allCount": 25,
    "pendingCount": 3,
    "confirmedCount": 5,
    "deliveringCount": 2,
    "completedCount": 15
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

### 5.5 营销服务接口（marketing-svc）

#### 5.5.1 有效促销列表

**接口说明**：获取当前有效的促销活动列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/promotions` |
| 认证 | 是 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 5000000000000001,
        "promotionNo": "PROM202604010001",
        "promotionName": "新用户满减",
        "promotionType": "FULL_REDUCTION",
        "promotionTypeName": "满减促销",
        "description": "新用户首单满100减10",
        "startTime": "2026-04-01T00:00:00",
        "endTime": "2026-04-30T23:59:59",
        "status": "ACTIVE",
        "promotionTag": "满100减10",
        "ruleSummary": "满100元减10元"
      }
    ],
    "total": 5,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.5.2 可领取优惠券列表

**接口说明**：获取当前可领取的优惠券列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/coupons` |
| 认证 | 是 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 6000000000000001,
        "couponName": "新用户满减券",
        "couponType": "FULL_REDUCTION",
        "couponTypeName": "满减券",
        "denomination": 10,
        "minOrderAmount": 100,
        "startTime": "2026-04-01T00:00:00",
        "endTime": "2026-04-30T23:59:59",
        "validDays": 30,
        "totalCount": 1000,
        "usedCount": 256,
        "remainCount": 744,
        "limitPerUser": 1,
        "userReceivedCount": 0,
        "canReceive": true,
        "description": "新用户首单满100元可用"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

#### 5.5.3 领取优惠券

**接口说明**：领取优惠券。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /app/coupons/{id}/claim` |
| 认证 | 是 |

**路径参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | long | 是 | 优惠券ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "领取成功",
  "data": {
    "userCouponId": 7000000000000001
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 115001 | 优惠券不存在 |
| 115002 | 优惠券已领完 |
| 115003 | 优惠券已领取 |
| 115004 | 优惠券已过期 |

---

#### 5.5.4 我的优惠券列表

**接口说明**：获取当前客户的优惠券列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /app/coupons/mine` |
| 认证 | 是 |

**请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| status | string | 否 | 状态：unused/used/expired |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 7000000000000001,
        "couponId": 6000000000000001,
        "couponName": "新用户满减券",
        "couponType": "FULL_REDUCTION",
        "couponTypeName": "满减券",
        "denomination": 10,
        "minOrderAmount": 100,
        "startTime": "2026-04-01T00:00:00",
        "endTime": "2026-04-30T23:59:59",
        "status": "unused",
        "statusName": "未使用",
        "receivedAt": "2026-04-01T10:00:00Z",
        "usedAt": null,
        "orderId": null,
        "orderNo": null,
        "canUse": true,
        "daysRemaining": 29
      }
    ],
    "total": 3,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": "2026-04-01T10:00:00Z"
}
```

---

## 6. 网关路由规范

### 6.1 C端路由前缀

| 服务 | B端路由 | C端路由 | 说明 |
|------|---------|---------|------|
| system-svc | `/api/system/**` | `/api/app/auth/**` | 认证相关 |
| basics-svc | `/api/basics/**` | `/api/app/products/**`, `/api/app/categories/**` | 商品相关 |
| crm-svc | `/api/crm/**` | `/api/app/customer/**` | 客户相关 |
| order-svc | `/api/order/**` | `/api/app/orders/**` | 订单相关 |
| marketing-svc | `/api/marketing/**` | `/api/app/promotions/**`, `/api/app/coupons/**` | 营销相关 |

### 6.2 网关路由配置示例

```yaml
spring:
  cloud:
    gateway:
      routes:
        # C端认证路由
        - id: app-auth-route
          uri: lb://system-svc
          predicates:
            - Path=/api/app/auth/**
          filters:
            - StripPrefix=2
            - AddRequestHeader=X-Client-Type, miniprogram
        
        # C端商品路由
        - id: app-product-route
          uri: lb://basics-svc
          predicates:
            - Path=/api/app/products/**,/api/app/categories/**,/api/app/banners/**
          filters:
            - StripPrefix=2
            - AddRequestHeader=X-Client-Type, miniprogram
        
        # C端客户路由
        - id: app-customer-route
          uri: lb://crm-svc
          predicates:
            - Path=/api/app/customer/**
          filters:
            - StripPrefix=2
            - AddRequestHeader=X-Client-Type, miniprogram
        
        # C端订单路由
        - id: app-order-route
          uri: lb://order-svc
          predicates:
            - Path=/api/app/orders/**
          filters:
            - StripPrefix=2
            - AddRequestHeader=X-Client-Type, miniprogram
        
        # C端营销路由
        - id: app-marketing-route
          uri: lb://marketing-svc
          predicates:
            - Path=/api/app/promotions/**,/api/app/coupons/**
          filters:
            - StripPrefix=2
            - AddRequestHeader=X-Client-Type, miniprogram
```

### 6.3 白名单接口

以下接口无需鉴权：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/app/auth/wx-login` | POST | 微信登录 |
| `/api/app/auth/refresh` | POST | 刷新Token |

---

## 7. 数据库变更

### 7.1 新增表：crm_customer_address

**表说明**：存储客户收货地址信息。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| customer_id | BIGINT | NO | - | 客户ID |
| receiver_name | VARCHAR(50) | NO | - | 收货人姓名 |
| receiver_phone | VARCHAR(20) | NO | - | 收货人电话 |
| province | VARCHAR(50) | NO | - | 省份 |
| city | VARCHAR(50) | NO | - | 城市 |
| district | VARCHAR(50) | NO | - | 区/县 |
| address | VARCHAR(500) | NO | - | 详细地址 |
| is_default | SMALLINT | NO | 0 | 是否默认地址：0-否 1-是 |
| longitude | DECIMAL(10,7) | YES | NULL | 经度 |
| latitude | DECIMAL(10,7) | YES | NULL | 纬度 |
| remark | VARCHAR(200) | YES | NULL | 备注 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| created_by | BIGINT | YES | NULL | 创建人ID |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| updated_by | BIGINT | YES | NULL | 更新人ID |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |
| version | BIGINT | NO | 0 | 乐观锁版本号 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_crm_customer_address | PRIMARY | id | 主键索引 |
| idx_crm_customer_address_customer | INDEX | customer_id | 客户ID索引 |

**DDL脚本**：

```sql
-- ============================================
-- 客户收货地址表
-- ============================================
CREATE TABLE IF NOT EXISTS crm_customer_address (
    id                  BIGINT          NOT NULL,
    customer_id         BIGINT          NOT NULL,
    receiver_name       VARCHAR(50)     NOT NULL,
    receiver_phone      VARCHAR(20)     NOT NULL,
    province            VARCHAR(50)     NOT NULL,
    city                VARCHAR(50)     NOT NULL,
    district            VARCHAR(50)     NOT NULL,
    address             VARCHAR(500)    NOT NULL,
    is_default          SMALLINT        NOT NULL DEFAULT 0,
    longitude           DECIMAL(10,7)   NULL,
    latitude            DECIMAL(10,7)   NULL,
    remark              VARCHAR(200)    NULL,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by          BIGINT          NULL,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by          BIGINT          NULL,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    version             BIGINT          NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_crm_customer_address PRIMARY KEY (id)
);

-- 创建索引
CREATE INDEX idx_crm_customer_address_customer ON crm_customer_address (customer_id);

-- 添加注释
COMMENT ON TABLE crm_customer_address IS '客户收货地址表';
COMMENT ON COLUMN crm_customer_address.id IS '主键';
COMMENT ON COLUMN crm_customer_address.customer_id IS '客户ID';
COMMENT ON COLUMN crm_customer_address.receiver_name IS '收货人姓名';
COMMENT ON COLUMN crm_customer_address.receiver_phone IS '收货人电话';
COMMENT ON COLUMN crm_customer_address.province IS '省份';
COMMENT ON COLUMN crm_customer_address.city IS '城市';
COMMENT ON COLUMN crm_customer_address.district IS '区/县';
COMMENT ON COLUMN crm_customer_address.address IS '详细地址';
COMMENT ON COLUMN crm_customer_address.is_default IS '是否默认地址：0-否 1-是';
COMMENT ON COLUMN crm_customer_address.longitude IS '经度';
COMMENT ON COLUMN crm_customer_address.latitude IS '纬度';
```

---

### 7.2 新增表：sys_wx_user_binding

**表说明**：存储微信用户与客户/用户的绑定关系。

| 字段名 | 类型 | 可空 | 默认值 | 说明 |
|--------|------|------|--------|------|
| id | BIGINT | NO | - | 主键 |
| openid | VARCHAR(64) | NO | - | 微信OpenID |
| unionid | VARCHAR(64) | YES | NULL | 微信UnionID |
| user_type | SMALLINT | NO | - | 用户类型：1-B端用户 2-C端客户 |
| user_id | BIGINT | NO | - | 关联用户ID（sys_user或crm_customer） |
| session_key | VARCHAR(128) | YES | NULL | 会话密钥（加密存储） |
| nickname | VARCHAR(100) | YES | NULL | 微信昵称 |
| avatar_url | VARCHAR(500) | YES | NULL | 微信头像URL |
| phone | VARCHAR(20) | YES | NULL | 手机号 |
| gender | SMALLINT | YES | NULL | 性别：0-未知 1-男 2-女 |
| last_login_at | TIMESTAMP | YES | NULL | 最后登录时间 |
| status | SMALLINT | NO | 1 | 状态：1-正常 0-禁用 |
| created_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | NO | CURRENT_TIMESTAMP | 更新时间 |
| is_deleted | SMALLINT | NO | 0 | 删除标记 |

**索引设计**：

| 索引名 | 索引类型 | 字段 | 说明 |
|--------|----------|------|------|
| pk_sys_wx_user_binding | PRIMARY | id | 主键索引 |
| uk_sys_wx_user_binding_openid | UNIQUE | openid, user_type | OpenID唯一索引 |
| idx_sys_wx_user_binding_user | INDEX | user_id, user_type | 用户ID索引 |

**DDL脚本**：

```sql
-- ============================================
-- 微信用户绑定表
-- ============================================
CREATE TABLE IF NOT EXISTS sys_wx_user_binding (
    id                  BIGINT          NOT NULL,
    openid              VARCHAR(64)     NOT NULL,
    unionid             VARCHAR(64)     NULL,
    user_type           SMALLINT        NOT NULL,
    user_id             BIGINT          NOT NULL,
    session_key         VARCHAR(128)    NULL,
    nickname            VARCHAR(100)    NULL,
    avatar_url          VARCHAR(500)    NULL,
    phone               VARCHAR(20)     NULL,
    gender              SMALLINT        NULL,
    last_login_at       TIMESTAMP       NULL,
    status              SMALLINT        NOT NULL DEFAULT 1,
    created_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted          SMALLINT        NOT NULL DEFAULT 0,
    
    CONSTRAINT pk_sys_wx_user_binding PRIMARY KEY (id),
    CONSTRAINT uk_sys_wx_user_binding_openid UNIQUE (openid, user_type)
);

-- 创建索引
CREATE INDEX idx_sys_wx_user_binding_user ON sys_wx_user_binding (user_id, user_type);

-- 添加注释
COMMENT ON TABLE sys_wx_user_binding IS '微信用户绑定表';
COMMENT ON COLUMN sys_wx_user_binding.id IS '主键';
COMMENT ON COLUMN sys_wx_user_binding.openid IS '微信OpenID';
COMMENT ON COLUMN sys_wx_user_binding.unionid IS '微信UnionID';
COMMENT ON COLUMN sys_wx_user_binding.user_type IS '用户类型：1-B端用户 2-C端客户';
COMMENT ON COLUMN sys_wx_user_binding.user_id IS '关联用户ID';
COMMENT ON COLUMN sys_wx_user_binding.session_key IS '会话密钥（加密存储）';
COMMENT ON COLUMN sys_wx_user_binding.nickname IS '微信昵称';
COMMENT ON COLUMN sys_wx_user_binding.avatar_url IS '微信头像URL';
COMMENT ON COLUMN sys_wx_user_binding.phone IS '手机号';
COMMENT ON COLUMN sys_wx_user_binding.gender IS '性别：0-未知 1-男 2-女';
COMMENT ON COLUMN sys_wx_user_binding.last_login_at IS '最后登录时间';
COMMENT ON COLUMN sys_wx_user_binding.status IS '状态：1-正常 0-禁用';
```

---

### 7.3 Flyway 迁移脚本规划

| 版本 | 文件名 | 说明 |
|------|--------|------|
| V1.0.5 | V1.0.5__create_crm_customer_address.sql | 创建客户收货地址表 |
| V1.0.6 | V1.0.6__create_sys_wx_user_binding.sql | 创建微信用户绑定表 |

---

## 8. 后端代码规范

### 8.1 Controller包路径隔离

```
com.fmc.erp.{module}/
├── controller/                    # B端Controller
│   ├── ProductController.java
│   └── CategoryController.java
├── app/                           # C端Controller（独立包）
│   └── controller/
│       ├── AppProductController.java
│       └── AppCategoryController.java
```

### 8.2 C端Controller示例

```java
package com.fmc.erp.basics.app.controller;

import com.fmc.erp.common.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

/**
 * C端商品接口
 */
@Tag(name = "C端-商品接口", description = "小程序商品相关接口")
@RestController
@RequestMapping("/app/products")
public class AppProductController {

    @Operation(summary = "商品列表", description = "分页查询商品列表")
    @GetMapping
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        // 实现逻辑
        return Result.success(pageResult);
    }

    @Operation(summary = "商品详情", description = "获取商品详细信息")
    @GetMapping("/{id}")
    public Result<?> detail(@PathVariable Long id) {
        // 实现逻辑
        return Result.success(productDetail);
    }
}
```

---

## 9. 参考文档

- [架构规范文档](../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../phase3-service-design/00-service-interface-contract.md)
- [basics-svc API规范](../phase3-service-design/basics-svc/api-spec.md)
- [crm-svc 数据模型](../phase3-service-design/crm-svc/data-model.md)
- [order-svc API规范](../phase3-service-design/order-svc/api-spec.md)
- [marketing-svc API规范](../phase3-service-design/marketing-svc/api-spec.md)
- [system-svc 数据模型](../phase3-service-design/system-svc/data-model.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-04-01 | Qoder | 初始版本 |
