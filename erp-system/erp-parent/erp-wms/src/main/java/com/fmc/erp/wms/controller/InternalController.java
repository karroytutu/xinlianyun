package com.fmc.erp.wms.controller;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.wms.InventoryBatchQueryRequestDTO;
import com.fmc.erp.wms.dto.InventoryAdjustDTO;
import com.fmc.erp.wms.dto.InventoryReserveDTO;
import com.fmc.erp.wms.service.IDeliveryService;
import com.fmc.erp.wms.service.IInventoryService;
import com.fmc.erp.wms.vo.DeliveryDetailVO;
import com.fmc.erp.wms.vo.InventoryLogVO;
import com.fmc.erp.wms.vo.InventoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 内部接口控制器（供其他服务调用）
 * <p>
 * 提供库存查询、预留、释放等接口，供其他微服务通过 Feign Client 调用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/internal/v1")
@RequiredArgsConstructor
public class InternalController {

    private final IInventoryService inventoryService;
    private final IDeliveryService deliveryService;

    // ==================== 库存内部接口 ====================

    /**
     * 查询库存
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号（可选）
     * @return 库存信息
     */
    @GetMapping("/inventory")
    public Result<InventoryVO> getInventory(
            @RequestParam("warehouseId") Long warehouseId,
            @RequestParam("skuId") Long skuId,
            @RequestParam(value = "batchNo", required = false) String batchNo) {
        log.info("内部接口-查询库存，warehouseId: {}, skuId: {}, batchNo: {}", warehouseId, skuId, batchNo);
        InventoryVO inventory = inventoryService.getInventory(warehouseId, skuId, batchNo);
        return Result.success("查询成功", inventory);
    }

    /**
     * 批量查询库存
     *
     * @param request 批量查询请求DTO
     * @return 库存信息列表
     */
    @PostMapping("/inventory/batch")
    public Result<List<InventoryVO>> batchGetInventory(@RequestBody InventoryBatchQueryRequestDTO request) {
        log.info("内部接口-批量查询库存，warehouseId: {}, skuIds: {}", request.getWarehouseId(), request.getSkuIds());
        List<InventoryVO> list = request.getSkuIds().stream()
                .map(skuId -> inventoryService.getInventory(request.getWarehouseId(), skuId, null))
                .filter(Objects::nonNull)
                .toList();
        return Result.success("查询成功", list);
    }

    /**
     * 预留库存
     *
     * @param dto 预留请求DTO
     * @return 预留ID
     */
    @PostMapping("/inventory/reserve")
    public Result<Long> reserveInventory(@RequestBody InventoryReserveDTO dto) {
        log.info("内部接口-预留库存，orderId: {}, orderNo: {}, warehouseId: {}",
                dto.getOrderId(), dto.getOrderNo(), dto.getWarehouseId());
        Long reserveId = inventoryService.reserveInventory(dto);
        return Result.success("预留成功", reserveId);
    }

    /**
     * 释放预留
     *
     * @param orderId 订单ID
     * @param reason  释放原因
     * @return 操作结果
     */
    @PostMapping("/inventory/release")
    public Result<Void> releaseReserve(
            @RequestParam("orderId") Long orderId,
            @RequestParam(value = "reason", required = false) String reason) {
        log.info("内部接口-释放预留，orderId: {}, reason: {}", orderId, reason);
        inventoryService.releaseReserve(orderId, reason);
        return Result.success("释放成功", null);
    }

    /**
     * 检查库存是否充足
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号（可选）
     * @param requiredQty 需求数量
     * @return true-充足，false-不足
     */
    @GetMapping("/inventory/check")
    public Result<Boolean> checkInventory(
            @RequestParam("warehouseId") Long warehouseId,
            @RequestParam("skuId") Long skuId,
            @RequestParam(value = "batchNo", required = false) String batchNo,
            @RequestParam("requiredQty") BigDecimal requiredQty) {
        log.info("内部接口-检查库存，warehouseId: {}, skuId: {}, requiredQty: {}", warehouseId, skuId, requiredQty);
        boolean sufficient = inventoryService.checkInventorySufficient(warehouseId, skuId, batchNo, requiredQty);
        return Result.success("查询成功", sufficient);
    }

    /**
     * 库存调整（内部调用）
     *
     * @param dto 调整DTO
     * @return 操作结果
     */
    @PostMapping("/inventory/adjust")
    public Result<Void> adjustInventory(@RequestBody InventoryAdjustDTO dto) {
        log.info("内部接口-库存调整，warehouseId: {}, skuId: {}, adjustQty: {}",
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
    @GetMapping("/inventory/logs")
    public Result<PageResult<InventoryLogVO>> pageInventoryLog(
            @RequestParam(value = "warehouseId", required = false) Long warehouseId,
            @RequestParam(value = "skuId", required = false) Long skuId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        log.info("内部接口-查询库存变动日志，warehouseId: {}, skuId: {}, page: {}, size: {}", warehouseId, skuId, page, size);
        PageResult<InventoryLogVO> pageResult = inventoryService.pageInventoryLog(warehouseId, skuId, page, size);
        return Result.success("查询成功", pageResult);
    }

    // ==================== 配送单内部接口 ====================

    /**
     * 查询配送单详情
     *
     * @param id 配送单ID
     * @return 配送单详情
     */
    @GetMapping("/deliveries/{id}")
    public Result<DeliveryDetailVO> getDeliveryById(@PathVariable("id") Long id) {
        log.info("内部接口-查询配送单，id: {}", id);
        DeliveryDetailVO detail = deliveryService.getDeliveryDetail(id);
        return Result.success("查询成功", detail);
    }
}
