# crm-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统客户关系管理模块

---

## 1. 业务概述

crm-svc 作为ERP系统的客户关系管理服务，承担以下核心职责：

- **客户档案管理**：客户全生命周期管理，从潜在客户到正式客户的转化
- **信用额度管控**：客户信用额度设置、查询、扣减与释放
- **拜访管理**：销售人员拜访记录管理，客户关系维护
- **投诉处理**：客户投诉建议的接收、处理与跟踪
- **数据统计**：客户消费数据、欠款数据的实时更新

---

## 2. 核心业务流程

### 2.1 客户创建流程

```mermaid
flowchart TD
    A[用户提交客户创建] --> B{校验客户编码}
    B -->|编码已存在| C[返回错误: 客户编码已存在]
    B -->|编码唯一| D{校验销售员}
    D -->|销售员不存在| E[返回错误: 销售员不存在]
    D -->|销售员存在或为空| F[计算默认信用额度]
    F --> G[设置默认账期]
    G --> H[创建客户记录]
    H --> I[缓存客户信息]
    I --> J[返回客户ID]
```

**业务规则**：

1. **编码唯一性校验**：客户编码全局唯一，不可重复
2. **销售员校验**：若指定销售员ID，需验证销售员是否存在
3. **默认信用额度**：
   - 超市：默认 30,000 元
   - 便利店：默认 10,000 元
   - 二批商：默认 50,000 元
   - KA客户：默认 100,000 元
4. **默认账期**：根据客户类型设置默认账期
   - 超市/便利店：15天
   - 二批商：30天
   - KA客户：60天
5. **初始状态**：新创建客户默认为"潜在客户"状态

**代码示例**：

```java
@Service
public class CustomerServiceImpl implements ICustomerService {

    // 默认信用额度配置
    private static final Map<Integer, BigDecimal> DEFAULT_CREDIT_LIMIT = Map.of(
        1, new BigDecimal("30000"),   // 超市
        2, new BigDecimal("10000"),   // 便利店
        3, new BigDecimal("50000"),   // 二批商
        4, new BigDecimal("100000")   // KA客户
    );

    // 默认账期配置
    private static final Map<Integer, Integer> DEFAULT_PAYMENT_DAYS = Map.of(
        1, 15,   // 超市
        2, 15,   // 便利店
        3, 30,   // 二批商
        4, 60    // KA客户
    );

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createCustomer(CustomerCreateDTO dto) {
        // 1. 校验客户编码唯一性
        if (customerMapper.existsByCode(dto.getCustomerCode())) {
            throw new BusinessException(250101, "客户编码已存在");
        }

        // 2. 校验销售员（若指定）
        if (dto.getSalespersonId() != null) {
            UserDTO user = systemClient.getUserById(dto.getSalespersonId());
            if (user == null) {
                throw new BusinessException(250102, "销售员不存在");
            }
            dto.setSalespersonName(user.getRealName());
        }

        // 3. 创建客户
        CustomerEntity customer = new CustomerEntity();
        BeanUtils.copyProperties(dto, customer);

        // 设置默认值
        if (customer.getCreditLimit() == null) {
            customer.setCreditLimit(DEFAULT_CREDIT_LIMIT.get(dto.getCustomerType()));
        }
        if (customer.getPaymentDays() == null) {
            customer.setPaymentDays(DEFAULT_PAYMENT_DAYS.get(dto.getCustomerType()));
        }
        customer.setStatus(CustomerStatus.POTENTIAL.getCode());
        customer.setCreditUsed(BigDecimal.ZERO);

        customerMapper.insert(customer);

        // 4. 缓存客户信息
        cacheCustomer(customer);

        return customer.getId();
    }
}
```

---

### 2.2 客户状态变更流程

```mermaid
flowchart TD
    A[用户请求变更状态] --> B{校验客户存在}
    B -->|不存在| C[返回错误: 客户不存在]
    B -->|存在| D{校验状态变更规则}
    D -->|不允许变更| E[返回错误: 状态不允许变更]
    D -->|允许变更| F[更新客户状态]
    F --> G{新状态是否为正式客户}
    G -->|是| H[记录正式化时间]
    G -->|否| I[更新缓存]
    H --> I
    I --> J[返回成功]
```

