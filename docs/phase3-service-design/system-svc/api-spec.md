# system-svc API接口规范

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统系统管理模块

---

## 1. 接口概述

### 1.1 接口规范

| 规范项 | 说明 |
|--------|------|
| 基础路径 | `/system` |
| 协议 | HTTP/HTTPS |
| 数据格式 | JSON |
| 字符编码 | UTF-8 |
| 认证方式 | Bearer Token (JWT) |

### 1.2 模块划分

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 认证管理 | `/system/auth` | 登录、登出、Token刷新 |
| 用户管理 | `/system/users` | 用户CRUD、密码管理 |
| 角色管理 | `/system/roles` | 角色CRUD、权限分配 |
| 权限管理 | `/system/permissions` | 权限资源管理 |
| 菜单管理 | `/system/menus` | 动态菜单配置 |
| 操作日志 | `/system/logs` | 日志查询 |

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
  "code": 900105,
  "message": "用户不存在",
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

**系统服务错误码（90xxxx）**：

| 错误码 | 说明 | HTTP状态码 |
|--------|------|------------|
| 900101 | 登录令牌无效 | 401 |
| 900102 | 登录令牌已过期 | 401 |
| 900103 | 用户名或密码错误 | 401 |
| 900104 | 用户已被禁用 | 403 |
| 900105 | 用户不存在 | 404 |
| 900106 | 用户名已存在 | 409 |
| 900107 | 角色编码已存在 | 409 |
| 900108 | 角色不存在 | 404 |
| 900109 | 权限编码已存在 | 409 |
| 900110 | 菜单编码已存在 | 409 |
| 900111 | 原密码错误 | 400 |
| 900112 | 新密码不能与原密码相同 | 400 |

---

## 2. 认证管理接口

### 2.1 用户登录

