# basics-svc 服务间调用接口

> **文档版本**：V1.0
> **编制日期**：2026-03-30
> **适用范围**：快消品供应链ERP系统基础资料模块

---

## 1. 服务调用关系

### 1.1 basics-svc 提供的接口

basics-svc 作为基础资料服务，为其他服务提供主数据查询能力。

```
┌─────────────────────────────────────────────────────────────────┐
│                        basics-svc                                │
│                                                                  │
│  提供的 Feign Client 接口：                                      │
│  ├── OrganizationClient      组织信息查询                        │
│  ├── ProductClient           商品信息查询                        │
│  ├── SkuClient               SKU信息查询                         │
│  ├── SupplierClient          供应商信息查询                      │
│  ├── WarehouseClient         仓库信息查询                        │
│  └── VehicleClient           车辆信息查询                        │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
        │
        │ 被调用方
        ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│  system-svc   │  │   order-svc   │  │    wms-svc    │
│  组织架构查询  │  │ 商品/供应商   │  │ 商品/仓库/车辆 │
└───────────────┘  └───────────────┘  └───────────────┘
        │                  │                  │
        ▼                  ▼                  ▼
┌───────────────┐  ┌───────────────┐  ┌───────────────┐
│   crm-svc     │  │ finance-svc   │  │ marketing-svc │
│  商品查询     │  │ 供应商查询    │  │   商品查询    │
└───────────────┘  └───────────────┘  └───────────────┘
```

### 1.2 basics-svc 调用的接口

basics-svc 需要调用 system-svc 获取用户信息。

| 接口 | 提供方 | 用途 |
|------|--------|------|
| /system/internal/users/{id} | system-svc | 查询用户信息（仓库管理员） |

---

## 2. Feign Client 接口定义

### 2.1 OrganizationClient

**组织信息查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.OrganizationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 组织信息 Feign Client
 */
@FeignClient(name = "basics-svc", contextId = "organizationClient")
public interface OrganizationClient {

    /**
     * 根据ID查询组织信息
     *
     * @param id 组织ID
     * @return 组织信息
     */
    @GetMapping("/basics/internal/organizations/{id}")
    Result<OrganizationDTO> getOrganizationById(@PathVariable("id") Long id);

    /**
     * 查询组织树
     *
     * @return 组织树列表
     */
    @GetMapping("/basics/internal/organizations/tree")
    Result<List<OrganizationDTO>> getOrganizationTree();
}
```

---

### 2.2 ProductClient

**商品信息查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.ProductDTO;
import com.fmc.erp.common.dto.basics.SkuDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 商品信息 Feign Client
 */
@FeignClient(name = "basics-svc", contextId = "productClient")
public interface ProductClient {

    /**
     * 根据ID查询商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/basics/internal/products/{id}")
    Result<ProductDTO> getProductById(@PathVariable("id") Long id);

    /**
     * 批量查询商品信息
     *
     * @param ids 商品ID列表
     * @return 商品信息列表
     */
    @PostMapping("/basics/internal/products/batch")
    Result<List<ProductDTO>> getProductsByIds(@RequestBody List<Long> ids);

    /**
     * 查询商品的SKU列表
     *
     * @param id 商品ID
     * @return SKU列表
     */
    @GetMapping("/basics/internal/products/{id}/skus")
    Result<List<SkuDTO>> getSkuListByProductId(@PathVariable("id") Long id);
}
```

---

### 2.3 SkuClient

**SKU信息查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.SkuDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * SKU信息 Feign Client
 */
@FeignClient(name = "basics-svc", contextId = "skuClient")
public interface SkuClient {

    /**
     * 根据ID查询SKU信息
     *
     * @param id SKU ID
     * @return SKU信息
     */
    @GetMapping("/basics/internal/skus/{id}")
    Result<SkuDTO> getSkuById(@PathVariable("id") Long id);

    /**
     * 批量查询SKU信息
     *
     * @param ids SKU ID列表
     * @return SKU信息列表
     */
    @PostMapping("/basics/internal/skus/batch")
    Result<List<SkuDTO>> getSkuByIds(@RequestBody List<Long> ids);
}
```

---

### 2.4 SupplierClient

**供应商信息查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.SupplierDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 供应商信息 Feign Client
 */
@FeignClient(name = "basics-svc", contextId = "supplierClient")
public interface SupplierClient {

    /**
     * 根据ID查询供应商信息
     *
     * @param id 供应商ID
     * @return 供应商信息
     */
    @GetMapping("/basics/internal/suppliers/{id}")
    Result<SupplierDTO> getSupplierById(@PathVariable("id") Long id);
}
```

---

### 2.5 WarehouseClient

**仓库信息查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.WarehouseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 仓库信息 Feign Client
 */
@FeignClient(name = "basics-svc", contextId = "warehouseClient")
public interface WarehouseClient {

