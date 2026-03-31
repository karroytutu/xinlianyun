# system-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统系统管理模块

---

## 1. 业务流程定义

### 1.1 用户认证流程

#### 1.1.1 用户登录流程

**流程名称**：用户登录认证
**触发条件**：用户提交用户名和密码
**参与者**：用户、Gateway、system-svc、Redis

**流程步骤**：

1. 用户提交登录请求（用户名、密码）
2. Gateway转发请求到system-svc
3. system-svc验证用户名是否存在
4. system-svc验证密码是否正确（BCrypt比对）
5. system-svc检查用户状态是否启用
6. system-svc生成JWT Token
7. system-svc将Token缓存到Redis
8. system-svc更新用户最后登录时间和IP
9. 返回Token给用户

**流程图**：

```mermaid
flowchart TD
    A[用户提交登录请求] --> B{用户名是否存在?}
    B -->|否| C[返回: 用户名或密码错误]
    B -->|是| D{密码是否正确?}
    D -->|否| C
    D -->|是| E{用户是否启用?}
    E -->|否| F[返回: 用户已被禁用]
    E -->|是| G[生成JWT Token]
    G --> H[缓存Token到Redis]
    H --> I[更新最后登录时间/IP]
    I --> J[返回Token]

    style C fill:#FF6B6B
    style F fill:#FF6B6B
    style J fill:#90EE90
```

#### 1.1.2 Token刷新流程

**流程说明**：

- AccessToken有效期：2小时
- RefreshToken有效期：7天
- 刷新时生成新的AccessToken，RefreshToken不变

**流程图**：

```mermaid
flowchart TD
    A[提交RefreshToken] --> B{Token是否有效?}
    B -->|否| C[返回: Token无效]
    B -->|是| D{Token是否过期?}
    D -->|是| C
    D -->|否| E[生成新的AccessToken]
    E --> F[更新Redis缓存]
    F --> G[返回新Token]

    style C fill:#FF6B6B
    style G fill:#90EE90
```

---

### 1.2 用户管理流程

#### 1.2.1 用户创建流程

**流程步骤**：

1. 校验用户名是否已存在
2. 校验组织ID是否存在（调用basics-svc）
3. 校验角色ID是否有效
4. 密码BCrypt加密
5. 创建用户记录
6. 创建用户角色关联

**校验规则**：

| 校验项 | 规则 | 错误码 |
|--------|------|--------|
| 用户名 | 4-20字符，仅字母数字下划线，唯一 | 900106 |
| 密码 | 6-20字符，必须包含字母和数字 | 100002 |
| 手机号 | 11位数字格式 | 100002 |
| 邮箱 | 邮箱格式 | 100002 |
| 组织ID | 必须存在 | 100005 |

**流程图**：

```mermaid
flowchart TD
    A[提交用户创建请求] --> B{用户名是否已存在?}
    B -->|是| C[返回: 用户名已存在]
    B -->|否| D{组织是否存在?}
    D -->|否| E[返回: 组织不存在]
    D -->|是| F{角色是否有效?}
    F -->|否| G[返回: 角色不存在]
    F -->|是| H[密码加密]
    H --> I[创建用户记录]
    I --> J[创建用户角色关联]
    J --> K[返回创建成功]

    style C fill:#FF6B6B
    style E fill:#FF6B6B
    style G fill:#FF6B6B
    style K fill:#90EE90
```

#### 1.2.2 密码修改流程

**场景区分**：

| 场景 | 触发方 | 流程 |
|------|--------|------|
| 管理员重置密码 | 管理员 | 直接设置新密码，无需原密码 |
| 用户修改密码 | 用户本人 | 需验证原密码 |

**用户修改密码流程**：

```mermaid
flowchart TD
    A[提交密码修改请求] --> B{原密码是否正确?}
    B -->|否| C[返回: 原密码错误]
    B -->|是| D{新密码是否与原密码相同?}
    D -->|是| E[返回: 新密码不能与原密码相同]
    D -->|否| F[新密码加密]
    F --> G[更新密码]
    G --> H[记录密码更新时间]
    H --> I[清除用户Token缓存]
    I --> J[返回修改成功]

    style C fill:#FF6B6B
    style E fill:#FF6B6B
    style J fill:#90EE90
```

---

### 1.3 角色管理流程

#### 1.3.1 角色创建流程

**校验规则**：

