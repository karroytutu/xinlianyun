# system-svc 服务间调用接口

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统微服务间调用

---

## 1. 接口概述

### 1.1 服务定位

system-svc 作为系统基础服务，为其他业务服务提供用户信息查询、权限校验、组织信息查询等能力。

### 1.2 接口清单

| 方法 | 路径 | 说明 | 调用方 |
|------|------|------|--------|
| GET | /system/internal/users/{id} | 根据ID查询用户 | 所有服务 |
| POST | /system/internal/users/batch | 批量查询用户 | 所有服务 |
| GET | /system/internal/users/{id}/permissions | 查询用户权限列表 | gateway-svc, 业务服务 |
| POST | /system/internal/permissions/check | 权限校验 | gateway-svc, 业务服务 |
| GET | /system/internal/organizations/{id} | 查询组织信息 | 所有服务 |
| GET | /system/internal/organizations/tree | 查询组织树 | 所有服务 |

### 1.3 服务依赖关系

```
                    ┌─────────────┐
                    │ system-svc  │ ◀──── 被调用方
                    └─────────────┘
                          ▲
                          │ Feign Client
         ┌────────────────┼────────────────┐
         │                │                │
    ┌────────┐      ┌──────────┐     ┌──────────┐
    │gateway │      │basics-svc│     │ 其他服务  │
    │  -svc  │      │          │     │ order等  │
    └────────┘      └──────────┘     └──────────┘
```

> **注意**：组织架构信息归属 basics-svc 管理，system-svc 的组织查询接口通过调用 basics-svc 实现。

---

## 2. Feign Client 定义

### 2.1 SystemInternalClient

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统服务内部接口
 */
@FeignClient(name = "system-svc", contextId = "systemInternalClient")
public interface SystemInternalClient {

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/system/internal/users/{id}")
    Result<UserDTO> getUserById(@PathVariable("id") Long id);

    /**
     * 批量查询用户
     *
     * @param ids 用户ID列表
     * @return 用户列表
     */
    @PostMapping("/system/internal/users/batch")
    Result<List<UserDTO>> batchGetUsers(@RequestBody List<Long> ids);

    /**
     * 查询用户权限列表
     *
     * @param id 用户ID
     * @return 权限编码列表
     */
    @GetMapping("/system/internal/users/{id}/permissions")
    Result<List<String>> getUserPermissions(@PathVariable("id") Long id);

    /**
     * 权限校验
     *
     * @param request 权限校验请求
     * @return 校验结果
     */
    @PostMapping("/system/internal/permissions/check")
    Result<PermissionCheckResultDTO> checkPermission(@RequestBody PermissionCheckRequestDTO request);

    /**
     * 查询组织信息
     *
     * @param id 组织ID
     * @return 组织信息
     */
    @GetMapping("/system/internal/organizations/{id}")
    Result<OrganizationDTO> getOrganizationById(@PathVariable("id") Long id);

    /**
     * 查询组织树
     *
     * @param orgType 组织类型（可选）
     * @return 组织树
     */
    @GetMapping("/system/internal/organizations/tree")
    Result<List<OrganizationTreeDTO>> getOrganizationTree(
            @RequestParam(value = "orgType", required = false) Integer orgType);
}
```

---

## 3. DTO 定义

### 3.1 UserDTO - 用户信息

```java
package com.fmc.erp.common.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 用户信息DTO
 */
@Data
public class UserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    /** 头像URL */
    private String avatar;

    /** 组织ID */
    private Long orgId;

    /** 组织名称 */
    private String orgName;

    /** 状态：1-启用 0-禁用 */
    private Integer status;
}
```

**JSON示例**：

```json
{
  "id": 1234567890123456789,
  "username": "zhangsan",
  "realName": "张三",
  "phone": "13800138000",
  "email": "zhangsan@example.com",
  "avatar": null,
  "orgId": 9876543210987654321,
  "orgName": "销售部",
  "status": 1
}
```

---

### 3.2 UserSimpleDTO - 用户简要信息

```java
package com.fmc.erp.common.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 用户简要信息DTO
 */
@Data
public class UserSimpleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;
}
```

---

### 3.3 OrganizationDTO - 组织信息

```java
package com.fmc.erp.common.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 组织信息DTO
 */
@Data
public class OrganizationDTO implements Serializable {

