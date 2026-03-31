# basics-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统基础资料模块

---

## 1. 接口概述

### 1.1 接口规范

| 规范项 | 说明 |
|--------|------|
| 基础路径 | `/basics` |
| 协议 | HTTP/HTTPS |
| 数据格式 | JSON |
| 字符编码 | UTF-8 |
| 认证方式 | Bearer Token (JWT) |

### 1.2 模块划分

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 组织管理 | `/basics/organizations` | 组织架构CRUD、树形查询 |
| 商品分类 | `/basics/categories` | 分类CRUD、树形查询 |
| 商品管理 | `/basics/products` | 商品CRUD、导入导出 |
| SKU管理 | `/basics/skus` | SKU管理、批量操作 |
| 供应商管理 | `/basics/suppliers` | 供应商CRUD、等级管理 |
| 仓库管理 | `/basics/warehouses` | 仓库CRUD |
| 车辆管理 | `/basics/vehicles` | 车辆CRUD |
| 内部接口 | `/basics/internal` | 服务间调用接口 |

### 1.3 响应格式

**成功响应**：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**失败响应**：

```json
{
  "code": 200101,
  "message": "商品编码已存在",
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
    "records": [ ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

### 1.4 错误码规范

**基础资料服务错误码（20xxxx）**：

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 200001 | 组织编码已存在 | 409 |
| 200002 | 组织不存在 | 404 |
| 200003 | 组织存在子节点，无法删除 | 400 |
| 200101 | 商品编码已存在 | 409 |
| 200102 | 商品不存在 | 404 |
| 200103 | 商品分类不存在 | 404 |
| 200104 | 商品存在SKU，无法删除 | 400 |
| 200201 | SKU编码已存在 | 409 |
| 200202 | SKU不存在 | 404 |
| 200203 | 条形码已存在 | 409 |
| 200301 | 供应商编码已存在 | 409 |
| 200302 | 供应商不存在 | 404 |
| 200401 | 仓库编码已存在 | 409 |
| 200402 | 仓库不存在 | 404 |
| 200501 | 车辆编码已存在 | 409 |
| 200502 | 车辆不存在 | 404 |
| 200503 | 车牌号已存在 | 409 |

---

## 2. 组织管理接口

### 2.1 分页查询组织

**接口说明**：分页查询组织列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/organizations` |
| 认证 | 是 |
| 权限 | `basics:org:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| orgCode | String | 否 | 组织编码（模糊查询） |
| orgName | String | 否 | 组织名称（模糊查询） |
| orgType | Integer | 否 | 组织类型 |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "orgCode": "ORG001",
        "orgName": "XX供应链有限公司",
        "orgType": 1,
        "parentId": null,
        "parentPath": "/",
        "level": 1,
        "leaderId": null,
        "leaderName": null,
        "phone": "021-12345678",
        "email": "info@example.com",
        "sortOrder": 1,
        "status": 1,
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.2 查询组织详情

**接口说明**：根据ID查询组织详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/organizations/{id}` |
| 认证 | 是 |
| 权限 | `basics:org:query` |

**路径参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 组织ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "orgCode": "ORG001",
    "orgName": "XX供应链有限公司",
    "orgType": 1,
    "parentId": null,
    "parentPath": "/",
    "level": 1,
    "leaderId": 123,
    "leaderName": "张三",
    "phone": "021-12345678",
    "email": "info@example.com",
    "sortOrder": 1,
    "status": 1,
    "remark": "总部组织",
    "createdAt": "2026-01-01T00:00:00Z",
    "createdBy": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.3 查询组织树

**接口说明**：查询组织树形结构。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/organizations/tree` |
| 认证 | 是 |
| 权限 | `basics:org:list` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "orgCode": "ORG001",
      "orgName": "XX供应链有限公司",
      "orgType": 1,
      "level": 1,
      "status": 1,
      "children": [
        {
          "id": 2,
          "orgCode": "ORG002",
          "orgName": "销售部",
          "orgType": 2,
          "level": 2,
          "parentId": 1,
          "status": 1,
          "children": []
        }
      ]
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.4 创建组织

**接口说明**：创建组织。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/organizations` |
| 认证 | 是 |
| 权限 | `basics:org:create` |

