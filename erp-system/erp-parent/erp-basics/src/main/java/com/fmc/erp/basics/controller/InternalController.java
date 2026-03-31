package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.entity.ProductEntity;
import com.fmc.erp.basics.entity.ProductSkuEntity;
import com.fmc.erp.basics.entity.WarehouseEntity;
import com.fmc.erp.basics.mapper.ProductMapper;
import com.fmc.erp.basics.mapper.ProductSkuMapper;
import com.fmc.erp.basics.mapper.WarehouseMapper;
import com.fmc.erp.basics.service.IOrganizationService;
import com.fmc.erp.basics.service.IProductService;
import com.fmc.erp.basics.service.IProductSkuService;
import com.fmc.erp.basics.service.ISupplierService;
import com.fmc.erp.basics.service.IVehicleService;
import com.fmc.erp.basics.service.IWarehouseService;
import com.fmc.erp.basics.vo.OrganizationTreeVO;
import com.fmc.erp.basics.vo.OrganizationVO;
import com.fmc.erp.basics.vo.ProductDetailVO;
import com.fmc.erp.basics.vo.ProductSkuVO;
import com.fmc.erp.basics.vo.SupplierVO;
import com.fmc.erp.basics.vo.VehicleVO;
import com.fmc.erp.basics.vo.WarehouseDetailVO;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.OrganizationDTO;
import com.fmc.erp.common.dto.basics.ProductDTO;
import com.fmc.erp.common.dto.basics.SkuDTO;
import com.fmc.erp.common.dto.basics.SupplierDTO;
import com.fmc.erp.common.dto.basics.VehicleDTO;
import com.fmc.erp.common.dto.basics.WarehouseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 内部接口控制器（供其他服务调用）
 * <p>
 * 提供基础资料查询接口，供其他微服务通过 Feign Client 调用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/internal")
@RequiredArgsConstructor
public class InternalController {

    private final IOrganizationService organizationService;
    private final IProductService productService;
    private final IProductSkuService productSkuService;
    private final ISupplierService supplierService;
    private final IWarehouseService warehouseService;
    private final IVehicleService vehicleService;

    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final WarehouseMapper warehouseMapper;

    // ==================== 组织接口 ====================

    /**
     * 根据ID查询组织信息
     *
     * @param id 组织ID
     * @return 组织信息
     */
    @GetMapping("/organizations/{id}")
    public Result<OrganizationDTO> getOrganizationById(@PathVariable Long id) {
        log.info("内部接口-查询组织信息，id: {}", id);
        OrganizationVO vo = organizationService.getOrganizationById(id);
        if (vo == null) {
            return Result.success("查询成功", null);
        }
        OrganizationDTO dto = new OrganizationDTO();
        BeanUtils.copyProperties(vo, dto);
        return Result.success("查询成功", dto);
    }

    /**
     * 查询组织树
     *
     * @return 组织树列表
     */
    @GetMapping("/organizations/tree")
    public Result<List<OrganizationDTO>> getOrganizationTree() {
        log.info("内部接口-查询组织树");
        List<OrganizationTreeVO> treeList = organizationService.getOrganizationTree();
        List<OrganizationDTO> dtoList = treeList.stream()
                .map(this::convertToOrganizationDTO)
                .collect(Collectors.toList());
        return Result.success("查询成功", dtoList);
    }

    // ==================== 商品接口 ====================

