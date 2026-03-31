# basics-svc 业务逻辑设计

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统基础资料模块

---

## 1. 业务概述

basics-svc 作为ERP系统的基础资料服务，承担着主数据管理的核心职责。主要业务包括：

- 组织架构的树形维护
- 商品与SKU的管理
- 供应商分级管理
- 仓库与车辆档案管理

---

## 2. 核心业务流程

### 2.1 商品创建流程

```mermaid
flowchart TD
    A[用户提交商品创建] --> B{校验商品编码}
    B -->|编码已存在| C[返回错误: 商品编码已存在]
    B -->|编码唯一| D{校验分类ID}
    D -->|分类不存在| E[返回错误: 商品分类不存在]
    D -->|分类存在| F[创建商品记录]
    F --> G[创建默认SKU]
    G --> H[缓存商品信息]
    H --> I[返回商品ID]
```

**业务规则**：

1. **编码唯一性校验**：商品编码全局唯一，不可重复
2. **分类存在性校验**：若指定分类ID，需验证分类是否存在
3. **默认SKU创建**：创建商品时自动创建一个默认SKU
   - SKU编码：`{商品编码}-default`
   - SKU名称：与商品名称相同
   - 单位：与商品基本单位相同
   - 价格：使用商品默认价格
   - 标记为默认SKU（is_default=1）
4. **状态初始化**：商品创建后默认为上架状态（status=1）

**代码示例**：

```java
@Service
public class ProductServiceImpl implements IProductService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long createProduct(ProductCreateDTO dto) {
        // 1. 校验商品编码唯一性
        if (productMapper.existsByCode(dto.getProductCode())) {
            throw new BusinessException(200101, "商品编码已存在");
        }
        
        // 2. 校验分类存在性
        if (dto.getCategoryId() != null) {
            CategoryEntity category = categoryMapper.selectById(dto.getCategoryId());
            if (category == null) {
                throw new BusinessException(200103, "商品分类不存在");
            }
        }
        
        // 3. 创建商品
        ProductEntity product = new ProductEntity();
        BeanUtils.copyProperties(dto, product);
        product.setStatus(1); // 默认上架
        productMapper.insert(product);
        
        // 4. 创建默认SKU
        ProductSkuEntity defaultSku = new ProductSkuEntity();
        defaultSku.setSkuCode(product.getProductCode() + "-default");
        defaultSku.setSkuName(product.getProductName());
        defaultSku.setProductId(product.getId());
        defaultSku.setProductCode(product.getProductCode());
        defaultSku.setProductName(product.getProductName());
        defaultSku.setUnit(product.getBaseUnit());
        defaultSku.setSalePrice(product.getDefaultPrice());
        defaultSku.setCostPrice(product.getCostPrice());
        defaultSku.setIsDefault(1); // 默认SKU
        defaultSku.setStatus(1);
        skuMapper.insert(defaultSku);
        
        // 5. 缓存商品信息
        cacheProduct(product);
        
        return product.getId();
    }
}
```

---

### 2.2 SKU创建流程

```mermaid
flowchart TD
    A[用户提交SKU创建] --> B{校验SKU编码}
    B -->|编码已存在| C[返回错误: SKU编码已存在]
    B -->|编码唯一| D{校验条形码}
    D -->|条形码已存在| E[返回错误: 条形码已存在]
    D -->|条形码唯一或为空| F{校验商品ID}
    F -->|商品不存在| G[返回错误: 商品不存在]
    F -->|商品存在| H{是否设为默认SKU}
    H -->|是| I[取消原默认SKU标记]
    I --> J[创建SKU记录]
    H -->|否| J
    J --> K[返回SKU ID]
```

**业务规则**：

1. **编码唯一性校验**：SKU编码全局唯一
2. **条形码唯一性校验**：若填写条形码，需确保唯一
3. **商品存在性校验**：SKU必须关联有效的商品
4. **默认SKU处理**：
   - 若设置is_default=1，需取消该商品的原默认SKU
   - 一个商品只能有一个默认SKU
5. **信息同步**：创建SKU时同步冗余商品编码、商品名称

---

### 2.3 树形结构维护流程

```mermaid
flowchart TD
    A[用户提交组织/分类创建] --> B{是否指定父节点}
    B -->|未指定| C[作为根节点创建]
    B -->|指定父节点| D{校验父节点存在}
    D -->|不存在| E[返回错误: 父节点不存在]
    D -->|存在| F{校验层级深度}
    F -->|超过最大层级| G[返回错误: 超过最大层级]
    F -->|层级有效| H[计算parentPath和level]
    H --> I[创建节点]
    C --> I
```

