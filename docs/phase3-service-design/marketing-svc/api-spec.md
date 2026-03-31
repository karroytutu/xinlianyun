# Marketing Service - API 接口规范

> 营销服务 RESTful API 接口定义文档

---

## 一、接口概述

### 1.1 接口基础信息

| 属性 | 值 |
|------|-----|
| 基础路径 | /marketing |
| 接口版本 | v1 |
| 认证方式 | Bearer Token (JWT) |
| 数据格式 | application/json |
| 字符编码 | UTF-8 |

### 1.2 接口分类

| 分类 | 路径前缀 | 访问方式 | 说明 |
|------|----------|----------|------|
| 外部接口 | /marketing/api/v1/* | 通过网关访问 | 前端/第三方调用 |
| 内部接口 | /marketing/internal/* | 服务间调用 | Feign Client调用 |

### 1.3 通用响应格式

**成功响应：**

```json
{
  "code": 600000,
  "message": "操作成功",
  "data": { ... },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

**分页响应：**

```json
{
  "code": 600000,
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

**错误响应：**

```json
{
  "code": 600101,
  "message": "促销方案不存在",
  "data": null,
  "timestamp": "2026-03-30T10:30:00Z"
}
```

---

## 二、促销管理接口

### 2.1 促销方案列表查询

**接口说明：** 分页查询促销方案列表

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/promotions |
| 认证 | 需要登录 |

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10，最大100 |
| promotionNo | String | 否 | 促销编号，模糊查询 |
| promotionName | String | 否 | 促销名称，模糊查询 |
| promotionType | String | 否 | 促销类型：SPECIAL_PRICE/FULL_REDUCTION/FULL_GIFT |
| status | String | 否 | 状态 |
| startTimeBegin | String | 否 | 开始时间范围-起 |
| startTimeEnd | String | 否 | 开始时间范围-止 |
| activityId | Long | 否 | 活动ID |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1000000000000001,
        "promotionNo": "PROM202603300001",
        "promotionName": "春节满减促销",
        "promotionType": "FULL_REDUCTION",
        "promotionTypeDesc": "满减促销",
        "activityId": 1000000000000002,
        "activityName": "春节促销活动",
        "description": "春节期间满减优惠活动",
        "startTime": "2026-01-20T00:00:00",
        "endTime": "2026-02-10T23:59:59",
        "status": "ACTIVE",
        "statusDesc": "生效中",
        "priority": 100,
        "usedCount": 256,
        "createdAt": "2026-01-15T10:00:00",
        "createdByName": "张三"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 2.2 促销方案详情查询

**接口说明：** 根据ID查询促销方案详情

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/promotions/{id} |
| 认证 | 需要登录 |

**路径参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 促销ID |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": {
    "id": 1000000000000001,
    "promotionNo": "PROM202603300001",
    "promotionName": "春节满减促销",
    "promotionType": "FULL_REDUCTION",
    "promotionTypeDesc": "满减促销",
    "activityId": 1000000000000002,
    "activityName": "春节促销活动",
    "description": "春节期间满减优惠活动",
    "ruleConfig": {
      "rules": [
        {"threshold": 100, "reduction": 10, "description": "满100减10"},
        {"threshold": 200, "reduction": 25, "description": "满200减25"}
      ],
      "calculationBasis": "ORDER_AMOUNT",
      "stackable": true
    },
    "startTime": "2026-01-20T00:00:00",
    "endTime": "2026-02-10T23:59:59",
    "status": "ACTIVE",
    "statusDesc": "生效中",
    "applicableScope": "ALL",
    "customerLevelIds": null,
    "warehouseIds": null,
    "productIds": null,
    "customerIds": null,
    "priority": 100,
    "maxUsageCount": null,
    "usedCount": 256,
    "approvedAt": "2026-01-18T14:30:00",
    "approvedByName": "李四",
    "createdAt": "2026-01-15T10:00:00",
    "createdByName": "张三",
    "updatedAt": "2026-01-20T00:00:00",
    "updatedByName": "系统",
    "remark": null
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 2.3 创建促销方案

**接口说明：** 创建新的促销方案

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/promotions |
| 认证 | 需要登录 |

**请求体：**

```json
{
  "promotionName": "春节满减促销",
  "promotionType": "FULL_REDUCTION",
  "activityId": 1000000000000002,
  "description": "春节期间满减优惠活动",
  "ruleConfig": {
    "rules": [
      {"threshold": 100, "reduction": 10, "description": "满100减10"},
      {"threshold": 200, "reduction": 25, "description": "满200减25"}
    ],
    "calculationBasis": "ORDER_AMOUNT",
    "stackable": true
  },
  "startTime": "2026-01-20T00:00:00",
  "endTime": "2026-02-10T23:59:59",
  "applicableScope": "ALL",
  "priority": 100,
  "maxUsageCount": null,
  "remark": "春节大促"
}
```

**请求字段说明：**

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| promotionName | String | 是 | 促销名称，最长100字符 |
| promotionType | String | 是 | 促销类型 |
| activityId | Long | 否 | 关联活动ID |
| description | String | 否 | 促销描述，最长500字符 |
| ruleConfig | Object | 是 | 促销规则配置 |
| startTime | String | 是 | 生效开始时间 |
| endTime | String | 是 | 生效结束时间 |
| applicableScope | String | 是 | 适用范围：ALL/CUSTOMER_LEVEL/PRODUCT/CUSTOMER |
| customerLevelIds | Array | 否 | 适用客户等级ID列表 |
| warehouseIds | Array | 否 | 适用仓库ID列表 |
| productIds | Array | 否 | 适用商品ID列表 |
| customerIds | Array | 否 | 指定客户ID列表 |
| priority | Integer | 否 | 优先级，默认100 |
| maxUsageCount | Integer | 否 | 最大使用次数限制 |
| remark | String | 否 | 备注 |

**响应示例：**

```json
{
  "code": 600000,
  "message": "创建成功",
  "data": {
    "id": 1000000000000001,
    "promotionNo": "PROM202603300001"
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 2.4 更新促销方案

**接口说明：** 更新促销方案信息（仅草稿状态可修改）

| 属性 | 值 |
|------|-----|
| 路径 | PUT /marketing/api/v1/promotions/{id} |
| 认证 | 需要登录 |

**路径参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 促销ID |

**请求体：** 同创建促销方案

### 2.5 删除促销方案

**接口说明：** 删除促销方案（软删除，仅草稿状态可删除）

| 属性 | 值 |
|------|-----|
| 路径 | DELETE /marketing/api/v1/promotions/{id} |
| 认证 | 需要登录 |

**路径参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 促销ID |

### 2.6 提交审批

**接口说明：** 提交促销方案审批

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/promotions/{id}/submit |
| 认证 | 需要登录 |

**路径参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 促销ID |

### 2.7 审批促销方案

**接口说明：** 审批促销方案

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/promotions/{id}/approve |
| 认证 | 需要登录 |

**路径参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 促销ID |

**请求体：**

```json
{
  "approved": true,
  "remark": "审批通过"
}
```

### 2.8 激活促销方案

**接口说明：** 激活已审批的促销方案

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/promotions/{id}/activate |
| 认证 | 需要登录 |

### 2.9 暂停促销方案

**接口说明：** 暂停生效中的促销方案

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/promotions/{id}/suspend |
| 认证 | 需要登录 |

**请求体：**

```json
{
  "remark": "库存不足，暂时暂停"
}
```

### 2.10 结束促销方案

**接口说明：** 手动结束促销方案

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/promotions/{id}/finish |
| 认证 | 需要登录 |

---

## 三、优惠券管理接口

### 3.1 优惠券模板列表查询

**接口说明：** 分页查询优惠券模板列表

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/coupons |
| 认证 | 需要登录 |

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| couponNo | String | 否 | 优惠券编号，模糊查询 |
| couponName | String | 否 | 优惠券名称，模糊查询 |
| couponType | String | 否 | 优惠券类型 |
| status | String | 否 | 状态 |
| activityId | Long | 否 | 活动ID |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1000000000000003,
        "couponNo": "CPN202603300001",
        "couponName": "春节满50减10优惠券",
        "couponType": "FULL_REDUCTION",
        "couponTypeDesc": "满减券",
        "discountValue": 10.00,
        "minOrderAmount": 50.00,
        "validType": "RELATIVE_DAYS",
        "validDays": 30,
        "totalQuantity": 1000,
        "issuedQuantity": 500,
        "usedQuantity": 120,
        "perLimit": 1,
        "status": "RELEASING",
        "statusDesc": "发放中",
        "createdAt": "2026-01-15T10:00:00"
      }
    ],
    "total": 20,
    "size": 10,
    "current": 1,
    "pages": 2
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 3.2 优惠券模板详情查询

**接口说明：** 根据ID查询优惠券模板详情

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/coupons/{id} |
| 认证 | 需要登录 |

### 3.3 创建优惠券模板

**接口说明：** 创建新的优惠券模板

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/coupons |
| 认证 | 需要登录 |

**请求体：**

```json
{
  "couponName": "春节满50减10优惠券",
  "couponType": "FULL_REDUCTION",
  "promotionId": null,
  "activityId": 1000000000000002,
  "description": "春节活动专用优惠券",
  "discountValue": 10.00,
  "minOrderAmount": 50.00,
  "maxDiscountAmount": null,
  "validType": "RELATIVE_DAYS",
  "validDays": 30,
  "totalQuantity": 1000,
  "perLimit": 1,
  "applyScope": "ALL",
  "customerScope": "ALL",
  "issueStartTime": "2026-01-20T00:00:00",
  "issueEndTime": "2026-02-10T23:59:59",
  "remark": "春节活动"
}
```

**请求字段说明：**

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| couponName | String | 是 | 优惠券名称 |
| couponType | String | 是 | 优惠券类型 |
| promotionId | Long | 否 | 关联促销ID |
| activityId | Long | 否 | 关联活动ID |
| description | String | 否 | 描述 |
| discountValue | Decimal | 是 | 优惠值 |
| minOrderAmount | Decimal | 否 | 最低订单金额 |
| maxDiscountAmount | Decimal | 否 | 最大优惠金额（折扣券） |
| validType | String | 是 | 有效期类型：FIXED_DATE/RELATIVE_DAYS |
| validStartDate | String | 否 | 固定有效期-开始日期 |
| validEndDate | String | 否 | 固定有效期-结束日期 |
| validDays | Integer | 否 | 相对有效期-天数 |
| totalQuantity | Integer | 是 | 发放总数量 |
| perLimit | Integer | 是 | 每人限领数量 |
| applyScope | String | 是 | 适用范围：ALL/PRODUCT/CATEGORY |
| applyProductIds | Array | 否 | 适用商品ID列表 |
| applyCategoryIds | Array | 否 | 适用分类ID列表 |
| customerScope | String | 是 | 客户范围：ALL/LEVEL/SPECIFIC |
| customerLevelIds | Array | 否 | 适用客户等级ID列表 |
| customerIds | Array | 否 | 指定客户ID列表 |
| issueStartTime | String | 否 | 发放开始时间 |
| issueEndTime | String | 否 | 发放结束时间 |
| remark | String | 否 | 备注 |

### 3.4 更新优惠券模板

**接口说明：** 更新优惠券模板信息（仅草稿状态可修改）

| 属性 | 值 |
|------|-----|
| 路径 | PUT /marketing/api/v1/coupons/{id} |
| 认证 | 需要登录 |

### 3.5 删除优惠券模板

**接口说明：** 删除优惠券模板（软删除，仅草稿状态可删除）

| 属性 | 值 |
|------|-----|
| 路径 | DELETE /marketing/api/v1/coupons/{id} |
| 认证 | 需要登录 |

### 3.6 优惠券模板审批

**接口说明：** 提交/审批优惠券模板

| 属性 | 值 |
|------|-----|
| 提交审批路径 | POST /marketing/api/v1/coupons/{id}/submit |
| 审批路径 | POST /marketing/api/v1/coupons/{id}/approve |

### 3.7 发放优惠券

**接口说明：** 向指定客户发放优惠券

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/coupons/{id}/issue |
| 认证 | 需要登录 |

**请求体：**

```json
{
  "customerIds": [1001, 1002, 1003],
  "issueType": "MANUAL",
  "remark": "客服补偿发放"
}
```

**批量发放请求体：**

```json
{
  "customerScope": "LEVEL",
  "customerLevelIds": [1, 2],
  "issueType": "SYSTEM",
  "remark": "系统自动发放"
}
```

### 3.8 停止发放

**接口说明：** 停止优惠券发放

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/coupons/{id}/stop-issue |
| 认证 | 需要登录 |

---

## 四、优惠券记录接口

### 4.1 客户优惠券列表

**接口说明：** 查询客户可用的优惠券列表

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/coupon-records/my-coupons |
| 认证 | 需要登录 |

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | String | 否 | 状态：ISSUED/USED/EXPIRED |
| usable | Boolean | 否 | 是否可使用（未过期且未使用） |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": [
    {
      "id": 1000000000000001,
      "couponNo": "CR0001000000000001",
      "couponName": "春节满50减10优惠券",
      "couponType": "FULL_REDUCTION",
      "discountValue": 10.00,
      "minOrderAmount": 50.00,
      "validStartTime": "2026-01-20T00:00:00",
      "validEndTime": "2026-02-19T23:59:59",
      "status": "ISSUED",
      "issuedAt": "2026-01-18T10:00:00"
    }
  ],
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 4.2 优惠券发放记录列表

**接口说明：** 分页查询优惠券发放记录（管理端）

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/coupon-records |
| 认证 | 需要登录 |

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| couponId | Long | 否 | 优惠券模板ID |
| customerId | Long | 否 | 客户ID |
| status | String | 否 | 状态 |
| orderNo | String | 否 | 订单编号 |
| issuedAtBegin | String | 否 | 发放时间范围-起 |
| issuedAtEnd | String | 否 | 发放时间范围-止 |

### 4.3 优惠券详情查询

**接口说明：** 查询优惠券记录详情

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/coupon-records/{id} |
| 认证 | 需要登录 |

---

## 五、活动管理接口

### 5.1 活动列表查询

**接口说明：** 分页查询活动列表

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/activities |
| 认证 | 需要登录 |

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| activityNo | String | 否 | 活动编号 |
| activityName | String | 否 | 活动名称 |
| activityType | String | 否 | 活动类型 |
| status | String | 否 | 状态 |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1000000000000001,
        "activityNo": "ACT202603300001",
        "activityName": "春节促销活动",
        "activityType": "COMBINED",
        "activityTypeDesc": "组合活动",
        "startTime": "2026-01-20T00:00:00",
        "endTime": "2026-02-10T23:59:59",
        "status": "EXECUTING",
        "statusDesc": "执行中",
        "budget": 50000.00,
        "usedBudget": 15000.00,
        "promotionCount": 2,
        "couponCount": 1,
        "createdAt": "2026-01-10T10:00:00"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 5.2 活动详情查询

**接口说明：** 根据ID查询活动详情

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/activities/{id} |
| 认证 | 需要登录 |

### 5.3 创建活动

**接口说明：** 创建新的营销活动

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/activities |
| 认证 | 需要登录 |

**请求体：**

```json
{
  "activityName": "春节促销活动",
  "activityType": "COMBINED",
  "description": "春节期间大型促销活动",
  "startTime": "2026-01-20T00:00:00",
  "endTime": "2026-02-10T23:59:59",
  "budget": 50000.00,
  "targetCustomerScope": "ALL",
  "promotionIds": [1000000000000001, 1000000000000002],
  "couponIds": [1000000000000003],
  "kpiTarget": {
    "salesAmount": 100000.00,
    "orderCount": 500,
    "newCustomerCount": 100
  },
  "remark": "春节大促"
}
```

### 5.4 更新活动

**接口说明：** 更新活动信息（仅草稿状态可修改）

| 属性 | 值 |
|------|-----|
| 路径 | PUT /marketing/api/v1/activities/{id} |
| 认证 | 需要登录 |

### 5.5 删除活动

**接口说明：** 删除活动（软删除，仅草稿状态可删除）

| 属性 | 值 |
|------|-----|
| 路径 | DELETE /marketing/api/v1/activities/{id} |
| 认证 | 需要登录 |

### 5.6 活动审批

**接口说明：** 提交/审批活动

| 属性 | 值 |
|------|-----|
| 提交审批路径 | POST /marketing/api/v1/activities/{id}/submit |
| 审批路径 | POST /marketing/api/v1/activities/{id}/approve |

### 5.7 暂停活动

**接口说明：** 暂停执行中的活动

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/activities/{id}/suspend |
| 认证 | 需要登录 |

### 5.8 恢复活动

**接口说明：** 恢复暂停的活动

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/api/v1/activities/{id}/resume |
| 认证 | 需要登录 |

### 5.9 活动效果分析

**接口说明：** 获取活动效果数据

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/api/v1/activities/{id}/analytics |
| 认证 | 需要登录 |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": {
    "activityId": 1000000000000001,
    "activityName": "春节促销活动",
    "period": {
      "startTime": "2026-01-20T00:00:00",
      "endTime": "2026-02-10T23:59:59",
      "elapsedDays": 5,
      "totalDays": 22
    },
    "kpi": {
      "target": {
        "salesAmount": 100000.00,
        "orderCount": 500,
        "newCustomerCount": 100
      },
      "actual": {
        "salesAmount": 35000.00,
        "orderCount": 180,
        "newCustomerCount": 45
      },
      "completionRate": {
        "salesAmount": 35.0,
        "orderCount": 36.0,
        "newCustomerCount": 45.0
      }
    },
    "budget": {
      "total": 50000.00,
      "used": 15000.00,
      "usageRate": 30.0
    },
    "promotionStats": [
      {
        "promotionId": 1000000000000001,
        "promotionName": "春节满减促销",
        "usedCount": 120,
        "salesAmount": 25000.00
      }
    ],
    "couponStats": {
      "totalIssued": 500,
      "totalUsed": 120,
      "usageRate": 24.0
    }
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

---

## 六、内部服务接口

> 内部接口供其他微服务通过 Feign Client 调用

### 6.1 查询生效促销

**接口说明：** 查询当前生效的促销方案列表（供订单服务调用）

| 属性 | 值 |
|------|-----|
| 路径 | GET /marketing/internal/promotions/active |
| 认证 | 服务间认证 |

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| warehouseId | Long | 否 | 仓库ID |
| customerId | Long | 否 | 客户ID |
| productIds | String | 否 | 商品ID列表，逗号分隔 |

**响应示例：**

```json
{
  "code": 600000,
  "message": "查询成功",
  "data": [
    {
      "id": 1000000000000001,
      "promotionNo": "PROM202603300001",
      "promotionName": "春节满减促销",
      "promotionType": "FULL_REDUCTION",
      "ruleConfig": {
        "rules": [
          {"threshold": 100, "reduction": 10},
          {"threshold": 200, "reduction": 25}
        ],
        "calculationBasis": "ORDER_AMOUNT",
        "stackable": true
      },
      "priority": 100,
      "productIds": null
    }
  ],
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 6.2 计算促销价格

**接口说明：** 计算订单的促销价格（供订单服务调用）

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/internal/promotions/calculate |
| 认证 | 服务间认证 |

**请求体：**

```json
{
  "customerId": 1001,
  "customerLevelId": 2,
  "warehouseId": 1,
  "items": [
    {
      "productId": 10001,
      "productCode": "P001",
      "productName": "可口可乐500ml",
      "quantity": 10,
      "originalPrice": 3.00,
      "specialPrice": null,
      "amount": 30.00
    },
    {
      "productId": 10002,
      "productCode": "P002",
      "productName": "百事可乐500ml",
      "quantity": 5,
      "originalPrice": 3.00,
      "specialPrice": null,
      "amount": 15.00
    }
  ],
  "totalAmount": 45.00,
  "memberDiscount": 0.98,
  "couponNo": "CR0001000000000001"
}
```

**请求字段说明：**

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| customerId | Long | 是 | 客户ID |
| customerLevelId | Long | 否 | 客户等级ID |
| warehouseId | Long | 是 | 仓库ID |
| items | Array | 是 | 订单商品列表 |
| items[].productId | Long | 是 | 商品ID |
| items[].quantity | Integer | 是 | 数量 |
| items[].originalPrice | Decimal | 是 | 原价 |
| items[].specialPrice | Decimal | 否 | 特价 |
| items[].amount | Decimal | 是 | 商品金额 |
| totalAmount | Decimal | 是 | 订单总金额 |
| memberDiscount | Decimal | 否 | 会员折扣率 |
| couponNo | String | 否 | 优惠券编号 |

**响应示例：**

```json
{
  "code": 600000,
  "message": "计算成功",
  "data": {
    "originalAmount": 45.00,
    "specialPriceReduction": 0.00,
    "fullReduction": 0.00,
    "couponReduction": 0.00,
    "memberDiscountAmount": 0.90,
    "totalReduction": 0.90,
    "finalAmount": 44.10,
    "appliedPromotions": [],
    "appliedCoupon": null,
    "priceDetails": [
      {
        "productId": 10001,
        "productName": "可口可乐500ml",
        "originalPrice": 3.00,
        "finalPrice": 2.94,
        "promotions": []
      },
      {
        "productId": 10002,
        "productName": "百事可乐500ml",
        "originalPrice": 3.00,
        "finalPrice": 2.94,
        "promotions": []
      }
    ]
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 6.3 核销优惠券

**接口说明：** 核销/验证优惠券（供订单服务调用）

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/internal/coupons/verify |
| 认证 | 服务间认证 |

**请求体：**

```json
{
  "couponNo": "CR0001000000000001",
  "customerId": 1001,
  "orderNo": "SO202603300001",
  "orderAmount": 120.00,
  "verifyOnly": false
}
```

**请求字段说明：**

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| couponNo | String | 是 | 优惠券编号 |
| customerId | Long | 是 | 客户ID |
| orderNo | String | 是 | 订单编号 |
| orderAmount | Decimal | 是 | 订单金额 |
| verifyOnly | Boolean | 否 | 是否仅验证（true不核销，false实际核销） |

**响应示例：**

```json
{
  "code": 600000,
  "message": "核销成功",
  "data": {
    "couponNo": "CR0001000000000001",
    "couponName": "春节满50减10优惠券",
    "couponType": "FULL_REDUCTION",
    "discountValue": 10.00,
    "minOrderAmount": 50.00,
    "discountAmount": 10.00,
    "verified": true,
    "used": true
  },
  "timestamp": "2026-03-30T10:30:00Z"
}
```

### 6.4 回滚优惠券核销

**接口说明：** 订单取消时回滚优惠券核销状态

| 属性 | 值 |
|------|-----|
| 路径 | POST /marketing/internal/coupons/rollback |
| 认证 | 服务间认证 |

**请求体：**

```json
{
  "couponNo": "CR0001000000000001",
  "orderNo": "SO202603300001",
  "reason": "订单取消"
}
```

---

## 七、DTO 定义

### 7.1 促销相关 DTO

#### PromotionDTO

```java
@Data
public class PromotionDTO {
    private Long id;
    private String promotionNo;
    private String promotionName;
    private String promotionType;
    private String promotionTypeDesc;
    private Long activityId;
    private String activityName;
    private String description;
    private Object ruleConfig;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String statusDesc;
    private Integer priority;
    private Integer usedCount;
    private LocalDateTime createdAt;
    private String createdByName;
}
```

#### PromotionCreateRequest

```java
@Data
public class PromotionCreateRequest {
    @NotBlank(message = "促销名称不能为空")
    @Size(max = 100, message = "促销名称最长100字符")
    private String promotionName;
    
    @NotBlank(message = "促销类型不能为空")
    private String promotionType;
    
    private Long activityId;
    
    @Size(max = 500, message = "描述最长500字符")
    private String description;
    
    @NotNull(message = "促销规则不能为空")
    private Object ruleConfig;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
    
    @NotBlank(message = "适用范围不能为空")
    private String applicableScope;
    
    private List<Long> customerLevelIds;
    private List<Long> warehouseIds;
    private List<Long> productIds;
    private List<Long> customerIds;
    
    private Integer priority = 100;
    private Integer maxUsageCount;
    private String remark;
}
```

### 7.2 优惠券相关 DTO

#### CouponDTO

```java
@Data
public class CouponDTO {
    private Long id;
    private String couponNo;
    private String couponName;
    private String couponType;
    private String couponTypeDesc;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private String validType;
    private Integer validDays;
    private Integer totalQuantity;
    private Integer issuedQuantity;
    private Integer usedQuantity;
    private Integer perLimit;
    private String status;
    private String statusDesc;
    private LocalDateTime createdAt;
}
```

#### CouponIssueRequest

```java
@Data
public class CouponIssueRequest {
    private List<Long> customerIds;
    private String customerScope;
    private List<Long> customerLevelIds;
    private String issueType = "MANUAL";
    private String remark;
}
```

### 7.3 价格计算 DTO

#### PromotionCalculateRequestDTO

```java
@Data
public class PromotionCalculateRequestDTO {
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    private Long customerLevelId;
    
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;
    
    @NotEmpty(message = "商品列表不能为空")
    private List<OrderItemDTO> items;
    
    @NotNull(message = "订单总金额不能为空")
    private BigDecimal totalAmount;
    
    private BigDecimal memberDiscount;
    private String couponNo;
}
```

#### OrderItemDTO

```java
@Data
public class OrderItemDTO {
    private Long productId;
    private String productCode;
    private String productName;
    private Integer quantity;
    private BigDecimal originalPrice;
    private BigDecimal specialPrice;
    private BigDecimal amount;
}
```

#### PromotionCalculateResultDTO

```java
@Data
public class PromotionCalculateResultDTO {
    private BigDecimal originalAmount;
    private BigDecimal specialPriceReduction;
    private BigDecimal fullReduction;
    private BigDecimal couponReduction;
    private BigDecimal memberDiscountAmount;
    private BigDecimal totalReduction;
    private BigDecimal finalAmount;
    private List<AppliedPromotionDTO> appliedPromotions;
    private AppliedCouponDTO appliedCoupon;
    private List<PriceDetailDTO> priceDetails;
}
```

#### AppliedPromotionDTO

```java
@Data
public class AppliedPromotionDTO {
    private Long promotionId;
    private String promotionNo;
    private String promotionName;
    private String promotionType;
    private BigDecimal reductionAmount;
    private String description;
}
```

#### AppliedCouponDTO

```java
@Data
public class AppliedCouponDTO {
    private String couponNo;
    private String couponName;
    private String couponType;
    private BigDecimal discountAmount;
}
```

#### PriceDetailDTO

```java
@Data
public class PriceDetailDTO {
    private Long productId;
    private String productName;
    private BigDecimal originalPrice;
    private BigDecimal finalPrice;
    private List<AppliedPromotionDTO> promotions;
}
```

### 7.4 优惠券核销 DTO

#### CouponVerifyRequestDTO

```java
@Data
public class CouponVerifyRequestDTO {
    @NotBlank(message = "优惠券编号不能为空")
    private String couponNo;
    
    @NotNull(message = "客户ID不能为空")
    private Long customerId;
    
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;
    
    @NotNull(message = "订单金额不能为空")
    private BigDecimal orderAmount;
    
    private Boolean verifyOnly = false;
}
```

#### CouponVerifyResultDTO

```java
@Data
public class CouponVerifyResultDTO {
    private String couponNo;
    private String couponName;
    private String couponType;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private BigDecimal discountAmount;
    private Boolean verified;
    private Boolean used;
}
```

---

## 八、Feign Client 定义

### 8.1 MarketingInternalClient

```java
@FeignClient(name = "marketing-svc", contextId = "marketingInternalClient")
public interface MarketingInternalClient {
    
    /**
     * 查询生效的促销方案
     */
    @GetMapping("/marketing/internal/promotions/active")
    Result<List<PromotionDTO>> getActivePromotions(
        @RequestParam(required = false) Long warehouseId,
        @RequestParam(required = false) Long customerId,
        @RequestParam(required = false) String productIds
    );
    
    /**
     * 计算促销价格
     */
    @PostMapping("/marketing/internal/promotions/calculate")
    Result<PromotionCalculateResultDTO> calculatePromotion(
        @RequestBody PromotionCalculateRequestDTO request
    );
    
    /**
     * 核销优惠券
     */
    @PostMapping("/marketing/internal/coupons/verify")
    Result<CouponVerifyResultDTO> verifyCoupon(
        @RequestBody CouponVerifyRequestDTO request
    );
    
    /**
     * 回滚优惠券核销
     */
    @PostMapping("/marketing/internal/coupons/rollback")
    Result<Void> rollbackCoupon(
        @RequestBody CouponRollbackRequestDTO request
    );
}
```

---

## 九、接口权限配置

### 9.1 权限码定义

| 权限码 | 说明 | 适用接口 |
|--------|------|----------|
| marketing:promotion:view | 查看促销 | 促销列表、详情 |
| marketing:promotion:create | 创建促销 | 创建促销 |
| marketing:promotion:edit | 编辑促销 | 更新促销 |
| marketing:promotion:delete | 删除促销 | 删除促销 |
| marketing:promotion:approve | 审批促销 | 审批促销 |
| marketing:coupon:view | 查看优惠券 | 优惠券列表、详情 |
| marketing:coupon:create | 创建优惠券 | 创建优惠券 |
| marketing:coupon:edit | 编辑优惠券 | 更新优惠券 |
| marketing:coupon:delete | 删除优惠券 | 删除优惠券 |
| marketing:coupon:issue | 发放优惠券 | 发放优惠券 |
| marketing:coupon:approve | 审批优惠券 | 审批优惠券 |
| marketing:activity:view | 查看活动 | 活动列表、详情 |
| marketing:activity:create | 创建活动 | 创建活动 |
| marketing:activity:edit | 编辑活动 | 更新活动 |
| marketing:activity:delete | 删除活动 | 删除活动 |
| marketing:activity:approve | 审批活动 | 审批活动 |

### 9.2 接口权限映射

| 接口路径 | 方法 | 所需权限 |
|----------|------|----------|
| /marketing/api/v1/promotions | GET | marketing:promotion:view |
| /marketing/api/v1/promotions | POST | marketing:promotion:create |
| /marketing/api/v1/promotions/{id} | GET | marketing:promotion:view |
| /marketing/api/v1/promotions/{id} | PUT | marketing:promotion:edit |
| /marketing/api/v1/promotions/{id} | DELETE | marketing:promotion:delete |
| /marketing/api/v1/promotions/{id}/approve | POST | marketing:promotion:approve |
| /marketing/api/v1/coupons | GET | marketing:coupon:view |
| /marketing/api/v1/coupons | POST | marketing:coupon:create |
| /marketing/api/v1/coupons/{id}/issue | POST | marketing:coupon:issue |
| /marketing/api/v1/coupons/{id}/approve | POST | marketing:coupon:approve |
| /marketing/api/v1/activities | GET | marketing:activity:view |
| /marketing/api/v1/activities | POST | marketing:activity:create |
| /marketing/api/v1/activities/{id}/approve | POST | marketing:activity:approve |
