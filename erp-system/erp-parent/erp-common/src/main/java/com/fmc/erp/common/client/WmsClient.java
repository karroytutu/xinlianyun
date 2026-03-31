package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.wms.InventoryReserveDTO;
import com.fmc.erp.common.dto.wms.InventoryReserveResultDTO;
import com.fmc.erp.common.dto.wms.InventoryDeductRequestDTO;
import com.fmc.erp.common.dto.wms.InventoryDeductResultDTO;
import com.fmc.erp.common.dto.wms.DeliveryDTO;
import com.fmc.erp.common.dto.wms.InventoryDTO;
import com.fmc.erp.common.dto.wms.InventoryBatchQueryRequestDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 仓储服务 Feign Client
 * <p>
 * 提供库存查询、预留、释放等接口，供其他微服务调用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "wms-svc", contextId = "wmsClient")
public interface WmsClient {

    /**
     * 查询库存
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号（可选）
     * @return 库存信息
     */
    @GetMapping("/wms/internal/v1/inventory")
    Result<InventoryDTO> getInventory(
            @RequestParam("warehouseId") Long warehouseId,
            @RequestParam("skuId") Long skuId,
            @RequestParam(value = "batchNo", required = false) String batchNo);

    /**
     * 批量查询库存
     *
     * @param request 批量查询请求
     * @return 库存信息列表
     */
    @PostMapping("/wms/internal/v1/inventory/batch")
    Result<List<InventoryDTO>> batchGetInventory(@RequestBody InventoryBatchQueryRequestDTO request);

    /**
     * 预留库存
     *
     * @param dto 预留请求DTO
     * @return 预留结果
     */
    @PostMapping("/wms/internal/v1/inventory/reserve")
    Result<InventoryReserveResultDTO> reserveInventory(@RequestBody InventoryReserveDTO dto);

    /**
     * 释放库存预留
     *
     * @param orderId 订单ID
     * @param reason  释放原因
     * @return 操作结果
     */
    @PostMapping("/wms/internal/v1/inventory/release")
    Result<Boolean> releaseReserve(
            @RequestParam("orderId") Long orderId,
            @RequestParam(value = "reason", required = false) String reason);

    /**
     * 扣减库存
     *
     * @param dto 扣减请求DTO
     * @return 扣减结果
     */
    @PostMapping("/wms/internal/v1/inventory/deduct")
    Result<InventoryDeductResultDTO> deductInventory(@RequestBody InventoryDeductRequestDTO dto);

    /**
     * 检查库存是否充足
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号（可选）
     * @param requiredQty 需求数量
     * @return true-充足，false-不足
     */
    @GetMapping("/wms/internal/v1/inventory/check")
    Result<Boolean> checkInventory(
            @RequestParam("warehouseId") Long warehouseId,
            @RequestParam("skuId") Long skuId,
            @RequestParam(value = "batchNo", required = false) String batchNo,
            @RequestParam("requiredQty") java.math.BigDecimal requiredQty);

    /**
     * 查询配送单
     *
     * @param id 配送单ID
     * @return 配送单信息
     */
    @GetMapping("/wms/internal/v1/deliveries/{id}")
    Result<DeliveryDTO> getDeliveryById(@PathVariable("id") Long id);
}
