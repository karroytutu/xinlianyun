package com.fmc.erp.wms.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.wms.dto.OutboundCreateDTO;
import com.fmc.erp.wms.dto.OutboundPickDTO;
import com.fmc.erp.wms.dto.OutboundQueryDTO;
import com.fmc.erp.wms.service.IOutboundService;
import com.fmc.erp.wms.vo.OutboundDetailVO;
import com.fmc.erp.wms.vo.OutboundVO;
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
 * 出库单控制器
 * <p>
 * 提供出库单的创建、提交、拣货、核对、发货、取消等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/v1/outbounds")
@RequiredArgsConstructor
@Validated
@Tag(name = "出库管理")
public class OutboundController {

    private final IOutboundService outboundService;

    /**
     * 创建出库单
     *
     * @param dto 创建DTO
     * @return 出库单ID
     */
    @PostMapping
    @RequirePermission("wms:outbound:create")
    @OperationLog(module = "出库管理", operation = "创建出库单", logParams = true)
    @Operation(summary = "创建出库单")
    public Result<Long> createOutbound(@Valid @RequestBody OutboundCreateDTO dto) {
        log.info("创建出库单请求，warehouseId: {}, outboundType: {}", dto.getWarehouseId(), dto.getOutboundType());
        Long outboundId = outboundService.createOutbound(dto);
        return Result.success("创建成功", outboundId);
    }

    /**
     * 提交出库单
     *
     * @param id 出库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("wms:outbound:submit")
    @OperationLog(module = "出库管理", operation = "提交出库单")
    @Operation(summary = "提交出库单")
    public Result<Void> submitOutbound(@PathVariable("id") Long id) {
        log.info("提交出库单请求，id: {}", id);
        outboundService.submitOutbound(id);
        return Result.success("提交成功", null);
    }

    /**
     * 拣货操作
     *
     * @param dto 拣货DTO
     * @return 操作结果
     */
    @PutMapping("/pick")
    @RequirePermission("wms:outbound:pick")
    @OperationLog(module = "出库管理", operation = "出库拣货")
    @Operation(summary = "拣货操作")
    public Result<Void> pickOutbound(@Valid @RequestBody OutboundPickDTO dto) {
        log.info("拣货操作请求，outboundId: {}", dto.getOutboundId());
        outboundService.pickOutbound(dto);
        return Result.success("拣货成功", null);
    }

    /**
     * 核对确认
     *
     * @param id 出库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/confirm")
    @RequirePermission("wms:outbound:confirm")
    @OperationLog(module = "出库管理", operation = "核对确认")
    @Operation(summary = "核对确认")
    public Result<Void> confirmOutbound(@PathVariable("id") Long id) {
        log.info("核对确认请求，id: {}", id);
        outboundService.confirmOutbound(id);
        return Result.success("核对成功", null);
    }

    /**
     * 发货
     *
     * @param id 出库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/ship")
    @RequirePermission("wms:outbound:ship")
    @OperationLog(module = "出库管理", operation = "发货")
    @Operation(summary = "发货")
    public Result<Void> shipOutbound(@PathVariable("id") Long id) {
        log.info("发货请求，id: {}", id);
        outboundService.shipOutbound(id);
        return Result.success("发货成功", null);
    }

    /**
     * 取消出库单
     *
     * @param id 出库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    @RequirePermission("wms:outbound:cancel")
    @OperationLog(module = "出库管理", operation = "取消出库")
    @Operation(summary = "取消出库")
    public Result<Void> cancelOutbound(@PathVariable("id") Long id) {
        log.info("取消出库请求，id: {}", id);
        outboundService.cancelOutbound(id);
        return Result.success("取消成功", null);
    }

    /**
     * 查询出库单详情
     *
     * @param id 出库单ID
     * @return 出库单详情
     */
    @GetMapping("/{id}")
    @RequirePermission("wms:outbound:query")
    @Operation(summary = "查询出库单详情")
    public Result<OutboundDetailVO> getOutboundDetail(@PathVariable("id") Long id) {
        log.info("查询出库单详情请求，id: {}", id);
        OutboundDetailVO detail = outboundService.getOutboundDetail(id);
        return Result.success("查询成功", detail);
    }

    /**
     * 分页查询出库单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("wms:outbound:list")
    @Operation(summary = "分页查询出库单列表")
    public Result<PageResult<OutboundVO>> pageOutbound(OutboundQueryDTO queryDTO) {
        log.info("分页查询出库单列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<OutboundVO> pageResult = outboundService.pageOutbound(queryDTO);
        return Result.success("查询成功", pageResult);
    }
}