**组织架构规则**：

- 支持无限层级
- 使用 `parent_id` + `parent_path` + `level` 实现快速查询
- `parent_path` 格式：`/父ID/祖ID/...`，根节点为 `/`

**商品分类规则**：

- 最多支持3级
- 超过3级时返回错误

**代码示例**：

```java
@Service
public class OrganizationServiceImpl implements IOrganizationService {

    @Override
    public Long createOrganization(OrganizationCreateDTO dto) {
        // 计算层级信息
        String parentPath = "/";
        Integer level = 1;
        
        if (dto.getParentId() != null) {
            OrganizationEntity parent = organizationMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException(200002, "父组织不存在");
            }
            parentPath = parent.getParentPath() + parent.getId() + "/";
            level = parent.getLevel() + 1;
        }
        
        // 创建组织
        OrganizationEntity org = new OrganizationEntity();
        BeanUtils.copyProperties(dto, org);
        org.setParentPath(parentPath);
        org.setLevel(level);
        organizationMapper.insert(org);
        
        return org.getId();
    }
}

@Service
public class CategoryServiceImpl implements ICategoryService {

    @Override
    public Long createCategory(CategoryCreateDTO dto) {
        // 计算层级信息
        String parentPath = "/";
        Integer level = 1;
        
        if (dto.getParentId() != null) {
            CategoryEntity parent = categoryMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException(200103, "父分类不存在");
            }
            // 商品分类最多3级
            if (parent.getLevel() >= 3) {
                throw new BusinessException(200104, "分类层级不能超过3级");
            }
            parentPath = parent.getParentPath() + parent.getId() + "/";
            level = parent.getLevel() + 1;
        }
        
        // 创建分类
        CategoryEntity category = new CategoryEntity();
        BeanUtils.copyProperties(dto, category);
        category.setParentPath(parentPath);
        category.setLevel(level);
        categoryMapper.insert(category);
        
        return category.getId();
    }
}
```

---

### 2.4 供应商等级更新流程

```mermaid
flowchart TD
    A[用户更新供应商等级] --> B{校验等级变更}
    B -->|等级无效| C[返回错误: 等级值无效]
    B -->|等级有效| D[更新供应商等级]
    D --> E{是否更新账期}
    E -->|是| F[根据等级设置默认账期]
    E -->|否| G[保留原账期]
    F --> H[返回成功]
    G --> H
```

**供应商分级规则**：

| 等级 | 名称 | 标准 | 默认账期 | 信用额度建议 |
|------|------|------|----------|--------------|
| 1 | 战略供应商 | 年采购额>100万，合作>2年 | 60天 | >100万 |
| 2 | 重点供应商 | 年采购额>50万，合作>1年 | 30天 | 50-100万 |
| 3 | 普通供应商 | 其他 | 15天 | <50万 |

**代码示例**：

```java
@Service
public class SupplierServiceImpl implements ISupplierService {

    private static final Map<Integer, Integer> DEFAULT_PAYMENT_DAYS = Map.of(
        1, 60,  // 战略供应商
        2, 30,  // 重点供应商
        3, 15   // 普通供应商
    );

    @Override
    public void updateSupplierLevel(Long id, Integer level) {
        SupplierEntity supplier = supplierMapper.selectById(id);
        if (supplier == null) {
            throw new BusinessException(200302, "供应商不存在");
        }
        
        if (level < 1 || level > 3) {
            throw new BusinessException(200303, "等级值无效");
        }
        
        supplier.setSupplierLevel(level);
        // 可选：根据等级设置默认账期
        // supplier.setPaymentDays(DEFAULT_PAYMENT_DAYS.get(level));
        
        supplierMapper.updateById(supplier);
    }
}
```

---

## 3. 状态机设计

### 3.1 商品状态机

```
┌─────────┐                      ┌─────────┐
│  上架   │ ──── 下架操作 ────▶  │  下架   │
│ (status=1)│                      │ (status=0)│
└─────────┘ ◀──── 上架操作 ────  └─────────┘
     │                                   │
     │ 删除                              │ 删除
     ▼                                   ▼
┌─────────┐                      ┌─────────┐
│ 已删除   │                      │ 已删除   │
│(is_deleted=1)│                  │(is_deleted=1)│
└─────────┘                      └─────────┘
```

**状态转换规则**：

| 当前状态 | 操作 | 目标状态 | 备注 |
|----------|------|----------|------|
| 上架 | 下架 | 下架 | 商品不可销售 |
| 下架 | 上架 | 上架 | 商品可销售 |
| 上架/下架 | 删除 | 已删除 | 软删除，同步删除SKU |