**状态变更规则**：

| 当前状态 | 可变更状态 | 条件 |
|----------|------------|------|
| 潜在客户(1) | 正式客户(2) | 无 |
| 正式客户(2) | 停用客户(3) | 无未结订单 |
| 正式客户(2) | 黑名单(4) | 需审批 |
| 停用客户(3) | 正式客户(2) | 无 |
| 停用客户(3) | 黑名单(4) | 需审批 |
| 黑名单(4) | 无 | 不可变更 |

---

### 2.3 信用额度扣减流程

```mermaid
flowchart TD
    A[订单服务请求扣减额度] --> B{校验客户存在}
    B -->|不存在| C[返回错误: 客户不存在]
    B -->|存在| D{校验客户状态}
    D -->|非正式客户| E[返回错误: 客户状态不允许下单]
    D -->|正式客户| F[查询当前信用额度]
    F --> G{计算可用额度}
    G --> H{可用额度 >= 扣减金额?}
    H -->|否| I[返回错误: 信用额度不足]
    H -->|是| J[扣减已用额度]
    J --> K[记录额度变更日志]
    K --> L[更新缓存]
    L --> M[返回成功]
```

**信用额度计算公式**：

```
可用信用额度 = 信用额度 - 已用额度

校验规则：
1. 可用额度 ≥ 订单金额 → 允许下单
2. 可用额度 < 订单金额 → 拒绝下单，提示额度不足
```

**代码示例**：

```java
@Service
public class CreditServiceImpl implements ICreditService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deductCredit(Long customerId, CreditDeductDTO dto) {
        // 1. 查询客户
        CustomerEntity customer = customerMapper.selectById(customerId);
        if (customer == null) {
            throw new BusinessException(250102, "客户不存在");
        }

        // 2. 校验客户状态
        if (customer.getStatus() != CustomerStatus.FORMAL.getCode()) {
            throw new BusinessException(250103, "客户状态不允许下单");
        }

        // 3. 计算可用额度
        BigDecimal availableCredit = customer.getCreditLimit().subtract(customer.getCreditUsed());

        // 4. 校验额度是否充足
        if (availableCredit.compareTo(dto.getAmount()) < 0) {
            throw new BusinessException(250104,
                String.format("信用额度不足，可用额度: %s，需要: %s",
                    availableCredit, dto.getAmount()));
        }

        // 5. 扣减额度
        BigDecimal newUsed = customer.getCreditUsed().add(dto.getAmount());
        customer.setCreditUsed(newUsed);
        customerMapper.updateById(customer);

        // 6. 记录变更日志
        CreditLogEntity log = new CreditLogEntity();
        log.setCustomerId(customerId);
        log.setChangeType(CreditChangeType.DEDUCT.getCode());
        log.setChangeAmount(dto.getAmount());
        log.setBeforeAmount(customer.getCreditUsed().subtract(dto.getAmount()));
        log.setAfterAmount(newUsed);
        log.setRefType("ORDER");
        log.setRefId(dto.getOrderId());
        log.setRemark(dto.getRemark());
        creditLogMapper.insert(log);

        // 7. 更新缓存
        evictCustomerCache(customerId);
    }
}
```

---

### 2.4 投诉处理流程

```mermaid
flowchart TD
    A[创建投诉] --> B[分配处理人]
    B --> C[状态: 处理中]
    C --> D[处理人处理投诉]
    D --> E[填写处理结果]
    E --> F[状态: 已处理]
    F --> G{客户满意度评价}
    G --> H[状态: 已关闭]
    G --> I[重新处理]
    I --> D
```

**处理时限规则**：

| 优先级 | 处理时限 | 超时处理 |
|--------|----------|----------|
| 紧急 | 2小时 | 自动升级 |
| 普通 | 24小时 | 系统提醒 |
| 低优先级 | 72小时 | 系统提醒 |

---

## 3. 状态机设计

### 3.1 客户状态机

