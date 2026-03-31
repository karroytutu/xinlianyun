package com.fmc.erp.basics.controller;

import com.fmc.erp.basics.dto.ProductSkuCreateDTO;
import com.fmc.erp.basics.dto.ProductSkuUpdateDTO;
import com.fmc.erp.basics.service.IProductSkuService;
import com.fmc.erp.basics.vo.ProductSkuVO;
import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * SKU控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/basics/skus")
@RequiredArgsConstructor
public class ProductSkuController {

    private final IProductSkuService productSkuService;

    /**
     * 根据ID查询SKU
     *
     * @param id SKU ID
     * @return SKU详情
     */
    @GetMapping("/{id}")
    @RequirePermission("basics:sku:query")
    public Result<ProductSkuVO> getSkuById(@PathVariable Long id) {
        log.info("查询SKU详情请求，id: {}", id);
        ProductSkuVO sku = productSkuService.getSkuById(id);
        return Result.success("查询成功", sku);
    }

    /**
     * 根据条码查询SKU
     *
     * @param barcode 条码
     * @return SKU详情
     */
    @GetMapping("/barcode/{barcode}")
    @RequirePermission("basics:sku:query")
    public Result<ProductSkuVO> getSkuByBarcode(@PathVariable String barcode) {
        log.info("根据条码查询SKU请求，barcode: {}", barcode);
        ProductSkuVO sku = productSkuService.getSkuByBarcode(barcode);
        return Result.success("查询成功", sku);
    }

    /**
     * 创建SKU
     *
     * @param dto SKU创建DTO
     * @return 创建后的SKU信息
     */
    @PostMapping
    @RequirePermission("basics:sku:create")
    @OperationLog(module = "SKU管理", operation = "创建SKU", logParams = true)
    public Result<ProductSkuVO> createSku(@Valid @RequestBody ProductSkuCreateDTO dto) {
        log.info("创建SKU请求，skuCode: {}", dto.getSkuCode());
        ProductSkuVO sku = productSkuService.createSku(dto);
        return Result.success("创建成功", sku);
    }

    /**
     * 更新SKU
     *
     * @param id  SKU ID
     * @param dto SKU更新DTO
     * @return 更新后的SKU信息
     */
    @PutMapping("/{id}")
    @RequirePermission("basics:sku:update")
    @OperationLog(module = "SKU管理", operation = "更新SKU", logParams = true)
    public Result<ProductSkuVO> updateSku(@PathVariable Long id, @Valid @RequestBody ProductSkuUpdateDTO dto) {
        log.info("更新SKU请求，id: {}", id);
        dto.setId(id);
        ProductSkuVO sku = productSkuService.updateSku(dto);
        return Result.success("更新成功", sku);
    }

    /**
     * 删除SKU
     *
     * @param id SKU ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("basics:sku:delete")
    @OperationLog(module = "SKU管理", operation = "删除SKU")
    public Result<Void> deleteSku(@PathVariable Long id) {
        log.info("删除SKU请求，id: {}", id);
        productSkuService.deleteSku(id);
        return Result.success("删除成功", null);
    }

    /**
     * 切换SKU状态
     *
     * @param id     SKU ID
     * @param status 状态
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @RequirePermission("basics:sku:update")
    @OperationLog(module = "SKU管理", operation = "切换SKU状态")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        log.info("切换SKU状态请求，id: {}, status: {}", id, status);
        productSkuService.toggleStatus(id, status);
        return Result.success("操作成功", null);
    }
}