| 校验项 | 规则 | 错误码 |
|--------|------|--------|
| 角色编码 | 唯一，大写字母下划线 | 900107 |
| 角色名称 | 必填 | 100002 |
| 数据权限 | 1-全部 2-本组织 3-本人 | 100002 |

#### 1.3.2 角色删除流程

**删除前置检查**：

```mermaid
flowchart TD
    A[提交角色删除请求] --> B{角色是否关联用户?}
    B -->|是| C[返回: 角色已关联用户,无法删除]
    B -->|否| D[删除角色权限关联]
    D --> E[软删除角色]
    E --> F[返回删除成功]

    style C fill:#FF6B6B
    style F fill:#90EE90
```

---

### 1.4 权限校验流程

#### 1.4.1 权限校验流程

**流程步骤**：

1. 从Token中解析用户ID
2. 查询用户的所有角色
3. 查询角色的所有权限
4. 判断是否包含目标权限

**流程图**：

```mermaid
flowchart TD
    A[接收权限校验请求] --> B[从Token解析用户ID]
    B --> C[查询用户角色列表]
    C --> D[合并所有角色的权限]
    D --> E{是否包含目标权限?}
    E -->|是| F[返回: 有权限]
    E -->|否| G[返回: 无权限]

    style F fill:#90EE90
    style G fill:#FF6B6B
```

#### 1.4.2 数据权限过滤

**数据权限类型**：

| 类型 | 说明 | 实现方式 |
|------|------|----------|
| 全部数据 | 可查看所有数据 | 无过滤条件 |
| 本组织数据 | 只能查看本组织的数据 | WHERE org_id = current_user.org_id |
| 本人数据 | 只能查看自己创建的数据 | WHERE created_by = current_user.id |

---

## 2. 状态机设计

### 2.1 用户状态机

**状态定义**：

| 状态值 | 状态名称 | 说明 |
|--------|----------|------|
| 1 | 启用 | 用户正常可用 |
| 0 | 禁用 | 用户禁止登录 |

**状态转换规则**：

```mermaid
stateDiagram-v2
    [*] --> 启用: 创建用户
    启用 --> 禁用: 禁用用户
    禁用 --> 启用: 启用用户
    启用 --> [*]: 删除用户
    禁用 --> [*]: 删除用户
```

**转换条件**：

| 转换 | 触发条件 | 权限 | 说明 |
|------|----------|------|------|
| 启用→禁用 | 管理员操作 | system:user:update | 用户无法登录 |
| 禁用→启用 | 管理员操作 | system:user:update | 恢复登录权限 |

---

### 2.2 角色状态机

**状态定义**：

| 状态值 | 状态名称 | 说明 |
|--------|----------|------|
| 1 | 启用 | 角色正常可用 |
| 0 | 禁用 | 角色禁止使用 |

**状态转换规则**：

```mermaid
stateDiagram-v2
    [*] --> 启用: 创建角色
    启用 --> 禁用: 禁用角色
    禁用 --> 启用: 启用角色
    启用 --> [*]: 删除角色
    禁用 --> [*]: 删除角色
```

---

## 3. 业务规则

### 3.1 用户名规则

| 规则 | 说明 |
|------|------|
| 长度 | 4-20个字符 |
| 字符 | 仅允许字母、数字、下划线 |
| 唯一性 | 全局唯一，不区分大小写 |
| 保留字 | 禁止使用 admin、root、system、test |

### 3.2 密码规则

| 规则 | 说明 |
|------|------|
| 长度 | 6-20个字符 |
| 复杂度 | 必须包含字母和数字 |
| 加密方式 | BCrypt（cost=10） |
| 历史检查 | 不检查历史密码（可扩展） |

### 3.3 权限编码规则

```
格式: {模块}:{资源}:{操作}

示例:
├── system:user:list      # 系统模块-用户资源-列表操作
├── system:user:create    # 系统模块-用户资源-创建操作
├── system:user:update    # 系统模块-用户资源-更新操作
├── system:user:delete    # 系统模块-用户资源-删除操作
├── order:view            # 订单模块-查看权限
├── order:create          # 订单模块-创建权限
└── order:approve         # 订单模块-审批权限
```

### 3.4 角色编码规则

```
格式: 大写字母+下划线

示例:
├── ADMIN              # 系统管理员
├── SALES_MANAGER      # 销售主管
├── SALES              # 销售员
├── WAREHOUSE_MANAGER  # 仓库主管
├── WAREHOUSE          # 仓管员
└── FINANCE            # 财务
```