```
┌─────────────────────────────────────────────────────────────────────┐
│                         客户状态机                                   │
│                                                                     │
│   ┌─────────┐                                                      │
│   │  潜在   │ ──────── 正式化 ────────▶  ┌─────────┐               │
│   │ status=1│                          │  正式   │               │
│   └─────────┘                          │ status=2│               │
│        │                               └────┬────┘               │
│        │ 删除                               │                     │
│        ▼                                    │                     │
│   ┌─────────┐                    ┌──────────┼──────────┐         │
│   │ 已删除   │                    │          │          │         │
│   │is_deleted=1│                  ▼          ▼          ▼         │
│   └─────────┘              ┌─────────┐ ┌─────────┐ ┌─────────┐    │
│                            │  停用   │ │ 黑名单  │ │ 已删除   │    │
│                            │ status=3│ │ status=4│ │is_deleted=1│ │
│                            └────┬────┘ └─────────┘ └─────────┘    │
│                                 │                                  │
│                                 │ 启用                             │
│                                 ▼                                  │
│                            ┌─────────┐                            │
│                            │  正式   │                            │
│                            └─────────┘                            │
└─────────────────────────────────────────────────────────────────────┘
```

**状态转换规则**：

| 当前状态 | 操作 | 目标状态 | 触发条件 | 前置条件 |
|----------|------|----------|----------|----------|
| 潜在客户 | 正式化 | 正式客户 | 客户资质审核通过 | 无 |
| 潜在客户 | 删除 | 已删除 | 无关联数据 | 无 |
| 正式客户 | 停用 | 停用客户 | 客户暂停合作 | 无未结订单 |
| 正式客户 | 拉黑 | 黑名单 | 严重违规 | 审批通过 |
| 正式客户 | 删除 | 已删除 | - | 不允许 |
| 停用客户 | 启用 | 正式客户 | 恢复合作 | 无 |
| 停用客户 | 拉黑 | 黑名单 | 严重违规 | 审批通过 |
| 黑名单 | - | - | 不允许变更 | - |

**状态限制**：

| 状态 | 可下单 | 可收款 | 可创建拜访 |
|------|--------|--------|----------|
| 潜在客户 | 否 | 否 | 是 |
| 正式客户 | 是 | 是 | 是 |
| 停用客户 | 否 | 是 | 是 |
| 黑名单 | 否 | 是 | 否 |

---

### 3.2 投诉状态机

```
┌─────────┐                      ┌─────────┐
│ 待处理  │ ──── 分配处理人 ────▶ │ 处理中  │
│ status=1│                      │ status=2│
└─────────┘                      └────┬────┘
     │                                 │
     │ 取消                            │ 处理完成
     ▼                                 ▼
┌─────────┐                      ┌─────────┐
│ 已关闭  │                      │ 已处理  │
│ status=4│                      │ status=3│
└─────────┘                      └────┬────┘
                                      │
                                      │ 客户确认
                                      ▼
                                 ┌─────────┐
                                 │ 已关闭  │
                                 │ status=4│
                                 └─────────┘
```

**状态转换规则**：

| 当前状态 | 操作 | 目标状态 | 说明 |
|----------|------|----------|------|
| 待处理 | 分配处理人 | 处理中 | 指定处理人员 |
| 待处理 | 取消 | 已关闭 | 无效投诉 |
| 处理中 | 处理完成 | 已处理 | 填写处理结果 |
| 已处理 | 客户确认 | 已关闭 | 客户满意或超时自动关闭 |
| 已处理 | 重新处理 | 处理中 | 客户不满意 |

---

## 4. 业务规则

### 4.1 客户分类规则

| 客户类型 | 编码 | 特点 | 默认信用额度 | 默认账期 |
|----------|------|------|-------------|---------|
| 超市 | 1 | 中小型超市，订单量中等 | 30,000元 | 15天 |
| 便利店 | 2 | 便利店、小卖部，订单量小 | 10,000元 | 15天 |
| 二批商 | 3 | 二级批发商，订单量大 | 50,000元 | 30天 |
| KA客户 | 4 | 重点大客户，订单量大 | 100,000元 | 60天 |

### 4.2 信用额度规则

**额度设置规则**：

