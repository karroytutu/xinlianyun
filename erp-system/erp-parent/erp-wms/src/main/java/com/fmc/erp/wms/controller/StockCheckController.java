package com.fmc.erp.wms.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.wms.dto.StockCheckCreateDTO;
import com.fmc.erp.wms.dto.StockCheckItemDTO;
import com.fmc.erp.wms.dto.StockCheckQueryDTO;
import com.fmc.erp.wms.service.IStockCheckService;
import com.fmc.erp.wms.vo.StockCheckDetailVO;
import com.fmc.erp.wms.vo.StockCheckVO;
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
 * 库存盘点控制器
 * <p>
 * 提供盘点单的创建、开始盘点、录入结果、提交审核、完成盘点等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/wms/v1/stock-checks")
@RequiredArgsConstructor
@Validated
@Tag(name = "库存盘点")
public class StockCheckController {

    private final IStockCheckService stockCheckService;

    /**
     * 创建盘点单
     *
     * @param dto 创建DTO
     * @return 盘点单ID
     */
    @PostMapping
    @RequirePermission("wms:stock-check:create")
    @OperationLog(module = "库存盘点", operation = "创建盘点单", logParams = true)
    @Operation(summary = "创建盘点单")
    public Result<Long> createStockCheck(@Valid @RequestBody StockCheckCreateDTO dto) {
        log.info("创建盘点单请求，warehouseId: {}, checkType: {}", dto.getWarehouseId(), dto.getCheckType());
        Long checkId = stockCheckService.createStockCheck(dto);
        return Result.success("创建成功", checkId);
    }

    /**
     * 开始盘点
     *
     * @param id 盘点单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/start")
    @RequirePermission("wms:stock-check:start")
    @OperationLog(module = "库存盘点", operation = "开始盘点")
    @Operation(summary = "开始盘点")
    public Result<Void> startStockCheck(@PathVariable("id") Long id) {
        log.info("开始盘点请求，id: {}", id);
        stockCheckService.startStockCheck(id);
        return Result.success("开始盘点成功", null);
    }

    /**
     * 录入盘点结果
     *
     * @param dto 盘点明细DTO
     * @return 操作结果
     */
    @PutMapping("/items/record")
    @RequirePermission("wms:stock-check:record")
    @OperationLog(module = "库存盘点", operation = "录入盘点结果")
    @Operation(summary = "录入盘点结果")
    public Result<Void> recordCheckItem(@Valid @RequestBody StockCheckItemDTO dto) {
        log.info("录入盘点结果请求，itemId: {}, actualQty: {}", dto.getItemId(), dto.getActualQty());
        stockCheckService.recordCheckItem(dto);
        return Result.success("录入成功", null);
    }

    /**
     * 提交审核
     *
     * @param id 盘点单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("wms:stock-check:submit")
    @OperationLog(module = "库存盘点", operation = "提交盘点审核")
    @Operation(summary = "提交审核")
    public Result<Void> submitStockCheck(@PathVariable("id") Long id) {
        log.info("提交盘点审核请求，id: {}", id);
        stockCheckService.submitStockCheck(id);
        return Result.success("提交成功", null);
    }

    /**
     * 完成盘点
     *
     * @param id 盘点单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/complete")
    @RequirePermission("wms:stock-check:complete")
    @OperationLog(module = "库存盘点", operation = "完成盘点")
    @Operation(summary = "完成盘点")
    public Result<Void> completeStockCheck(@PathVariable("id") Long id) {
        log.info("完成盘点请求，id: {}", id);
        stockCheckService.completeStockCheck(id);
        return Result.success("盘点完成", null);
    }

    /**
     * 取消盘点
     *
     * @param id 盘点单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    @RequirePermission("wms:stock-check:cancel")
    @OperationLog(module = "库存盘点", operation = "取消盘点")
    @Operation(summary = "取消盘点")
    public Result<Void> cancelStockCheck(@PathVariable("id") Long id) {
        log.info("取消盘点请求，id: {}", id);
        stockCheckService.cancelStockCheck(id);
        return Result.success("取消成功", null);
    }

    /**
     * 查询盘点单详情
     *
     * @param id 盘点单ID
     * @return 盘点单详情
     */
    @GetMapping("/{id}")
    @RequirePermission("wms:stock-check:query")
    @Operation(summary = "查询盘点单详情")
    public Result<StockCheckDetailVO> getStockCheckDetail(@PathVariable("id") Long id) {
        log.info("查询盘点单详情请求，id: {}", id);
        StockCheckDetailVO detail = stockCheckService.getStockCheckDetail(id);
        return Result.success("查询成功", detail);
    }

    /**
     * 分页查询盘点单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("wms:stock-check:list")
    @Operation(summary = "分页查询盘点单列表")
    public Result<PageResult<StockCheckVO>> pageStockCheck(StockCheckQueryDTO queryDTO) {
        log.info("分页查询盘点单列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<StockCheckVO> pageResult = stockCheckService.pageStockCheck(queryDTO);
        return Result.success("查询成功", pageResult);
    }
}