**请求参数**：

```json
{
  "orgCode": "ORG003",
  "orgName": "财务部",
  "orgType": 2,
  "parentId": 1,
  "leaderId": 123,
  "leaderName": "李四",
  "phone": "021-12345679",
  "email": "finance@example.com",
  "sortOrder": 3,
  "remark": "财务部门"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| orgCode | String | 是 | 组织编码，唯一 |
| orgName | String | 是 | 组织名称 |
| orgType | Integer | 是 | 组织类型：1-公司 2-部门 3-小组 |
| parentId | Long | 否 | 父组织ID |
| leaderId | Long | 否 | 负责人ID |
| leaderName | String | 否 | 负责人姓名 |
| phone | String | 否 | 联系电话 |
| email | String | 否 | 邮箱 |
| sortOrder | Integer | 否 | 排序号，默认0 |
| remark | String | 否 | 备注 |

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1234567890123456790,
    "orgCode": "ORG003",
    "orgName": "财务部"
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.5 更新组织

**接口说明**：更新组织信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/organizations/{id}` |
| 认证 | 是 |
| 权限 | `basics:org:update` |

**请求参数**：

```json
{
  "orgName": "财务部(修改)",
  "leaderId": 124,
  "leaderName": "王五",
  "phone": "021-12345680",
  "sortOrder": 4,
  "remark": "财务部门-修改"
}
```

---

### 2.6 删除组织

**接口说明**：删除组织（软删除）。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/organizations/{id}` |
| 认证 | 是 |
| 权限 | `basics:org:delete` |

**注意**：如果存在子组织或关联用户，则无法删除。

**响应示例**：

```json
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

## 3. 商品分类接口

### 3.1 分页查询分类

**接口说明**：分页查询商品分类列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/categories` |
| 认证 | 是 |
| 权限 | `basics:category:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| categoryCode | String | 否 | 分类编码 |
| categoryName | String | 否 | 分类名称 |
| status | Integer | 否 | 状态 |

---

### 3.2 查询分类详情

**接口说明**：根据ID查询分类详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/categories/{id}` |
| 认证 | 是 |
| 权限 | `basics:category:query` |

---

### 3.3 查询分类树

**接口说明**：查询分类树形结构（最多3级）。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/categories/tree` |
| 认证 | 是 |
| 权限 | `basics:category:list` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "categoryCode": "CAT001",
      "categoryName": "饮料",
      "level": 1,
      "status": 1,
      "children": [
        {
          "id": 2,
          "categoryCode": "CAT002",
          "categoryName": "碳酸饮料",
          "level": 2,
          "parentId": 1,
          "status": 1,
          "children": []
        }
      ]
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 3.4 创建分类