### 3.2 供应商状态机

```
┌─────────┐                      ┌─────────┐
│ 合作中  │ ──── 停用操作 ────▶  │ 已停用  │
│ (status=1)│                      │ (status=0)│
└─────────┘ ◀──── 启用操作 ────  └─────────┘
```

**状态转换规则**：

| 当前状态 | 操作 | 目标状态 | 备注 |
|----------|------|----------|------|
| 合作中 | 停用 | 已停用 | 不可创建采购订单 |
| 已停用 | 启用 | 合作中 | 恢复合作 |

### 3.3 仓库/车辆状态机

```
┌─────────┐                      ┌─────────┐
│  启用   │ ──── 禁用操作 ────▶  │  禁用   │
│ (status=1)│                      │ (status=0)│
└─────────┘ ◀──── 启用操作 ────  └─────────┘
```

---

## 4. 业务规则

### 4.1 编码规则

| 实体 | 编码规则 | 示例 | 说明 |
|------|----------|------|------|
| 组织 | ORG + 3位数字 | ORG001 | 手工输入，唯一校验 |
| 分类 | CAT + 3位数字 | CAT001 | 手工输入，唯一校验 |
| 商品 | P + 3位数字 | P001 | 手工输入，唯一校验 |
| SKU | {商品编码}-{规格简称} | P001-500ml | 手工输入，唯一校验 |
| 供应商 | SUP + 3位数字 | SUP001 | 手工输入，唯一校验 |
| 仓库 | WH + 3位数字 | WH001 | 手工输入，唯一校验 |
| 车辆 | V + 3位数字 | V001 | 手工输入，唯一校验 |

### 4.2 条形码规则

- 格式：可手工录入或系统自动生成
- 自动生成规则：`SKU` + 8位数字，如 `SKU00000001`
- 唯一性校验：全局唯一

**代码示例**：

```java
@Component
public class BarcodeGenerator {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String KEY_PREFIX = "erp:basics:barcode:seq";
    
    public String generateBarcode() {
        Long seq = redisTemplate.opsForValue().increment(KEY_PREFIX);
        return String.format("SKU%08d", seq);
    }
}
```

### 4.3 删除规则

| 实体 | 删除条件 | 关联检查 |
|------|----------|----------|
| 组织 | 无子组织、无关联用户 | 子组织、sys_user.org_id |
| 分类 | 无关联商品 | mst_product.category_id |
| 商品 | 无限制（软删除SKU） | 无 |
| SKU | 非默认SKU | is_default=1 |
| 供应商 | 无采购订单关联 | ord_purchase_order.supplier_id |
| 仓库 | 无库存、无关联车辆 | wms_inventory, mst_vehicle.warehouse_id |
| 车辆 | 无配送任务关联 | wms_delivery.vehicle_id |

### 4.4 数据校验规则

| 字段 | 校验规则 |
|------|----------|
| 编码 | 1-50字符，字母数字下划线 |
| 名称 | 1-200字符 |
| 手机号 | 11位数字 |
| 邮箱 | 邮箱格式 |
| 金额 | 非负数，最多4位小数 |
| 账期 | 正整数 |

---

## 5. 缓存策略

### 5.1 缓存设计

| Key格式 | 数据类型 | 过期时间 | 说明 |
|---------|----------|----------|------|
| `erp:basics:product:{id}` | String(JSON) | 30分钟 | 商品详情缓存 |
| `erp:basics:sku:{id}` | String(JSON) | 30分钟 | SKU详情缓存 |
| `erp:basics:category:tree` | String(JSON) | 1小时 | 分类树缓存 |
| `erp:basics:organization:tree` | String(JSON) | 1小时 | 组织树缓存 |
| `erp:basics:warehouse:{id}` | String(JSON) | 30分钟 | 仓库详情缓存 |
| `erp:basics:supplier:{id}` | String(JSON) | 30分钟 | 供应商详情缓存 |

### 5.2 缓存更新策略

**Cache-Aside Pattern**：

1. **读操作**：
   - 先查缓存
   - 缓存命中则直接返回
   - 缓存未命中则查数据库，然后写入缓存

2. **写操作**：
   - 先更新数据库
   - 然后删除缓存

**代码示例**：

```java
@Service
public class ProductCacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ProductMapper productMapper;
    
    private static final String KEY_PREFIX = "erp:basics:product:";
    private static final long EXPIRE_MINUTES = 30;

    public ProductEntity getProductById(Long id) {
        String key = KEY_PREFIX + id;
        
        // 1. 查缓存
        ProductEntity cached = (ProductEntity) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }
        
        // 2. 查数据库
        ProductEntity product = productMapper.selectById(id);
        if (product == null) {
            return null;
        }
        
        // 3. 写缓存
        redisTemplate.opsForValue().set(key, product, EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        return product;
    }
    
    public void evictCache(Long id) {
        String key = KEY_PREFIX + id;
        redisTemplate.delete(key);
    }
}
```