1. **初始额度**：根据客户类型自动设置默认额度
2. **额度调整**：
   - 销售主管可调整额度上限（需审批）
   - 财务可调整额度上限
3. **临时额度**：支持设置临时额度，到期自动恢复

**额度校验规则**：

```
下单时校验：
1. 可用额度 = 信用额度 - 已用额度
2. 可用额度 ≥ 订单金额 → 通过
3. 可用额度 < 订单金额 → 拒绝，返回错误码 250104
```

**额度变更场景**：

| 场景 | 操作 | 说明 |
|------|------|------|
| 创建订单 | 扣减 | 订单金额占用额度 |
| 取消订单 | 释放 | 释放占用的额度 |
| 订单发货 | 无变化 | 额度已被占用 |
| 收款入账 | 释放 | 根据收款金额释放额度 |
| 退货 | 释放 | 退货金额释放额度 |

### 4.3 删除规则

| 实体 | 删除条件 | 关联检查 |
|------|----------|----------|
| 客户 | 潜在客户可删除 | 无订单关联 |
| 联系人 | 可删除 | 非默认联系人 |
| 拜访记录 | 可删除 | 无 |
| 投诉建议 | 可删除 | 已关闭状态 |

### 4.4 编码规则

| 实体 | 编码规则 | 示例 | 说明 |
|------|----------|------|------|
| 客户 | CUS + 6位数字 | CUS000001 | 手工输入，唯一校验 |
| 投诉单 | CP + 日期 + 4位序号 | CP202603280001 | 系统自动生成 |

---

## 5. 缓存策略

### 5.1 缓存设计

| Key格式 | 数据类型 | 过期时间 | 说明 |
|---------|----------|----------|------|
| `erp:crm:customer:{id}` | String(JSON) | 30分钟 | 客户详情缓存 |
| `erp:crm:customer:code:{code}` | String | 30分钟 | 编码→ID映射 |
| `erp:crm:credit:{id}` | String(JSON) | 10分钟 | 信用额度缓存 |
| `erp:crm:customer:options` | String(JSON) | 1小时 | 客户下拉列表 |

### 5.2 缓存更新策略

**Cache-Aside Pattern**：

1. **读操作**：
   - 先查缓存
   - 缓存命中则直接返回
   - 缓存未命中则查数据库，然后写入缓存

2. **写操作**：
   - 先更新数据库
   - 然后删除缓存

**信用额度特殊处理**：

```java
// 信用额度变更时，使用分布式锁保证一致性
public void deductCredit(Long customerId, BigDecimal amount) {
    String lockKey = "erp:crm:credit:lock:" + customerId;
    try {
        // 获取分布式锁
        boolean locked = redisTemplate.opsForValue().setIfAbsent(
            lockKey, "1", 10, TimeUnit.SECONDS);

        if (!locked) {
            throw new BusinessException(100001, "系统繁忙，请稍后重试");
        }

        // 执行扣减逻辑
        doDeductCredit(customerId, amount);

    } finally {
        // 释放锁
        redisTemplate.delete(lockKey);
    }
}
```

---

## 6. 消息消费逻辑

### 6.1 消息消费清单

| Topic | 来源 | 处理逻辑 |
|-------|------|----------|
| `{env}_order_created` | order-svc | 更新客户消费统计 |
| `{env}_order_shipped` | wms-svc | 更新客户发货统计 |
| `{env}_order_delivered` | wms-svc | 更新客户签收统计 |
| `{env}_payment_completed` | finance-svc | 释放信用额度、更新欠款 |

### 6.2 订单创建消息处理

**消息格式**：

```json
{
  "orderId": 1111111111111111111,
  "orderNo": "SO202603280001",
  "customerId": 1234567890123456789,
  "orderAmount": 5000.00,
  "createdAt": "2026-03-28T14:00:00Z"
}
```

**处理逻辑**：

```java
@Component
@RocketMQMessageListener(
    topic = "${erp.rocketmq.topics.order-created}",
    consumerGroup = "${rocketmq.consumer.group-prefix}crm_order_consumer"
)
public class OrderCreatedConsumer implements RocketMQListener<OrderCreatedMessage> {

    @Override
    public void onMessage(OrderCreatedMessage message) {
        // 更新客户消费统计
        customerMapper.updateOrderStats(
            message.getCustomerId(),
            1,  // 订单数+1
            message.getOrderAmount(),  // 累计金额
            message.getCreatedAt()  // 最后下单时间
        );

        // 清除客户缓存
        evictCustomerCache(message.getCustomerId());
    }
}
```