    /**
     * 根据ID查询仓库信息
     *
     * @param id 仓库ID
     * @return 仓库信息
     */
    @GetMapping("/basics/internal/warehouses/{id}")
    Result<WarehouseDTO> getWarehouseById(@PathVariable("id") Long id);

    /**
     * 批量查询仓库信息
     *
     * @param ids 仓库ID列表
     * @return 仓库信息列表
     */
    @PostMapping("/basics/internal/warehouses/batch")
    Result<List<WarehouseDTO>> getWarehouseByIds(@RequestBody List<Long> ids);
}
```

---

### 2.6 VehicleClient

**车辆信息查询客户端**

```java
package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.VehicleDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 车辆信息 Feign Client
 */
@FeignClient(name = "basics-svc", contextId = "vehicleClient")
public interface VehicleClient {

    /**
     * 根据ID查询车辆信息
     *
     * @param id 车辆ID
     * @return 车辆信息
     */
    @GetMapping("/basics/internal/vehicles/{id}")
    Result<VehicleDTO> getVehicleById(@PathVariable("id") Long id);
}
```

---

## 3. DTO 数据传输对象

### 3.1 OrganizationDTO

**组织信息传输对象**

```java
package com.fmc.erp.common.dto.basics;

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

    /** 组织编码 */
    private String orgCode;

    /** 组织名称 */
    private String orgName;

    /** 组织类型：1-公司 2-部门 3-小组 */
    private Integer orgType;

    /** 父组织ID */
    private Long parentId;

    /** 父级路径 */
    private String parentPath;

    /** 层级深度 */
    private Integer level;

    /** 负责人姓名 */
    private String leaderName;

    /** 联系电话 */
    private String phone;

    /** 状态：1-启用 0-禁用 */
    private Integer status;

    /** 子组织列表 */
    private java.util.List<OrganizationDTO> children;
}
```

---

### 3.2 ProductDTO

**商品信息传输对象**

```java
package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品信息DTO
 */
@Data
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long id;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 分类ID */
    private Long categoryId;

    /** 分类名称 */
    private String categoryName;

    /** 品牌 */
    private String brand;

    /** 产地 */
    private String origin;

    /** 基本单位 */
    private String baseUnit;

    /** 默认销售价格 */
    private BigDecimal defaultPrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 商品图片URL */
    private String imageUrl;

    /** 状态：1-上架 0-下架 */
    private Integer status;
}
```

---

### 3.3 SkuDTO

**SKU信息传输对象**

```java
package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * SKU信息DTO
 */
@Data
public class SkuDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** SKU ID */
    private Long id;

    /** SKU编码 */
    private String skuCode;

    /** SKU名称 */
    private String skuName;

    /** 商品ID */
    private Long productId;

    /** 商品编码 */
    private String productCode;

    /** 商品名称 */
    private String productName;

    /** 规格描述 */
    private String spec;

    /** 条形码 */
    private String barcode;

    /** 单位 */
    private String unit;

    /** 销售价格 */
    private BigDecimal salePrice;

    /** 成本价 */
    private BigDecimal costPrice;

    /** 是否默认SKU */
    private Integer isDefault;

    /** 状态：1-启用 0-禁用 */
    private Integer status;
}
```

---

### 3.4 SupplierDTO

**供应商信息传输对象**

```java
package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 供应商信息DTO
 */
@Data
public class SupplierDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 供应商ID */
    private Long id;

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 供应商等级：1-战略 2-重点 3-普通 */
    private Integer supplierLevel;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 地址 */
    private String address;

    /** 账期（天） */
    private Integer paymentDays;

    /** 信用额度 */
    private BigDecimal creditLimit;

    /** 状态：1-合作中 0-已停用 */
    private Integer status;
}
```

---

### 3.5 WarehouseDTO

**仓库信息传输对象**

```java
package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仓库信息DTO
 */
@Data
public class WarehouseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 仓库ID */
    private Long id;

    /** 仓库编码 */
    private String warehouseCode;

    /** 仓库名称 */
    private String warehouseName;

    /** 仓库类型：1-常温仓 2-冷藏仓 3-冷冻仓 */
    private Integer warehouseType;

    /** 地址 */
    private String address;

    /** 省份 */
    private String province;

    /** 城市 */
    private String city;

    /** 区县 */
    private String district;

    /** 管理员ID */
    private Long managerId;

    /** 管理员姓名 */
    private String managerName;

    /** 管理员电话 */
    private String managerPhone;

    /** 库容量 */
    private Integer capacity;

    /** 面积 */
    private BigDecimal area;

    /** 状态：1-启用 0-禁用 */
    private Integer status;
}
```

---

### 3.6 VehicleDTO

**车辆信息传输对象**

```java
package com.fmc.erp.common.dto.basics;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 车辆信息DTO
 */
