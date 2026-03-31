package com.fmc.erp.wms.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.wms.dto.InboundCreateDTO;
import com.fmc.erp.wms.dto.InboundQueryDTO;
import com.fmc.erp.wms.dto.InboundReceiveDTO;
import com.fmc.erp.wms.service.IInboundService;
import com.fmc.erp.wms.vo.InboundDetailVO;
import com.fmc.erp.wms.vo.InboundVO;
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
 * 入库单控制器
 * <p>
 * 提供入库单的创建、提交、收货、完成、取消等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/v1/inbounds")
@RequiredArgsConstructor
@Validated
@Tag(name = "入库管理")
public class InboundController {

    private final IInboundService inboundService;

    /**
     * 创建入库单
     *
     * @param dto 创建DTO
     * @return 入库单ID
     */
    @PostMapping
    @RequirePermission("wms:inbound:create")
    @OperationLog(module = "入库管理", operation = "创建入库单", logParams = true)
    @Operation(summary = "创建入库单")
    public Result<Long> createInbound(@Valid @RequestBody InboundCreateDTO dto) {
        log.info("创建入库单请求，warehouseId: {}, inboundType: {}", dto.getWarehouseId(), dto.getInboundType());
        Long inboundId = inboundService.createInbound(dto);
        return Result.success("创建成功", inboundId);
    }

    /**
     * 提交入库单
     *
     * @param id 入库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("wms:inbound:submit")
    @OperationLog(module = "入库管理", operation = "提交入库单")
    @Operation(summary = "提交入库单")
    public Result<Void> submitInbound(@PathVariable("id") Long id) {
        log.info("提交入库单请求，id: {}", id);
        inboundService.submitInbound(id);
        return Result.success("提交成功", null);
    }

    /**
     * 收货操作
     *
     * @param dto 收货DTO
     * @return 操作结果
     */
    @PutMapping("/receive")
    @RequirePermission("wms:inbound:receive")
    @OperationLog(module = "入库管理", operation = "入库收货")
    @Operation(summary = "收货操作")
    public Result<Void> receiveInbound(@Valid @RequestBody InboundReceiveDTO dto) {
        log.info("收货操作请求，inboundId: {}", dto.getInboundId());
        inboundService.receiveInbound(dto);
        return Result.success("收货成功", null);
    }

    /**
     * 完成入库
     *
     * @param id 入库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/complete")
    @RequirePermission("wms:inbound:complete")
    @OperationLog(module = "入库管理", operation = "完成入库")
    @Operation(summary = "完成入库")
    public Result<Void> completeInbound(@PathVariable("id") Long id) {
        log.info("完成入库请求，id: {}", id);
        inboundService.completeInbound(id);
        return Result.success("入库完成", null);
    }

    /**
     * 取消入库
     *
     * @param id 入库单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    @RequirePermission("wms:inbound:cancel")
    @OperationLog(module = "入库管理", operation = "取消入库")
    @Operation(summary = "取消入库")
    public Result<Void> cancelInbound(@PathVariable("id") Long id) {
        log.info("取消入库请求，id: {}", id);
        inboundService.cancelInbound(id);
        return Result.success("取消成功", null);
    }

    /**
     * 查询入库单详情
     *
     * @param id 入库单ID
     * @return 入库单详情
     */
    @GetMapping("/{id}")
    @RequirePermission("wms:inbound:query")
    @Operation(summary = "查询入库单详情")
    public Result<InboundDetailVO> getInboundDetail(@PathVariable("id") Long id) {
        log.info("查询入库单详情请求，id: {}", id);
        InboundDetailVO detail = inboundService.getInboundDetail(id);
        return Result.success("查询成功", detail);
    }

    /**
     * 分页查询入库单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("wms:inbound:list")
    @Operation(summary = "分页查询入库单列表")
    public Result<PageResult<InboundVO>> pageInbound(InboundQueryDTO queryDTO) {
        log.info("分页查询入库单列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<InboundVO> pageResult = inboundService.pageInbound(queryDTO);
        return Result.success("查询成功", pageResult);
    }
}