### 3.5 菜单编码规则

```
格式: {模块}_{子模块}_{操作}

示例:
├── system              # 系统管理(目录)
├── system_user         # 用户管理(菜单)
├── system_user_create  # 新增用户(按钮)
├── order               # 订单管理(目录)
├── order_sales         # 销售订单(菜单)
└── order_sales_create  # 新增订单(按钮)
```

---

## 4. 安全规则

### 4.1 Token安全

| 规则 | 说明 |
|------|------|
| Token类型 | JWT |
| 签名算法 | HS256 |
| AccessToken有效期 | 2小时 |
| RefreshToken有效期 | 7天 |
| Token存储 | Redis缓存 |
| Token刷新 | 支持无感刷新 |

### 4.2 密码安全

| 规则 | 说明 |
|------|------|
| 加密算法 | BCrypt |
| 加密强度 | cost=10 |
| 传输安全 | HTTPS加密传输 |
| 存储 | 仅存储加密后的密文 |

### 4.3 登录安全

| 规则 | 说明 |
|------|------|
| 登录失败处理 | 返回通用错误提示，不区分用户名或密码错误 |
| 登录日志 | 记录登录时间和IP |
| 并发登录 | 允许，不强制单点登录 |
| 强制登出 | 禁用用户时清除Token缓存 |

---

## 5. 异常处理

### 5.1 业务异常定义

| 错误码 | 错误信息 | 处理建议 |
|--------|----------|----------|
| 900101 | 登录令牌无效 | 重新登录 |
| 900102 | 登录令牌已过期 | 使用RefreshToken刷新或重新登录 |
| 900103 | 用户名或密码错误 | 检查用户名和密码 |
| 900104 | 用户已被禁用 | 联系管理员 |
| 900105 | 用户不存在 | 检查用户ID |
| 900106 | 用户名已存在 | 更换用户名 |
| 900107 | 角色编码已存在 | 更换角色编码 |
| 900108 | 角色不存在 | 检查角色ID |
| 900109 | 权限编码已存在 | 更换权限编码 |
| 900110 | 菜单编码已存在 | 更换菜单编码 |
| 900111 | 原密码错误 | 检查原密码 |
| 900112 | 新密码不能与原密码相同 | 设置不同的密码 |

### 5.2 异常处理策略

```java
/**
 * 业务异常
 */
public class BusinessException extends RuntimeException {
    private final int code;
    private final String message;

    public BusinessException(ResultCodeEnum resultCode) {
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }
}

/**
 * 全局异常处理
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return Result.error(100002, message);
    }
}
```

---

## 6. 缓存设计

### 6.1 Redis缓存策略

| Key格式 | 数据类型 | 过期时间 | 说明 |
|---------|----------|----------|------|
| `erp:system:user:token:{userId}` | String | 2小时 | 用户Token缓存 |
| `erp:system:user:permissions:{userId}` | Set | 30分钟 | 用户权限列表缓存 |
| `erp:system:user:roles:{userId}` | Set | 30分钟 | 用户角色列表缓存 |
| `erp:system:menu:tree` | String | 1小时 | 菜单树缓存 |

### 6.2 缓存更新策略

| 场景 | 更新策略 |
|------|----------|
| 用户登录 | 写入Token缓存 |
| 用户登出 | 删除Token缓存 |
| 用户禁用 | 删除Token缓存 |
| 修改角色权限 | 删除用户权限缓存 |
| 修改菜单 | 删除菜单树缓存 |

---

## 7. 操作日志记录

### 7.1 日志记录方式

采用AOP切面自动记录操作日志：

```java
@Aspect
@Component
public class OperationLogAspect {

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint point, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;

        try {
            result = point.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            // 异步记录日志
            saveLog(point, operationLog, startTime, result, exception);
        }
    }
}
```

### 7.2 日志注解定义

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    /** 操作类型 */
    String type();
    /** 操作描述 */
    String description();
    /** 是否记录请求参数 */
    boolean recordParams() default true;
    /** 是否记录响应结果 */
    boolean recordResult() default false;
}
```

### 7.3 使用示例

```java
@PostMapping
@OperationLog(type = "CREATE", description = "创建用户")
public Result<UserVO> createUser(@RequestBody @Valid UserCreateDTO dto) {
    // ...
}
```

---

## 8. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [数据模型设计](./data-model.md)
- [API接口规范](./api-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