### 5.3 缓存预热

**系统启动时预加载**：

- 组织树缓存
- 分类树缓存
- 常用商品信息

```java
@Component
public class CacheWarmupRunner implements ApplicationRunner {

    @Autowired
    private IOrganizationService organizationService;
    
    @Autowired
    private ICategoryService categoryService;

    @Override
    public void run(ApplicationArguments args) {
        // 预热组织树
        organizationService.getOrganizationTree();
        
        // 预热分类树
        categoryService.getCategoryTree();
        
        log.info("缓存预热完成");
    }
}
```

---

## 6. 数据同步

### 6.1 冗余字段同步

**场景**：商品表冗余分类名称，SKU表冗余商品编码、商品名称

**同步时机**：

1. 创建时：从关联表获取并写入
2. 更新关联实体时：同步更新所有冗余字段

**代码示例**：

```java
@Service
public class ProductServiceImpl implements IProductService {

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateProduct(Long id, ProductUpdateDTO dto) {
        ProductEntity product = productMapper.selectById(id);
        
        // 更新商品信息
        if (dto.getCategoryId() != null) {
            CategoryEntity category = categoryMapper.selectById(dto.getCategoryId());
            if (category != null) {
                product.setCategoryId(category.getId());
                product.setCategoryName(category.getCategoryName()); // 冗余字段同步
            }
        }
        
        // ... 其他字段更新
        
        productMapper.updateById(product);
        
        // 同步更新关联SKU的冗余字段
        if (dto.getProductName() != null || dto.getProductCode() != null) {
            skuMapper.updateProductName(id, product.getProductCode(), product.getProductName());
        }
    }
}
```

---

## 7. 批量操作

### 7.1 商品导入

**流程**：

1. 解析Excel文件
2. 校验数据格式
3. 校验业务规则（编码唯一性、分类存在性）
4. 批量插入数据库
5. 返回导入结果（成功数、失败数、错误详情）

**Excel模板字段**：

| 列名 | 必填 | 说明 |
|------|------|------|
| 商品编码 | 是 | 唯一 |
| 商品名称 | 是 | |
| 分类编码 | 否 | 需存在 |
| 品牌 | 否 | |
| 产地 | 否 | |
| 基本单位 | 是 | |
| 默认价格 | 是 | |
| 成本价 | 否 | |

### 7.2 批量价格更新

**规则**：

- 支持批量更新SKU的销售价格和成本价
- 更新后清除相关SKU缓存
- 记录操作日志

---

## 8. 异常处理

### 8.1 业务异常定义

```java
public enum BasicsErrorCode {
    
    // 组织相关 200001-200003
    ORG_CODE_EXISTS(200001, "组织编码已存在"),
    ORG_NOT_FOUND(200002, "组织不存在"),
    ORG_HAS_CHILDREN(200003, "组织存在子节点，无法删除"),
    
    // 商品相关 200101-200104
    PRODUCT_CODE_EXISTS(200101, "商品编码已存在"),
    PRODUCT_NOT_FOUND(200102, "商品不存在"),
    CATEGORY_NOT_FOUND(200103, "商品分类不存在"),
    PRODUCT_HAS_SKU(200104, "商品存在SKU，无法删除"),
    
    // SKU相关 200201-200203
    SKU_CODE_EXISTS(200201, "SKU编码已存在"),
    SKU_NOT_FOUND(200202, "SKU不存在"),
    BARCODE_EXISTS(200203, "条形码已存在"),
    
    // 供应商相关 200301-200302
    SUPPLIER_CODE_EXISTS(200301, "供应商编码已存在"),
    SUPPLIER_NOT_FOUND(200302, "供应商不存在"),
    
    // 仓库相关 200401-200402
    WAREHOUSE_CODE_EXISTS(200401, "仓库编码已存在"),
    WAREHOUSE_NOT_FOUND(200402, "仓库不存在"),
    
    // 车辆相关 200501-200503
    VEHICLE_CODE_EXISTS(200501, "车辆编码已存在"),
    VEHICLE_NOT_FOUND(200502, "车辆不存在"),
    PLATE_NUMBER_EXISTS(200503, "车牌号已存在");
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

## 9. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [数据模型设计](./data-model.md)
- [API接口规范](./api-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