**接口说明**：用户登录认证，返回JWT Token。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/auth/login` |
| 认证 | 否 |
| 说明 | 用户登录，返回Token |

**请求参数**：

```json
{
  "username": "admin",
  "password": "admin123"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名 |
| password | String | 是 | 密码 |

**响应示例**：

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.2 用户登出

**接口说明**：用户登出，注销Token。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/auth/logout` |
| 认证 | 是 |

**响应示例**：

```json
{
  "code": 200,
  "message": "登出成功",
  "data": null,
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.3 刷新Token

**接口说明**：使用RefreshToken刷新AccessToken。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/auth/refresh` |
| 认证 | 否 |

**请求参数**：

```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**响应示例**：

```json
{
  "code": 200,
  "message": "刷新成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 2.4 获取当前用户信息

**接口说明**：获取当前登录用户信息。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/auth/userinfo` |
| 认证 | 是 |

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
    "avatar": "https://example.com/avatar/123.jpg",
    "orgId": 9876543210987654321,
    "orgName": "销售部",
    "roles": [
      {
        "id": 2,
        "roleCode": "SALES",
        "roleName": "销售员"
      }
    ],
    "permissions": [
      "order:view",
      "order:create",
      "customer:view"
    ]
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

## 3. 用户管理接口

### 3.1 分页查询用户

**接口说明**：分页查询用户列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/users` |
| 认证 | 是 |
| 权限 | `system:user:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认1 |
| size | int | 否 | 每页条数，默认10 |
| username | String | 否 | 用户名（模糊查询） |
| realName | String | 否 | 真实姓名（模糊查询） |
| phone | String | 否 | 手机号 |
| status | Integer | 否 | 状态 |
| orgId | Long | 否 | 组织ID |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "username": "zhangsan",
        "realName": "张三",
        "phone": "13800138000",
        "email": "zhangsan@example.com",
        "avatar": null,
        "orgId": 9876543210987654321,
        "orgName": "销售部",
        "status": 1,
        "lastLoginAt": "2026-03-29T15:30:00Z",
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

### 3.2 查询用户详情

**接口说明**：根据ID查询用户详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/users/{id}` |
| 认证 | 是 |
| 权限 | `system:user:query` |

**路径参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 用户ID |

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
    "avatar": null,
    "orgId": 9876543210987654321,
    "orgName": "销售部",
    "status": 1,
    "lastLoginAt": "2026-03-29T15:30:00Z",
    "lastLoginIp": "192.168.1.100",
    "pwdUpdatedAt": "2026-02-01T00:00:00Z",
    "roles": [
      {
        "id": 2,
        "roleCode": "SALES",
        "roleName": "销售员"
      }
    ],
    "createdAt": "2026-01-01T00:00:00Z",
    "createdBy": 1,
    "createdByName": "系统管理员"
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 3.3 创建用户

**接口说明**：创建用户。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/users` |
| 认证 | 是 |
| 权限 | `system:user:create` |

**请求参数**：

```json
{
  "username": "lisi",
  "password": "password123",
  "realName": "李四",
  "phone": "13900139000",
  "email": "lisi@example.com",
  "orgId": 9876543210987654321,
  "roleIds": [2, 3],
  "remark": "新员工"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名，4-20字符 |
| password | String | 是 | 密码，6-20字符 |
| realName | String | 是 | 真实姓名 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |
| orgId | Long | 否 | 组织ID |
| roleIds | List<Long> | 否 | 角色ID列表 |
| remark | String | 否 | 备注 |

**响应示例**：

```json
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1234567890123456790,
    "username": "lisi",
    "realName": "李四"
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 3.4 更新用户

**接口说明**：更新用户信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/users/{id}` |
| 认证 | 是 |
| 权限 | `system:user:update` |

**请求参数**：

```json
{
  "realName": "李四(改)",
  "phone": "13900139001",
  "email": "lisi_new@example.com",
  "orgId": 9876543210987654322,
  "roleIds": [2],
  "remark": "信息更新"
}
```

---

### 3.5 删除用户

**接口说明**：删除用户（软删除）。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /system/users/{id}` |
| 认证 | 是 |
| 权限 | `system:user:delete` |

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

### 3.6 重置密码

**接口说明**：管理员重置用户密码。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/users/{id}/reset-password` |
| 认证 | 是 |
| 权限 | `system:user:reset-pwd` |

**请求参数**：

```json
{
  "newPassword": "newpassword123"
}
```

---

### 3.7 修改密码

**接口说明**：用户修改自己的密码。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/users/password` |
| 认证 | 是 |

**请求参数**：

```json
{
  "oldPassword": "oldpassword123",
  "newPassword": "newpassword123"
}
```

---

### 3.8 启用/禁用用户

**接口说明**：启用或禁用用户。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/users/{id}/status` |
| 认证 | 是 |
| 权限 | `system:user:update` |

**请求参数**：

```json
{
  "status": 0
}
```

---

## 4. 角色管理接口

### 4.1 分页查询角色

**接口说明**：分页查询角色列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/roles` |
| 认证 | 是 |
| 权限 | `system:role:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| roleCode | String | 否 | 角色编码 |
| roleName | String | 否 | 角色名称（模糊查询） |
| status | Integer | 否 | 状态 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1,
        "roleCode": "ADMIN",
        "roleName": "系统管理员",
        "dataScope": 1,
        "sortOrder": 1,
        "status": 1,
        "remark": "系统管理员角色",
        "createdAt": "2026-01-01T00:00:00Z"
      }
    ],
    "total": 6,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 4.2 查询角色详情

**接口说明**：根据ID查询角色详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/roles/{id}` |
| 认证 | 是 |
| 权限 | `system:role:query` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1,
    "roleCode": "ADMIN",
    "roleName": "系统管理员",
    "dataScope": 1,
    "sortOrder": 1,
    "status": 1,
    "remark": "系统管理员角色",
    "permissions": [
      {
        "id": 1,
        "permissionCode": "system:user:list",
        "permissionName": "用户列表"
      }
    ],
    "createdAt": "2026-01-01T00:00:00Z"
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 4.3 创建角色

**接口说明**：创建角色。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/roles` |
| 认证 | 是 |
| 权限 | `system:role:create` |

**请求参数**：

```json
{
  "roleCode": "SALES_ASSISTANT",
  "roleName": "销售助理",
  "dataScope": 3,
  "sortOrder": 4,
  "remark": "销售助理角色"
}
```

---

### 4.4 更新角色

**接口说明**：更新角色信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/roles/{id}` |
| 认证 | 是 |
| 权限 | `system:role:update` |

---

### 4.5 删除角色

**接口说明**：删除角色。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /system/roles/{id}` |
| 认证 | 是 |
| 权限 | `system:role:delete` |

**注意**：删除角色前需检查是否有关联用户。

---

### 4.6 分配权限

**接口说明**：为角色分配权限。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/roles/{id}/permissions` |
| 认证 | 是 |
| 权限 | `system:role:update` |

**请求参数**：

```json
{
  "permissionIds": [1, 2, 3, 4, 5]
}
```

---

### 4.7 查询角色用户列表

**接口说明**：查询角色下的用户列表。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/roles/{id}/users` |
| 认证 | 是 |
| 权限 | `system:role:query` |

---

## 5. 权限管理接口

### 5.1 查询权限树

**接口说明**：查询权限树形结构。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/permissions/tree` |
| 认证 | 是 |
| 权限 | `system:permission:list` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "permissionCode": "system",
      "permissionName": "系统管理",
      "permissionType": 1,
      "children": [
        {
          "id": 2,
          "permissionCode": "system:user",
          "permissionName": "用户管理",
          "permissionType": 1,
          "children": [
            {
              "id": 3,
              "permissionCode": "system:user:list",
              "permissionName": "用户列表",
              "permissionType": 2
            },
            {
              "id": 4,
              "permissionCode": "system:user:create",
              "permissionName": "新增用户",
              "permissionType": 2
            }
          ]
        }
      ]
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 5.2 创建权限

**接口说明**：创建权限。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/permissions` |
| 认证 | 是 |
| 权限 | `system:permission:create` |

**请求参数**：

```json
{
  "permissionCode": "system:user:delete",
  "permissionName": "删除用户",
  "permissionType": 2,
  "parentId": 2,
  "menuId": 2,
  "sortOrder": 4,
  "remark": "删除用户权限"
}
```

---

### 5.3 更新权限

**接口说明**：更新权限信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/permissions/{id}` |
| 认证 | 是 |
| 权限 | `system:permission:update` |

---

### 5.4 删除权限

**接口说明**：删除权限。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /system/permissions/{id}` |
| 认证 | 是 |
| 权限 | `system:permission:delete` |

---

## 6. 菜单管理接口

### 6.1 查询菜单树

**接口说明**：查询菜单树形结构。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/menus/tree` |
| 认证 | 是 |
| 权限 | `system:menu:list` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "menuName": "系统管理",
      "menuCode": "system",
      "menuType": 1,
      "path": "/system",
      "icon": "setting",
      "sortOrder": 1,
      "children": [
        {
          "id": 2,
          "menuName": "用户管理",
          "menuCode": "system_user",
          "menuType": 2,
          "path": "/system/user",
          "component": "system/user/index",
          "icon": "user",
          "sortOrder": 1,
          "children": [
            {
              "id": 3,
              "menuName": "新增用户",
              "menuCode": "system_user_create",
              "menuType": 3,
              "permissionCode": "system:user:create",
              "sortOrder": 1
            }
          ]
        }
      ]
    }
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 6.2 查询用户菜单

**接口说明**：查询当前用户的菜单树。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/menus/user` |
| 认证 | 是 |

**响应示例**：同菜单树，但只返回用户有权限的菜单。

---

### 6.3 创建菜单

**接口说明**：创建菜单。

| 项目 | 说明 |
|------|------|
| 路径 | `POST /system/menus` |
| 认证 | 是 |
| 权限 | `system:menu:create` |

**请求参数**：

```json
{
  "menuName": "用户管理",
  "menuCode": "system_user",
  "parentId": 1,
  "menuType": 2,
  "path": "/system/user",
  "component": "system/user/index",
  "icon": "user",
  "sortOrder": 1,
  "visible": 1,
  "status": 1,
  "isExternal": 0,
  "isCached": 1,
  "remark": "用户管理菜单"
}
```

---

### 6.4 更新菜单

**接口说明**：更新菜单信息。

| 项目 | 说明 |
|------|------|
| 路径 | `PUT /system/menus/{id}` |
| 认证 | 是 |
| 权限 | `system:menu:update` |

---

### 6.5 删除菜单

**接口说明**：删除菜单。

| 项目 | 说明 |
|------|------|
| 路径 | `DELETE /system/menus/{id}` |
| 认证 | 是 |
| 权限 | `system:menu:delete` |

---

## 7. 操作日志接口

### 7.1 分页查询日志

**接口说明**：分页查询操作日志。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/logs` |
| 认证 | 是 |
| 权限 | `system:log:list` |

**请求参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码 |
| size | int | 否 | 每页条数 |
| userId | Long | 否 | 操作用户ID |
| username | String | 否 | 用户名 |
| operationType | String | 否 | 操作类型 |
| status | Integer | 否 | 操作状态 |
| startTime | String | 否 | 开始时间 |
| endTime | String | 否 | 结束时间 |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "traceId": "abc123def456",
        "userId": 1,
        "username": "admin",
        "operationType": "LOGIN",
        "operationDesc": "用户登录",
        "requestMethod": "POST",
        "requestUrl": "/system/auth/login",
        "ip": "192.168.1.100",
        "executeTime": 150,
        "status": 1,
        "createdAt": "2026-03-30T10:00:00Z"
      }
    ],
    "total": 1000,
    "size": 10,
    "current": 1,
    "pages": 100
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 7.2 查询日志详情