@Data
public class VehicleDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 车辆ID */
    private Long id;

    /** 车辆编码 */
    private String vehicleCode;

    /** 车牌号 */
    private String plateNumber;

    /** 车辆类型：1-厢式货车 2-面包车 3-冷链车 */
    private Integer vehicleType;

    /** 司机姓名 */
    private String driverName;

    /** 司机电话 */
    private String driverPhone;

    /** 载重（吨） */
    private BigDecimal loadCapacity;

    /** 容积（立方米） */
    private BigDecimal volumeCapacity;

    /** 所属仓库ID */
    private Long warehouseId;

    /** 所属仓库名称 */
    private String warehouseName;

    /** 状态：1-可用 0-停用 */
    private Integer status;
}
```

---

## 4. 内部接口实现

### 4.1 InternalController

**内部接口控制器**

```java
package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.service.*;
import com.fmc.erp.common.client.*;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 内部接口控制器（供其他服务调用）
 */
@RestController
@RequestMapping("/basics/internal")
public class InternalController implements 
        OrganizationClient, ProductClient, SkuClient, 
        SupplierClient, WarehouseClient, VehicleClient {

    @Autowired
    private IOrganizationService organizationService;

    @Autowired
    private IProductService productService;

    @Autowired
    private ISkuService skuService;

    @Autowired
    private ISupplierService supplierService;

    @Autowired
    private IWarehouseService warehouseService;

    @Autowired
    private IVehicleService vehicleService;

    // ==================== 组织接口 ====================

    @Override
    @GetMapping("/organizations/{id}")
    public Result<OrganizationDTO> getOrganizationById(@PathVariable Long id) {
        OrganizationDTO dto = organizationService.getOrganizationDTOById(id);
        return Result.success(dto);
    }

    @Override
    @GetMapping("/organizations/tree")
    public Result<List<OrganizationDTO>> getOrganizationTree() {
        List<OrganizationDTO> tree = organizationService.getOrganizationTree();
        return Result.success(tree);
    }

    // ==================== 商品接口 ====================

    @Override
    @GetMapping("/products/{id}")
    public Result<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO dto = productService.getProductDTOById(id);
        return Result.success(dto);
    }

    @Override
    @PostMapping("/products/batch")
    public Result<List<ProductDTO>> getProductsByIds(@RequestBody List<Long> ids) {
        List<ProductDTO> list = productService.getProductDTOByIds(ids);
        return Result.success(list);
    }

    @Override
    @GetMapping("/products/{id}/skus")
    public Result<List<SkuDTO>> getSkuListByProductId(@PathVariable Long id) {
        List<SkuDTO> list = skuService.getSkuDTOListByProductId(id);
        return Result.success(list);
    }

    // ==================== SKU接口 ====================

    @Override
    @GetMapping("/skus/{id}")
    public Result<SkuDTO> getSkuById(@PathVariable Long id) {
        SkuDTO dto = skuService.getSkuDTOById(id);
        return Result.success(dto);
    }

    @Override
    @PostMapping("/skus/batch")
    public Result<List<SkuDTO>> getSkuByIds(@RequestBody List<Long> ids) {
        List<SkuDTO> list = skuService.getSkuDTOByIds(ids);
        return Result.success(list);
    }

    // ==================== 供应商接口 ====================

    @Override
    @GetMapping("/suppliers/{id}")
    public Result<SupplierDTO> getSupplierById(@PathVariable Long id) {
        SupplierDTO dto = supplierService.getSupplierDTOById(id);
        return Result.success(dto);
    }

    // ==================== 仓库接口 ====================

    @Override
    @GetMapping("/warehouses/{id}")
    public Result<WarehouseDTO> getWarehouseById(@PathVariable Long id) {
        WarehouseDTO dto = warehouseService.getWarehouseDTOById(id);
        return Result.success(dto);
    }

    @Override
    @PostMapping("/warehouses/batch")
    public Result<List<WarehouseDTO>> getWarehouseByIds(@RequestBody List<Long> ids) {
        List<WarehouseDTO> list = warehouseService.getWarehouseDTOByIds(ids);
        return Result.success(list);
    }

    // ==================== 车辆接口 ====================

    @Override
    @GetMapping("/vehicles/{id}")
    public Result<VehicleDTO> getVehicleById(@PathVariable Long id) {
        VehicleDTO dto = vehicleService.getVehicleDTOById(id);
        return Result.success(dto);
    }
}
```

---

## 5. 服务间调用示例

### 5.1 order-svc 调用示例

**订单服务查询商品信息**

```java
@Service
public class OrderItemServiceImpl implements IOrderItemService {

    @Autowired
    private ProductClient productClient;

    @Autowired
    private SkuClient skuClient;

    @Autowired
    private SupplierClient supplierClient;