    /**
     * 根据ID查询商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/products/{id}")
    public Result<ProductDTO> getProductById(@PathVariable Long id) {
        log.info("内部接口-查询商品信息，id: {}", id);
        ProductDetailVO vo = productService.getProductById(id);
        if (vo == null) {
            return Result.success("查询成功", null);
        }
        ProductDTO dto = new ProductDTO();
        BeanUtils.copyProperties(vo, dto);
        return Result.success("查询成功", dto);
    }

    /**
     * 批量查询商品信息
     *
     * @param ids 商品ID列表
     * @return 商品信息列表
     */
    @PostMapping("/products/batch")
    public Result<List<ProductDTO>> getProductsByIds(@RequestBody List<Long> ids) {
        log.info("内部接口-批量查询商品信息，ids: {}", ids);
        if (ids == null || ids.isEmpty()) {
            return Result.success("查询成功", Collections.emptyList());
        }
        List<ProductEntity> entities = productMapper.selectBatchIds(ids);
        List<ProductDTO> dtoList = entities.stream()
                .map(entity -> {
                    ProductDTO dto = new ProductDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
        return Result.success("查询成功", dtoList);
    }

    /**
     * 查询商品的SKU列表
     *
     * @param id 商品ID
     * @return SKU列表
     */
    @GetMapping("/products/{id}/skus")
    public Result<List<SkuDTO>> getSkuListByProductId(@PathVariable Long id) {
        log.info("内部接口-查询商品SKU列表，productId: {}", id);
        List<ProductSkuVO> voList = productSkuService.listByProductId(id);
        List<SkuDTO> dtoList = voList.stream()
                .map(vo -> {
                    SkuDTO dto = new SkuDTO();
                    BeanUtils.copyProperties(vo, dto);
                    return dto;
                })
                .collect(Collectors.toList());
        return Result.success("查询成功", dtoList);
    }

    // ==================== SKU接口 ====================

    /**
     * 根据ID查询SKU信息
     *
     * @param id SKU ID
     * @return SKU信息
     */
    @GetMapping("/skus/{id}")
    public Result<SkuDTO> getSkuById(@PathVariable Long id) {
        log.info("内部接口-查询SKU信息，id: {}", id);
        ProductSkuVO vo = productSkuService.getSkuById(id);
        if (vo == null) {
            return Result.success("查询成功", null);
        }
        SkuDTO dto = new SkuDTO();
        BeanUtils.copyProperties(vo, dto);
        return Result.success("查询成功", dto);
    }

    /**
     * 批量查询SKU信息
     *
     * @param ids SKU ID列表
     * @return SKU信息列表
     */
    @PostMapping("/skus/batch")
    public Result<List<SkuDTO>> getSkuByIds(@RequestBody List<Long> ids) {
        log.info("内部接口-批量查询SKU信息，ids: {}", ids);
        if (ids == null || ids.isEmpty()) {
            return Result.success("查询成功", Collections.emptyList());
        }
        List<ProductSkuEntity> entities = productSkuMapper.selectBatchIds(ids);
        List<SkuDTO> dtoList = entities.stream()
                .map(entity -> {
                    SkuDTO dto = new SkuDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
        return Result.success("查询成功", dtoList);
    }

    // ==================== 供应商接口 ====================

    /**
     * 根据ID查询供应商信息
     *
     * @param id 供应商ID
     * @return 供应商信息
     */
    @GetMapping("/suppliers/{id}")
    public Result<SupplierDTO> getSupplierById(@PathVariable Long id) {
        log.info("内部接口-查询供应商信息，id: {}", id);
        SupplierVO vo = supplierService.getSupplierById(id);
        if (vo == null) {
            return Result.success("查询成功", null);
        }
        SupplierDTO dto = new SupplierDTO();
        BeanUtils.copyProperties(vo, dto);
        return Result.success("查询成功", dto);
    }

    // ==================== 仓库接口 ====================

    /**
     * 根据ID查询仓库信息
     *
     * @param id 仓库ID
     * @return 仓库信息
     */
    @GetMapping("/warehouses/{id}")
    public Result<WarehouseDTO> getWarehouseById(@PathVariable Long id) {
        log.info("内部接口-查询仓库信息，id: {}", id);
        WarehouseDetailVO vo = warehouseService.getWarehouseById(id);
        if (vo == null) {
            return Result.success("查询成功", null);
        }
        WarehouseDTO dto = new WarehouseDTO();
        BeanUtils.copyProperties(vo, dto);
        return Result.success("查询成功", dto);
    }

    /**
     * 批量查询仓库信息
     *
     * @param ids 仓库ID列表
     * @return 仓库信息列表
     */
    @PostMapping("/warehouses/batch")
    public Result<List<WarehouseDTO>> getWarehouseByIds(@RequestBody List<Long> ids) {
        log.info("内部接口-批量查询仓库信息，ids: {}", ids);
        if (ids == null || ids.isEmpty()) {
            return Result.success("查询成功", Collections.emptyList());
        }
        List<WarehouseEntity> entities = warehouseMapper.selectBatchIds(ids);
        List<WarehouseDTO> dtoList = entities.stream()
                .map(entity -> {
                    WarehouseDTO dto = new WarehouseDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());
        return Result.success("查询成功", dtoList);
    }

    // ==================== 车辆接口 ====================

    /**
     * 根据ID查询车辆信息
     *
     * @param id 车辆ID
     * @return 车辆信息
     */
    @GetMapping("/vehicles/{id}")
    public Result<VehicleDTO> getVehicleById(@PathVariable Long id) {
        log.info("内部接口-查询车辆信息，id: {}", id);
        VehicleVO vo = vehicleService.getVehicleById(id);
        if (vo == null) {
            return Result.success("查询成功", null);
        }
        VehicleDTO dto = new VehicleDTO();
        BeanUtils.copyProperties(vo, dto);
        return Result.success("查询成功", dto);
    }

    // ==================== 私有方法 ====================

    /**
     * 递归转换组织树VO为DTO
     *
     * @param vo 组织树VO
     * @return 组织DTO
     */
    private OrganizationDTO convertToOrganizationDTO(OrganizationTreeVO vo) {
        if (vo == null) {
            return null;
        }
        OrganizationDTO dto = new OrganizationDTO();
        BeanUtils.copyProperties(vo, dto);
        if (vo.getChildren() != null && !vo.getChildren().isEmpty()) {
            List<OrganizationDTO> children = vo.getChildren().stream()
                    .map(this::convertToOrganizationDTO)
                    .collect(Collectors.toList());
            dto.setChildren(children);
        }
        return dto;
    }
}