**接口说明**：查询日志详情。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/logs/{id}` |
| 认证 | 是 |
| 权限 | `system:log:query` |

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": {
    "id": 1234567890123456789,
    "traceId": "abc123def456",
    "userId": 1,
    "username": "admin",
    "operationType": "CREATE",
    "operationDesc": "创建用户",
    "requestMethod": "POST",
    "requestUrl": "/system/users",
    "requestParams": "{\"username\":\"lisi\",\"realName\":\"李四\"}",
    "responseResult": "{\"code\":200,\"message\":\"创建成功\"}",
    "ip": "192.168.1.100",
    "userAgent": "Mozilla/5.0...",
    "executeTime": 250,
    "status": 1,
    "createdAt": "2026-03-30T10:00:00Z"
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

---

### 7.3 导出日志

**接口说明**：导出操作日志。

| 项目 | 说明 |
|------|------|
| 路径 | `GET /system/logs/export` |
| 认证 | 是 |
| 权限 | `system:log:export` |

**响应**：Excel文件下载。

---

## 8. 接口权限对照表

| 接口 | 权限编码 | 说明 |
|------|----------|------|
| POST /system/auth/login | - | 无需权限 |
| POST /system/auth/logout | - | 登录即可 |
| GET /system/auth/userinfo | - | 登录即可 |
| GET /system/users | system:user:list | 用户列表 |
| GET /system/users/{id} | system:user:query | 用户查询 |
| POST /system/users | system:user:create | 用户创建 |
| PUT /system/users/{id} | system:user:update | 用户更新 |
| DELETE /system/users/{id} | system:user:delete | 用户删除 |
| PUT /system/users/{id}/reset-password | system:user:reset-pwd | 重置密码 |
| GET /system/roles | system:role:list | 角色列表 |
| POST /system/roles | system:role:create | 角色创建 |
| PUT /system/roles/{id} | system:role:update | 角色更新 |
| DELETE /system/roles/{id} | system:role:delete | 角色删除 |
| GET /system/menus/tree | system:menu:list | 菜单列表 |
| POST /system/menus | system:menu:create | 菜单创建 |
| PUT /system/menus/{id} | system:menu:update | 菜单更新 |
| DELETE /system/menus/{id} | system:menu:delete | 菜单删除 |
| GET /system/logs | system:log:list | 日志列表 |
| GET /system/logs/export | system:log:export | 日志导出 |

---

## 9. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
