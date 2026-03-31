package com.fmc.erp.wms.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.wms.dto.DeliveryCreateDTO;
import com.fmc.erp.wms.dto.DeliveryDispatchDTO;
import com.fmc.erp.wms.dto.DeliveryQueryDTO;
import com.fmc.erp.wms.dto.DeliverySignDTO;
import com.fmc.erp.wms.service.IDeliveryService;
import com.fmc.erp.wms.vo.DeliveryDetailVO;
import com.fmc.erp.wms.vo.DeliveryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 配送单控制器
 * <p>
 * 提供配送单的创建、调度、配送、签收等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/v1/deliveries")
@RequiredArgsConstructor
@Validated
@Tag(name = "配送管理")
public class DeliveryController {

    private final IDeliveryService deliveryService;

    /**
     * 创建配送单
     *
     * @param dto 创建DTO
     * @return 配送单ID
     */
    @PostMapping
    @RequirePermission("wms:delivery:create")
    @OperationLog(module = "配送管理", operation = "创建配送单", logParams = true)
    @Operation(summary = "创建配送单")
    public Result<Long> createDelivery(@Valid @RequestBody DeliveryCreateDTO dto) {
        log.info("创建配送单请求，orderId: {}, outboundId: {}", dto.getOrderId(), dto.getOutboundId());
        Long deliveryId = deliveryService.createDelivery(dto);
        return Result.success("创建成功", deliveryId);
    }

    /**
     * 分配配送
     *
     * @param dto 调度DTO
     * @return 操作结果
     */
    @PutMapping("/dispatch")
    @RequirePermission("wms:delivery:dispatch")
    @OperationLog(module = "配送管理", operation = "分配配送")
    @Operation(summary = "分配配送")
    public Result<Void> dispatchDelivery(@Valid @RequestBody DeliveryDispatchDTO dto) {
        log.info("分配配送请求，deliveryId: {}, deliveryPerson: {}", dto.getDeliveryId(), dto.getDeliveryPerson());
        deliveryService.dispatchDelivery(dto);
        return Result.success("分配成功", null);
    }

    /**
     * 开始配送
     *
     * @param id 配送单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/start")
    @RequirePermission("wms:delivery:start")
    @OperationLog(module = "配送管理", operation = "开始配送")
    @Operation(summary = "开始配送")
    public Result<Void> startDelivery(@PathVariable("id") Long id) {
        log.info("开始配送请求，id: {}", id);
        deliveryService.startDelivery(id);
        return Result.success("开始配送成功", null);
    }

    /**
     * 签收确认
     *
     * @param dto 签收DTO
     * @return 操作结果
     */
    @PutMapping("/sign")
    @RequirePermission("wms:delivery:sign")
    @OperationLog(module = "配送管理", operation = "签收确认")
    @Operation(summary = "签收确认")
    public Result<Void> signDelivery(@Valid @RequestBody DeliverySignDTO dto) {
        log.info("签收确认请求，deliveryId: {}, signedBy: {}", dto.getDeliveryId(), dto.getSignedBy());
        deliveryService.signDelivery(dto);
        return Result.success("签收成功", null);
    }

    /**
     * 查询配送单详情
     *
     * @param id 配送单ID
     * @return 配送单详情
     */
    @GetMapping("/{id}")
    @RequirePermission("wms:delivery:query")
    @Operation(summary = "查询配送单详情")
    public Result<DeliveryDetailVO> getDeliveryDetail(@PathVariable("id") Long id) {
        log.info("查询配送单详情请求，id: {}", id);
        DeliveryDetailVO detail = deliveryService.getDeliveryDetail(id);
        return Result.success("查询成功", detail);
    }

    /**
     * 分页查询配送单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("wms:delivery:list")
    @Operation(summary = "分页查询配送单列表")
    public Result<PageResult<DeliveryVO>> pageDelivery(DeliveryQueryDTO queryDTO) {
        log.info("分页查询配送单列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<DeliveryVO> pageResult = deliveryService.pageDelivery(queryDTO);
        return Result.success("查询成功", pageResult);
    }
}