    private static final long serialVersionUID = 1L;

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

**JSON示例**：

```json
{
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
```

---

### 3.4 OrganizationTreeDTO - 组织树

```java
package com.fmc.erp.common.dto;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 组织树DTO
 */
@Data
public class OrganizationTreeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 组织ID */
    private Long id;

    /** 组织名称 */
    private String orgName;

    /** 组织编码 */
    private String orgCode;

    /** 子组织列表 */
    private List<OrganizationTreeDTO> children;
}
```

**JSON示例**：

```json
[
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
```

---

### 3.5 PermissionCheckRequestDTO - 权限校验请求

```java
package com.fmc.erp.common.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 权限校验请求DTO
 */
@Data
public class PermissionCheckRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;

    /** 权限编码 */
    private String permissionCode;

    /** 资源ID（可选，用于数据权限校验） */
    private Long resourceId;
}
```

**JSON示例**：

```json
{
  "userId": 1234567890123456789,
  "permissionCode": "order:create",
  "resourceId": null
}
```

---

### 3.6 PermissionCheckResultDTO - 权限校验结果

```java
package com.fmc.erp.common.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 权限校验结果DTO
 */
@Data
public class PermissionCheckResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 是否有权限 */
    private Boolean hasPermission;

    /** 数据权限范围：ALL-全部 DEPARTMENT-本组织 SELF-本人 */
    private String dataScope;
}
```

**JSON示例**：

```json
{
  "hasPermission": true,
  "dataScope": "DEPARTMENT"
}
```

---

## 4. 接口详细说明

### 4.1 根据ID查询用户

**接口路径**：`GET /system/internal/users/{id}`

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
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**调用场景**：

- gateway-svc 解析Token后获取用户详情
- 业务服务需要获取用户基本信息（如下单时获取销售员信息）

---

### 4.2 批量查询用户

**接口路径**：`POST /system/internal/users/batch`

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
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**调用场景**：

- 订单列表展示时批量获取创建人、审批人信息
- 报表服务聚合用户信息

---

### 4.3 查询用户权限列表

**接口路径**：`GET /system/internal/users/{id}/permissions`

**请求示例**：

```
GET /system/internal/users/1234567890123456789/permissions
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
  "data": [
    "order:view",
    "order:create",
    "order:approve",
    "customer:view",
    "product:view"
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**调用场景**：

- gateway-svc 网关层权限校验
- 前端获取用户权限列表用于按钮控制

---

### 4.4 权限校验

**接口路径**：`POST /system/internal/permissions/check`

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
  "message": "校验成功",
  "data": {
    "hasPermission": true,
    "dataScope": "DEPARTMENT"
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**调用场景**：

- gateway-svc 网关层API权限校验
- 业务服务关键操作前的权限检查

---

### 4.5 查询组织信息

**接口路径**：`GET /system/internal/organizations/{id}`

> **注意**：此接口由 system-svc 转发到 basics-svc 实现

**请求示例**：

```
GET /system/internal/organizations/9876543210987654321
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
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
  },
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**调用场景**：

- 业务服务获取组织信息
- 用户管理时获取组织名称

---

### 4.6 查询组织树

**接口路径**：`GET /system/internal/organizations/tree`

> **注意**：此接口由 system-svc 转发到 basics-svc 实现

**请求示例**：

```
GET /system/internal/organizations/tree?orgType=2
```

**响应示例**：

```json
{
  "code": 200,
  "message": "查询成功",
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
  ],
  "timestamp": "2026-03-30T10:00:00Z"
}
```

**调用场景**：

- 前端组织选择组件
- 数据权限配置时选择组织范围

---

## 5. 服务间调用关系

### 5.1 system-svc 提供的接口

| 接口 | 调用方 | 说明 |
|------|--------|------|
| `/internal/users/{id}` | gateway-svc, basics-svc, order-svc, wms-svc, crm-svc, finance-svc, marketing-svc, report-svc | 用户信息查询 |
| `/internal/users/batch` | order-svc, report-svc | 批量用户查询 |
| `/internal/users/{id}/permissions` | gateway-svc | 用户权限查询 |
| `/internal/permissions/check` | gateway-svc, order-svc | 权限校验 |

### 5.2 system-svc 调用的接口

| 接口 | 提供方 | 说明 |
|------|--------|------|
| `/basics/internal/organizations/{id}` | basics-svc | 组织信息查询 |
| `/basics/internal/organizations/tree` | basics-svc | 组织树查询 |

### 5.3 调用时序图

```
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│ gateway  │     │ system   │     │ basics   │     │  Redis   │
│   -svc   │     │   -svc   │     │   -svc   │     │          │
└────┬─────┘     └────┬─────┘     └────┬─────┘     └────┬─────┘
     │                │                │                │
     │ GET /internal/users/{id}        │                │
     │───────────────▶│                │                │
     │                │ 查询缓存        │                │
     │                │───────────────────────────────▶│
     │                │                │   缓存未命中    │
     │                │◀───────────────────────────────│
     │                │ 查询数据库      │                │
     │                │───────────────────────────────▶│
     │                │                │    用户数据    │
     │                │◀───────────────────────────────│
     │   用户信息      │                │                │
     │◀───────────────│                │                │
     │                │                │                │
```

---

## 6. 错误处理

### 6.1 常见错误码

| 错误码 | 说明 | 处理建议 |
|--------|------|----------|
| 100005 | 资源不存在 | 检查ID是否正确 |
| 100003 | 认证失败 | 检查Token是否有效 |
| 100004 | 权限不足 | 检查用户权限配置 |
| 900101 | Token无效 | 重新登录 |
| 900102 | Token过期 | 刷新Token |
| 900105 | 用户不存在 | 检查用户ID |

### 6.2 Feign调用异常处理

```java
@Component
public class SystemInternalClientFallback implements SystemInternalClient {

    @Override
    public Result<UserDTO> getUserById(Long id) {
        return Result.error(100001, "系统服务不可用，请稍后重试");
    }

    @Override
    public Result<List<UserDTO>> batchGetUsers(List<Long> ids) {
        return Result.error(100001, "系统服务不可用，请稍后重试");
    }

    @Override
    public Result<List<String>> getUserPermissions(Long id) {
        return Result.error(100001, "系统服务不可用，请稍后重试");
    }

    @Override
    public Result<PermissionCheckResultDTO> checkPermission(PermissionCheckRequestDTO request) {
        // 权限校验失败时，默认返回无权限
        PermissionCheckResultDTO result = new PermissionCheckResultDTO();
        result.setHasPermission(false);
        return Result.success(result);
    }

    @Override
    public Result<OrganizationDTO> getOrganizationById(Long id) {
        return Result.error(100001, "系统服务不可用，请稍后重试");
    }

    @Override
    public Result<List<OrganizationTreeDTO>> getOrganizationTree(Integer orgType) {
        return Result.error(100001, "系统服务不可用，请稍后重试");
    }
}
```

---

## 7. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [数据模型设计](./data-model.md)
- [API接口规范](./api-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