### 6.3 收款完成消息处理

**消息格式**：

```json
{
  "paymentId": 2222222222222222222,
  "paymentNo": "PAY202603280001",
  "customerId": 1234567890123456789,
  "orderId": 1111111111111111111,
  "orderNo": "SO202603280001",
  "paymentAmount": 3000.00,
  "createdAt": "2026-03-28T16:00:00Z"
}
```

**处理逻辑**：

```java
@Override
public void onMessage(PaymentCompletedMessage message) {
    // 1. 释放信用额度（收款金额对应的订单占用额度）
    creditService.releaseCredit(
        message.getCustomerId(),
        message.getPaymentAmount(),
        message.getOrderId(),
        message.getOrderNo(),
        "收款释放额度"
    );

    // 2. 更新客户收款统计
    customerMapper.updatePaymentStats(
        message.getCustomerId(),
        message.getPaymentAmount(),
        message.getCreatedAt()
    );

    // 3. 清除客户缓存
    evictCustomerCache(message.getCustomerId());
}
```

---

## 7. 跨服务调用

### 7.1 调用其他服务

| 服务 | 接口 | 用途 |
|------|------|------|
| system-svc | `GET /system/internal/users/{id}` | 查询销售员信息 |
| basics-svc | `GET /basics/internal/organizations/{id}` | 查询销售员所属部门 |

### 7.2 被其他服务调用

| 服务 | 接口 | 用途 |
|------|------|------|
| order-svc | 客户查询、信用额度扣减/释放 | 下单时校验客户和额度 |
| finance-svc | 客户查询 | 应收账款管理 |
| marketing-svc | 客户分类查询 | 促销定向推送 |

---

## 8. 异常处理

### 8.1 业务异常定义

```java
public enum CrmErrorCode {

    // 客户相关 250101-250105
    CUSTOMER_CODE_EXISTS(250101, "客户编码已存在"),
    CUSTOMER_NOT_FOUND(250102, "客户不存在"),
    CUSTOMER_STATUS_INVALID(250103, "客户状态不允许操作"),
    CREDIT_INSUFFICIENT(250104, "信用额度不足"),
    CUSTOMER_HAS_ORDERS(250105, "客户存在关联订单，无法删除"),

    // 联系人相关 250201-250202
    CONTACT_NOT_FOUND(250201, "联系人不存在"),
    CONTACT_IS_DEFAULT(250202, "默认联系人不能删除"),

    // 拜访相关 250301
    VISIT_NOT_FOUND(250301, "拜访记录不存在"),

    // 投诉相关 250401-250403
    COMPLAINT_NOT_FOUND(250401, "投诉建议不存在"),
    COMPLAINT_STATUS_INVALID(250402, "投诉状态不允许操作"),
    COMPLAINT_HANDLER_ASSIGNED(250403, "投诉已分配处理人");

    private final int code;
    private final String message;
}
```

### 8.2 全局异常处理

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        return Result.fail(100002, "参数校验失败: " + message);
    }
}
```

---

## 9. 数据统计

### 9.1 客户消费统计

**统计字段**（存储在 crm_customer 表）：

| 字段 | 说明 | 更新时机 |
|------|------|----------|
| total_order_count | 累计订单数 | 订单创建 |
| total_order_amount | 累计订单金额 | 订单创建 |
| total_paid_amount | 累计已付金额 | 收款完成 |
| last_order_time | 最后下单时间 | 订单创建 |
| last_payment_time | 最后收款时间 | 收款完成 |

### 9.2 拜访统计分析

**统计维度**：

- 按销售员统计：各销售员的拜访次数、拜访客户数
- 按客户统计：各客户的被拜访次数
- 按时间统计：日/周/月拜访次数趋势

---

## 10. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [数据模型设计](./data-model.md)
- [API接口规范](./api-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