    /**
     * 创建订单明细时，获取商品和SKU信息
     */
    public void validateOrderItem(OrderItemCreateDTO item) {
        // 查询SKU信息
        Result<SkuDTO> skuResult = skuClient.getSkuById(item.getSkuId());
        if (skuResult.getData() == null) {
            throw new BusinessException("SKU不存在");
        }
        
        SkuDTO sku = skuResult.getData();
        
        // 校验SKU状态
        if (sku.getStatus() != 1) {
            throw new BusinessException("SKU已禁用");
        }
        
        // 校验商品状态
        Result<ProductDTO> productResult = productClient.getProductById(sku.getProductId());
        if (productResult.getData() == null || productResult.getData().getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        
        // 设置订单明细信息
        item.setSkuCode(sku.getSkuCode());
        item.setSkuName(sku.getSkuName());
        item.setProductId(sku.getProductId());
        item.setProductCode(sku.getProductCode());
        item.setProductName(sku.getProductName());
        item.setUnit(sku.getUnit());
        item.setPrice(sku.getSalePrice());
    }
}
```

### 5.2 wms-svc 调用示例

**仓储服务查询仓库和商品信息**

```java
@Service
public class InventoryServiceImpl implements IInventoryService {

    @Autowired
    private WarehouseClient warehouseClient;

    @Autowired
    private ProductClient productClient;

    @Autowired
    private SkuClient skuClient;

    /**
     * 初始化库存时，校验仓库和SKU
     */
    public void initInventory(Long warehouseId, Long skuId, Integer quantity) {
        // 校验仓库
        Result<WarehouseDTO> warehouseResult = warehouseClient.getWarehouseById(warehouseId);
        if (warehouseResult.getData() == null) {
            throw new BusinessException("仓库不存在");
        }
        
        WarehouseDTO warehouse = warehouseResult.getData();
        if (warehouse.getStatus() != 1) {
            throw new BusinessException("仓库已禁用");
        }
        
        // 校验SKU
        Result<SkuDTO> skuResult = skuClient.getSkuById(skuId);
        if (skuResult.getData() == null) {
            throw new BusinessException("SKU不存在");
        }
        
        // 初始化库存记录
        // ...
    }
}
```

### 5.3 finance-svc 调用示例

**财务服务查询供应商信息**

```java
@Service
public class PayableServiceImpl implements IPayableService {

    @Autowired
    private SupplierClient supplierClient;

    /**
     * 创建应付账款时，获取供应商账期信息
     */
    public void createPayable(Long supplierId, BigDecimal amount) {
        // 查询供应商信息
        Result<SupplierDTO> supplierResult = supplierClient.getSupplierById(supplierId);
        if (supplierResult.getData() == null) {
            throw new BusinessException("供应商不存在");
        }
        
        SupplierDTO supplier = supplierResult.getData();
        
        // 计算应付日期
        LocalDate payableDate = LocalDate.now().plusDays(supplier.getPaymentDays());
        
        // 创建应付账款
        // ...
    }
}
```

---

## 6. 接口对照表

### 6.1 basics-svc 提供的接口

| 接口路径 | HTTP方法 | 说明 | 调用方 |
|----------|----------|------|--------|
| /basics/internal/organizations/{id} | GET | 查询组织信息 | system, order, crm |
| /basics/internal/organizations/tree | GET | 查询组织树 | system |
| /basics/internal/products/{id} | GET | 查询商品信息 | order, wms, marketing, report |
| /basics/internal/products/batch | POST | 批量查询商品 | order, report |
| /basics/internal/products/{id}/skus | GET | 查询商品SKU列表 | order, wms |
| /basics/internal/skus/{id} | GET | 查询SKU信息 | order, wms |
| /basics/internal/skus/batch | POST | 批量查询SKU | order, wms |
| /basics/internal/suppliers/{id} | GET | 查询供应商信息 | order, finance |
| /basics/internal/warehouses/{id} | GET | 查询仓库信息 | order, wms, report |
| /basics/internal/warehouses/batch | POST | 批量查询仓库 | order, report |
| /basics/internal/vehicles/{id} | GET | 查询车辆信息 | wms |

### 6.2 basics-svc 调用的接口

| 接口路径 | HTTP方法 | 提供方 | 说明 |
|----------|----------|--------|------|
| /system/internal/users/{id} | GET | system-svc | 查询用户信息 |

---

## 7. 参考文档

- [架构规范文档](../../../.qoder/rules/erp-architecture-spec.md)
- [服务间接口契约](../00-service-interface-contract.md)
- [API接口规范](./api-spec.md)

---

**文档版本历史**

| 版本 | 日期 | 修改人 | 说明 |
|------|------|--------|------|
| 1.0.0 | 2026-03-30 | Qoder | 初始版本 |
