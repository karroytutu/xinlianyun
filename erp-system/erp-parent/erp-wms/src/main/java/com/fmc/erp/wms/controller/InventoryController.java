package com.fmc.erp.wms.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.wms.dto.InventoryAdjustDTO;
import com.fmc.erp.wms.dto.InventoryQueryDTO;
import com.fmc.erp.wms.service.IInventoryService;
import com.fmc.erp.wms.vo.InventoryLogVO;
import com.fmc.erp.wms.vo.InventoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 库存控制器
 * <p>
 * 提供库存查询、预警、调整等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/v1/inventories")
@RequiredArgsConstructor
@Validated
@Tag(name = "库存管理")
public class InventoryController {

    private final IInventoryService inventoryService;

    /**
     * 分页查询库存
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("wms:inventory:list")
    @Operation(summary = "分页查询库存")
    public Result<PageResult<InventoryVO>> pageInventory(InventoryQueryDTO queryDTO) {
        log.info("分页查询库存请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<InventoryVO> pageResult = inventoryService.pageInventory(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 按仓库+SKU+批次查询库存
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @return 库存信息
     */
    @GetMapping("/detail")
    @RequirePermission("wms:inventory:query")
    @Operation(summary = "查询库存详情")
    public Result<InventoryVO> getInventory(
            @RequestParam("warehouseId") Long warehouseId,
            @RequestParam("skuId") Long skuId,
            @RequestParam(value = "batchNo", required = false) String batchNo) {
        log.info("查询库存详情请求，warehouseId: {}, skuId: {}, batchNo: {}", warehouseId, skuId, batchNo);
        InventoryVO inventory = inventoryService.getInventory(warehouseId, skuId, batchNo);
        return Result.success("查询成功", inventory);
    }

    /**
     * 查询预警库存
     *
     * @param warehouseId 仓库ID（可选）
     * @return 预警库存列表
     */
    @GetMapping("/alert")
    @RequirePermission("wms:inventory:alert")
    @Operation(summary = "查询预警库存")
    public Result<List<InventoryVO>> listAlertInventory(
            @RequestParam(value = "warehouseId", required = false) Long warehouseId) {
        log.info("查询预警库存请求，warehouseId: {}", warehouseId);
        List<InventoryVO> list = inventoryService.listAlertInventory(warehouseId);
        return Result.success("查询成功", list);
    }

    /**
     * 手动调整库存
     *
     * @param dto 调整DTO
     * @return 操作结果
     */
    @PostMapping("/adjust")
    @RequirePermission("wms:inventory:adjust")
    @OperationLog(module = "库存管理", operation = "库存调整", logParams = true)
    @Operation(summary = "库存调整")
    public Result<Void> adjustInventory(@Valid @RequestBody InventoryAdjustDTO dto) {
        log.info("库存调整请求，warehouseId: {}, skuId: {}, adjustQty: {}",
                dto.getWarehouseId(), dto.getSkuId(), dto.getAdjustQty());
        inventoryService.adjustInventory(dto);
        return Result.success("调整成功", null);
    }

    /**
     * 查询库存变动日志
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param page        页码
     * @param size        每页大小
     * @return 分页结果
     */
    @GetMapping("/logs")
    @RequirePermission("wms:inventory:query")
    @Operation(summary = "查询库存变动日志")
    public Result<PageResult<InventoryLogVO>> pageInventoryLog(
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "skuId", required = false) Long skuId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        log.info("查询库存变动日志请求，warehouseId: {}, skuId: {}, page: {}, size: {}", warehouseId, skuId, page, size);
        PageResult<InventoryLogVO> pageResult = inventoryService.pageInventoryLog(warehouseId, skuId, page, size);
        return Result.success("查询成功", pageResult);
    }
}