**接口说明**：创建商品分类。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/categories` |
| 认证 | 是 |
| 权限 | `basics:category:create` |

**请求参数**：

```json
{
  "categoryCode": "CAT003",
  "categoryName": "果汁饮料",
  "parentId": 1,
  "sortOrder": 2,
  "remark": "果汁类饮料"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| categoryCode | String | 是 | 分类编码，唯一 |
| categoryName | String | 是 | 分类名称 |
| parentId | Long | 否 | 父分类ID |
| sortOrder | Integer | 否 | 排序号 |
| remark | String | 否 | 备注 |

**业务规则**：
- 分类最多支持3级
- 创建时自动计算 level 和 parentPath

---

### 3.5 更新分类

**接口说明**：更新分类信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/categories/{id}` |
| 认证 | 是 |
| 权限 | `basics:category:update` |

---

### 3.6 删除分类

**接口说明**：删除分类。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/categories/{id}` |
| 认证 | 是 |
| 权限 | `basics:category:delete` |

**注意**：如果分类下存在商品，则无法删除。

---

## 4. 商品管理接口

### 4.1 分页查询商品

**接口说明**：分页查询商品列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/products` |
| 认证 | 是 |
| 权限 | `basics:product:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| productCode | String | 否 | 商品编码 |
| productName | String | 否 | 商品名称（模糊查询） |
| categoryId | Long | 否 | 分类ID |
| brand | String | 否 | 品牌 |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "productCode": "P001",
        "productName": "可口可乐",
        "categoryId": 2,
        "categoryName": "碳酸饮料",
        "brand": "可口可乐",
        "origin": "中国",
        "baseUnit": "瓶",
        "defaultPrice": 3.00,
        "costPrice": 2.00,
        "imageUrl": "https://example.com/product/p001.jpg",
        "status": 1,
        "skuCount": 3,
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 100,
    "size": 10,
    "current": 1,
    "pages": 10
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 4.2 查询商品详情

**接口说明**：根据ID查询商品详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/products/{id}` |
| 认证 | 是 |
| 权限 | `basics:product:query` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "productCode": "P001",
    "productName": "可口可乐",
    "categoryId": 2,
    "categoryName": "碳酸饮料",
    "brand": "可口可乐",
    "origin": "中国",
    "baseUnit": "瓶",
    "defaultPrice": 3.00,
    "costPrice": 2.00,
    "imageUrl": "https://example.com/product/p001.jpg",
    "description": "经典碳酸饮料",
    "status": 1,
    "remark": null,
    "createdAt": "2026-01-01T00:00:00Z",
    "createdBy": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 4.3 查询商品SKU列表

**接口说明**：查询商品下的SKU列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/products/{id}/skus` |
| 认证 | 是 |
| 权限 | `basics:product:query` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1234567890123456790,
      "skuCode": "P001-330ml",
      "skuName": "可口可乐330ml",
      "spec": "330ml/罐",
      "barcode": "SKU00000001",
      "unit": "罐",
      "salePrice": 3.00,
      "costPrice": 2.00,
      "isDefault": 1,
      "status": 1
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 4.4 创建商品

**接口说明**：创建商品，同时创建默认SKU。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/products` |
| 认证 | 是 |
| 权限 | `basics:product:create` |

**请求参数**：

```json
{
  "productCode": "P002",
  "productName": "百事可乐",
  "categoryId": 2,
  "brand": "百事",
  "origin": "中国",
  "baseUnit": "瓶",
  "defaultPrice": 3.00,
  "costPrice": 2.00,
  "imageUrl": "https://example.com/product/p002.jpg",
  "description": "百事可乐饮料",
  "remark": "新品上市"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| productCode | String | 是 | 商品编码，唯一 |
| productName | String | 是 | 商品名称 |
| categoryId | Long | 否 | 分类ID |
| brand | String | 否 | 品牌 |
| origin | String | 否 | 产地 |
| baseUnit | String | 是 | 基本单位 |
| defaultPrice | BigDecimal | 是 | 默认销售价格 |
| costPrice | BigDecimal | 否 | 成本价 |
| imageUrl | String | 否 | 商品图片URL |
| description | String | 否 | 商品描述 |
| remark | String | 否 | 备注 |

**业务规则**：
- 创建商品时自动创建一个默认SKU，编码为 `{商品编码}-default`
- 商品创建后默认状态为上架(1)

---

### 4.5 更新商品

**接口说明**：更新商品信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/products/{id}` |
| 认证 | 是 |
| 权限 | `basics:product:update` |

**请求参数**：

```json
{
  "productName": "百事可乐(修改)",
  "categoryId": 2,
  "brand": "百事",
  "origin": "美国",
  "defaultPrice": 3.50,
  "costPrice": 2.20,
  "imageUrl": "https://example.com/product/p002_new.jpg",
  "description": "百事可乐-美国原装",
  "remark": "进口版"
}
```

---

### 4.6 删除商品

**接口说明**：删除商品（软删除），同时删除关联SKU。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/products/{id}` |
| 认证 | 是 |
| 权限 | `basics:product:delete` |

**注意**：删除商品时会同步软删除所有关联SKU。

---

### 4.7 更新商品状态

**接口说明**：上架/下架商品。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/products/{id}/status` |
| 认证 | 是 |
| 权限 | `basics:product:update` |

**请求参数**：

```json
{
  "status": 0
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| status | Integer | 是 | 状态：1-上架 0-下架 |

---

### 4.8 导入商品

**接口说明**：批量导入商品。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/products/import` |
| 认证 | 是 |
| 权限 | `basics:product:import` |
| Content-Type | multipart/form-data |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| file | File | 是 | Excel文件 |

**响应示例**：

```json
{
  "code": 200,
  "message": "导入成功",
  "data": {
    "success": 95,
    "failed": 5,
    "errors": [
      {
        "row": 3,
        "message": "商品编码已存在: P001"
      },
      {
        "row": 7,
        "message": "分类不存在: CAT999"
      }
    ]
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 4.9 导出商品

**接口说明**：导出商品Excel。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/products/export` |
| 认证 | 是 |
| 权限 | `basics:product:export` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| productCode | String | 否 | 商品编码 |
| productName | String | 否 | 商品名称 |
| categoryId | Long | 否 | 分类ID |
| status | Integer | 否 | 状态 |

**响应**：Excel文件下载。

---

## 5. SKU管理接口

### 5.1 分页查询SKU

**接口说明**：分页查询SKU列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/skus` |
| 认证 | 是 |
| 权限 | `basics:sku:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| skuCode | String | 否 | SKU编码 |
| skuName | String | 否 | SKU名称 |
| productId | Long | 否 | 商品ID |
| barcode | String | 否 | 条形码 |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456790,
        "skuCode": "P001-330ml",
        "skuName": "可口可乐330ml",
        "productId": 1234567890123456789,
        "productCode": "P001",
        "productName": "可口可乐",
        "spec": "330ml/罐",
        "barcode": "SKU00000001",
        "unit": "罐",
        "salePrice": 3.00,
        "costPrice": 2.00,
        "isDefault": 1,
        "status": 1,
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 200,
    "size": 10,
    "current": 1,
    "pages": 20
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 5.2 查询SKU详情

**接口说明**：根据ID查询SKU详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/skus/{id}` |
| 认证 | 是 |
| 权限 | `basics:sku:query` |

---

### 5.3 创建SKU

**接口说明**：创建SKU。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/skus` |
| 认证 | 是 |
| 权限 | `basics:sku:create` |

**请求参数**：

```json
{
  "skuCode": "P001-500ml",
  "skuName": "可口可乐500ml",
  "productId": 1234567890123456789,
  "spec": "500ml/瓶",
  "barcode": "6901234567890",
  "unit": "瓶",
  "salePrice": 3.50,
  "costPrice": 2.30,
  "isDefault": 0,
  "remark": "大瓶装"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| skuCode | String | 是 | SKU编码，唯一 |
| skuName | String | 是 | SKU名称 |
| productId | Long | 是 | 商品ID |
| spec | String | 否 | 规格描述 |
| barcode | String | 否 | 条形码，唯一 |
| unit | String | 是 | 单位 |
| salePrice | BigDecimal | 是 | 销售价格 |
| costPrice | BigDecimal | 否 | 成本价 |
| isDefault | Integer | 否 | 是否默认SKU，默认0 |
| remark | String | 否 | 备注 |

---

### 5.4 更新SKU

**接口说明**：更新SKU信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/skus/{id}` |
| 认证 | 是 |
| 权限 | `basics:sku:update` |

---

### 5.5 删除SKU

**接口说明**：删除SKU。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/skus/{id}` |
| 认证 | 是 |
| 权限 | `basics:sku:delete` |

**注意**：默认SKU不能删除。

---

### 5.6 设置默认SKU

**接口说明**：设置商品的默认SKU。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/skus/{id}/default` |
| 认证 | 是 |
| 权限 | `basics:sku:update` |

**业务规则**：
- 设置新的默认SKU时，自动取消原默认SKU
- 一个商品只能有一个默认SKU

---

### 5.7 批量更新价格

**接口说明**：批量更新SKU价格。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/skus/batch-price` |
| 认证 | 是 |
| 权限 | `basics:sku:update` |

**请求参数**：

```json
{
  "skuIds": [1, 2, 3],
  "salePrice": 3.50,
  "costPrice": 2.30
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| skuIds | List<Long> | 是 | SKU ID列表 |
| salePrice | BigDecimal | 否 | 销售价格 |
| costPrice | BigDecimal | 否 | 成本价 |

---

## 6. 供应商管理接口

### 6.1 分页查询供应商

**接口说明**：分页查询供应商列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/suppliers` |
| 认证 | 是 |
| 权限 | `basics:supplier:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| supplierCode | String | 否 | 供应商编码 |
| supplierName | String | 否 | 供应商名称 |
| supplierLevel | Integer | 否 | 供应商等级 |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "supplierCode": "SUP001",
        "supplierName": "XX食品有限公司",
        "supplierLevel": 1,
        "contact": "张经理",
        "phone": "13800138000",
        "email": "zhang@supplier.com",
        "address": "上海市浦东新区XX路XX号",
        "paymentDays": 60,
        "creditLimit": 1000000.00,
        "status": 1,
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 50,
    "size": 10,
    "current": 1,
    "pages": 5
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 6.2 查询供应商详情

**接口说明**：根据ID查询供应商详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/suppliers/{id}` |
| 认证 | 是 |
| 权限 | `basics:supplier:query` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "supplierCode": "SUP001",
    "supplierName": "XX食品有限公司",
    "supplierLevel": 1,
    "contact": "张经理",
    "phone": "13800138000",
    "email": "zhang@supplier.com",
    "address": "上海市浦东新区XX路XX号",
    "bankName": "中国工商银行",
    "bankAccount": "6222021234567890123",
    "taxNo": "91310000MA12345678",
    "paymentDays": 60,
    "creditLimit": 1000000.00,
    "status": 1,
    "remark": "战略供应商",
    "createdAt": "2026-01-01T00:00:00Z",
    "createdBy": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 6.3 查询供应商下拉列表

**接口说明**：查询供应商下拉选项（简化信息）。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/suppliers/options` |
| 认证 | 是 |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| supplierName | String | 否 | 供应商名称（模糊查询） |
| supplierLevel | Integer | 否 | 供应商等级 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1234567890123456789,
      "supplierCode": "SUP001",
      "supplierName": "XX食品有限公司",
      "supplierLevel": 1
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 6.4 创建供应商

**接口说明**：创建供应商。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/suppliers` |
| 认证 | 是 |
| 权限 | `basics:supplier:create` |

**请求参数**：

```json
{
  "supplierCode": "SUP002",
  "supplierName": "YY贸易有限公司",
  "supplierLevel": 2,
  "contact": "李经理",
  "phone": "13900139000",
  "email": "li@supplier.com",
  "address": "上海市黄浦区XX路XX号",
  "bankName": "中国建设银行",
  "bankAccount": "6227001234567890123",
  "taxNo": "91310000MA87654321",
  "paymentDays": 30,
  "creditLimit": 500000.00,
  "remark": "重点供应商"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| supplierCode | String | 是 | 供应商编码，唯一 |
| supplierName | String | 是 | 供应商名称 |
| supplierLevel | Integer | 是 | 等级：1-战略 2-重点 3-普通 |
| contact | String | 否 | 联系人 |
| phone | String | 否 | 联系电话 |
| email | String | 否 | 邮箱 |
| address | String | 否 | 地址 |
| bankName | String | 否 | 开户银行 |
| bankAccount | String | 否 | 银行账号 |
| taxNo | String | 否 | 税号 |
| paymentDays | Integer | 是 | 账期（天） |
| creditLimit | BigDecimal | 否 | 信用额度 |
| remark | String | 否 | 备注 |

---

### 6.5 更新供应商

**接口说明**：更新供应商信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/suppliers/{id}` |
| 认证 | 是 |
| 权限 | `basics:supplier:update` |

---

### 6.6 删除供应商

**接口说明**：删除供应商。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/suppliers/{id}` |
| 认证 | 是 |
| 权限 | `basics:supplier:delete` |

**注意**：如果供应商存在采购订单关联，则无法删除。

---

### 6.7 更新供应商等级

**接口说明**：更新供应商等级。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/suppliers/{id}/level` |
| 认证 | 是 |
| 权限 | `basics:supplier:update` |

**请求参数**：

```json
{
  "supplierLevel": 1,
  "paymentDays": 60
}
```

**业务规则**：
- 升级为战略供应商：账期可设为60天
- 升级为重点供应商：账期可设为30天
- 降级为普通供应商：账期默认15天

---

## 7. 仓库管理接口

### 7.1 分页查询仓库

**接口说明**：分页查询仓库列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/warehouses` |
| 认证 | 是 |
| 权限 | `basics:warehouse:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| warehouseCode | String | 否 | 仓库编码 |
| warehouseName | String | 否 | 仓库名称 |
| warehouseType | Integer | 否 | 仓库类型 |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "warehouseCode": "WH001",
        "warehouseName": "主仓库",
        "warehouseType": 1,
        "address": "上海市浦东新区XX路XX号",
        "province": "上海市",
        "city": "上海市",
        "district": "浦东新区",
        "managerId": 123,
        "managerName": "王仓管",
        "managerPhone": "13700137000",
        "capacity": 10000,
        "area": 5000.00,
        "status": 1,
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 10,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 7.2 查询仓库详情

**接口说明**：根据ID查询仓库详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/warehouses/{id}` |
| 认证 | 是 |
| 权限 | `basics:warehouse:query` |

---

### 7.3 查询仓库下拉列表

**接口说明**：查询仓库下拉选项。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/warehouses/options` |
| 认证 | 是 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1234567890123456789,
      "warehouseCode": "WH001",
      "warehouseName": "主仓库",
      "warehouseType": 1
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 7.4 创建仓库

**接口说明**：创建仓库。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/warehouses` |
| 认证 | 是 |
| 权限 | `basics:warehouse:create` |

**请求参数**：

```json
{
  "warehouseCode": "WH002",
  "warehouseName": "冷藏仓",
  "warehouseType": 2,
  "address": "上海市浦东新区XX路XX号",
  "province": "上海市",
  "city": "上海市",
  "district": "浦东新区",
  "managerId": 124,
  "managerName": "李仓管",
  "managerPhone": "13800138000",
  "capacity": 5000,
  "area": 2000.00,
  "remark": "冷藏仓库"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| warehouseCode | String | 是 | 仓库编码，唯一 |
| warehouseName | String | 是 | 仓库名称 |
| warehouseType | Integer | 是 | 类型：1-常温 2-冷藏 3-冷冻 |
| address | String | 否 | 地址 |
| province | String | 否 | 省份 |
| city | String | 否 | 城市 |
| district | String | 否 | 区县 |
| managerId | Long | 否 | 管理员ID |
| managerName | String | 否 | 管理员姓名 |
| managerPhone | String | 否 | 管理员电话 |
| capacity | Integer | 否 | 库容量（SKU数） |
| area | BigDecimal | 否 | 面积（平方米） |
| remark | String | 否 | 备注 |

---

### 7.5 更新仓库

**接口说明**：更新仓库信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/warehouses/{id}` |
| 认证 | 是 |
| 权限 | `basics:warehouse:update` |

---

### 7.6 删除仓库

**接口说明**：删除仓库。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/warehouses/{id}` |
| 认证 | 是 |
| 权限 | `basics:warehouse:delete` |

**注意**：如果仓库存在库存或车辆关联，则无法删除。

---

## 8. 车辆管理接口

### 8.1 分页查询车辆

**接口说明**：分页查询车辆列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/vehicles` |
| 认证 | 是 |
| 权限 | `basics:vehicle:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| vehicleCode | String | 否 | 车辆编码 |
| plateNumber | String | 否 | 车牌号 |
| warehouseId | Long | 否 | 所属仓库ID |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "vehicleCode": "V001",
        "plateNumber": "沪A12345",
        "vehicleType": 1,
        "driverName": "张司机",
        "driverPhone": "13900139000",
        "loadCapacity": 5.00,
        "volumeCapacity": 30.00,
        "warehouseId": 1234567890123456789,
        "warehouseName": "主仓库",
        "status": 1,
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 20,
    "size": 10,
    "current": 1,
    "pages": 2
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 8.2 查询车辆详情

**接口说明**：根据ID查询车辆详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/vehicles/{id}` |
| 认证 | 是 |
| 权限 | `basics:vehicle:query` |

---

### 8.3 查询车辆下拉列表

**接口说明**：查询车辆下拉选项。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/vehicles/options` |
| 认证 | 是 |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| warehouseId | Long | 否 | 所属仓库ID |

---

### 8.4 创建车辆

**接口说明**：创建车辆。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/vehicles` |
| 认证 | 是 |
| 权限 | `basics:vehicle:create` |

**请求参数**：

```json
{
  "vehicleCode": "V002",
  "plateNumber": "沪B67890",
  "vehicleType": 2,
  "driverName": "李司机",
  "driverPhone": "13800138000",
  "loadCapacity": 2.00,
  "volumeCapacity": 15.00,
  "warehouseId": 1234567890123456789,
  "remark": "配送车辆"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| vehicleCode | String | 是 | 车辆编码，唯一 |
| plateNumber | String | 是 | 车牌号，唯一 |
| vehicleType | Integer | 是 | 类型：1-厢式货车 2-面包车 3-冷链车 |
| driverName | String | 否 | 司机姓名 |
| driverPhone | String | 否 | 司机电话 |
| loadCapacity | BigDecimal | 否 | 载重（吨） |
| volumeCapacity | BigDecimal | 否 | 容积（立方米） |
| warehouseId | Long | 否 | 所属仓库ID |
| remark | String | 否 | 备注 |

---

### 8.5 更新车辆

**接口说明**：更新车辆信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /basics/vehicles/{id}` |
| 认证 | 是 |
| 权限 | `basics:vehicle:update` |

---

### 8.6 删除车辆

**接口说明**：删除车辆。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /basics/vehicles/{id}` |
| 认证 | 是 |
| 权限 | `basics:vehicle:delete` |

**注意**：如果车辆存在配送任务关联，则无法删除。

---

## 9. 内部接口（服务间调用）

### 9.1 查询组织信息

**接口说明**：根据ID查询组织信息（供其他服务调用）。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/organizations/{id}` |
| 认证 | 是（内部服务） |
| 调用方 | system-svc, order-svc, crm-svc |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "orgCode": "ORG001",
    "orgName": "XX供应链有限公司",
    "orgType": 1,
    "parentId": null,
    "parentPath": "/",
    "level": 1,
    "status": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 9.2 查询组织树

**接口说明**：查询组织树（供其他服务调用）。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/organizations/tree` |
| 认证 | 是（内部服务） |
| 调用方 | system-svc |

---

### 9.3 查询商品信息

**接口说明**：根据ID查询商品信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/products/{id}` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, wms-svc, marketing-svc |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "productCode": "P001",
    "productName": "可口可乐",
    "categoryId": 2,
    "categoryName": "碳酸饮料",
    "brand": "可口可乐",
    "baseUnit": "瓶",
    "defaultPrice": 3.00,
    "status": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 9.4 批量查询商品

**接口说明**：批量查询商品信息。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/internal/products/batch` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, report-svc |

**请求参数**：

```json
{
  "ids": [1, 2, 3]
}
```

---

### 9.5 查询商品SKU列表

**接口说明**：查询商品下的SKU列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/products/{id}/skus` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, wms-svc |

---

### 9.6 查询SKU信息

**接口说明**：根据ID查询SKU信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/skus/{id}` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, wms-svc |

---

### 9.7 批量查询SKU

**接口说明**：批量查询SKU信息。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/internal/skus/batch` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, wms-svc |

---

### 9.8 查询供应商信息

**接口说明**：根据ID查询供应商信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/suppliers/{id}` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, finance-svc |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "supplierCode": "SUP001",
    "supplierName": "XX食品有限公司",
    "supplierLevel": 1,
    "contact": "张经理",
    "phone": "13800138000",
    "paymentDays": 60,
    "status": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 9.9 查询仓库信息

**接口说明**：根据ID查询仓库信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/warehouses/{id}` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, wms-svc |

---

### 9.10 批量查询仓库

**接口说明**：批量查询仓库信息。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /basics/internal/warehouses/batch` |
| 认证 | 是（内部服务） |
| 调用方 | order-svc, report-svc |

---

### 9.11 查询车辆信息

**接口说明**：根据ID查询车辆信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /basics/internal/vehicles/{id}` |
| 认证 | 是（内部服务） |
| 调用方 | wms-svc |

---

## 10. 接口权限对照表

| 接口 | 权限编码 | 说明 |
|------|----------|------|
| GET /basics/organizations | basics:org:list | 组织列表 |
| GET /basics/organizations/{id} | basics:org:query | 组织详情 |
| GET /basics/organizations/tree | basics:org:list | 组织树 |
| POST /basics/organizations | basics:org:create | 创建组织 |
| PUT /basics/organizations/{id} | basics:org:update | 更新组织 |
| DELETE /basics/organizations/{id} | basics:org:delete | 删除组织 |
| GET /basics/categories | basics:category:list | 分类列表 |
| GET /basics/categories/{id} | basics:category:query | 分类详情 |
| GET /basics/categories/tree | basics:category:list | 分类树 |
| POST /basics/categories | basics:category:create | 创建分类 |
| PUT /basics/categories/{id} | basics:category:update | 更新分类 |
| DELETE /basics/categories/{id} | basics:category:delete | 删除分类 |
| GET /basics/products | basics:product:list | 商品列表 |
| GET /basics/products/{id} | basics:product:query | 商品详情 |
| GET /basics/products/{id}/skus | basics:product:query | 商品SKU |
| POST /basics/products | basics:product:create | 创建商品 |
| PUT /basics/products/{id} | basics:product:update | 更新商品 |
| DELETE /basics/products/{id} | basics:product:delete | 删除商品 |
| PUT /basics/products/{id}/status | basics:product:update | 商品状态 |
| POST /basics/products/import | basics:product:import | 商品导入 |
| GET /basics/products/export | basics:product:export | 商品导出 |
| GET /basics/skus | basics:sku:list | SKU列表 |
| GET /basics/skus/{id} | basics:sku:query | SKU详情 |
| POST /basics/skus | basics:sku:create | 创建SKU |
| PUT /basics/skus/{id} | basics:sku:update | 更新SKU |
| DELETE /basics/skus/{id} | basics:sku:delete | 删除SKU |
| PUT /basics/skus/{id}/default | basics:sku:update | 设置默认SKU |
| PUT /basics/skus/batch-price | basics:sku:update | 批量价格 |
| GET /basics/suppliers | basics:supplier:list | 供应商列表 |
| GET /basics/suppliers/{id} | basics:supplier:query | 供应商详情 |
| GET /basics/suppliers/options | - | 下拉选项 |
| POST /basics/suppliers | basics:supplier:create | 创建供应商 |
| PUT /basics/suppliers/{id} | basics:supplier:update | 更新供应商 |
| DELETE /basics/suppliers/{id} | basics:supplier:delete | 删除供应商 |
| PUT /basics/suppliers/{id}/level | basics:supplier:update | 更新等级 |
| GET /basics/warehouses | basics:warehouse:list | 仓库列表 |
| GET /basics/warehouses/{id} | basics:warehouse:query | 仓库详情 |
| GET /basics/warehouses/options | - | 下拉选项 |
| POST /basics/warehouses | basics:warehouse:create | 创建仓库 |
| PUT /basics/warehouses/{id} | basics:warehouse:update | 更新仓库 |
| DELETE /basics/warehouses/{id} | basics:warehouse:delete | 删除仓库 |
| GET /basics/vehicles | basics:vehicle:list | 车辆列表 |
| GET /basics/vehicles/{id} | basics:vehicle:query | 车辆详情 |
| GET /basics/vehicles/options | - | 下拉选项 |
| POST /basics/vehicles | basics:vehicle:create | 创建车辆 |
| PUT /basics/vehicles/{id} | basics:vehicle:update | 更新车辆 |
| DELETE /basics/vehicles/{id} | basics:vehicle:delete | 删除车辆 |

---

## 11. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
