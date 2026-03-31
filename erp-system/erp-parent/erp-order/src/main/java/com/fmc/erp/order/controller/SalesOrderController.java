package com.fmc.erp.order.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.order.dto.OrderApproveDTO;
import com.fmc.erp.order.dto.OrderCancelDTO;
import com.fmc.erp.order.dto.SalesOrderCreateDTO;
import com.fmc.erp.order.dto.SalesOrderQueryDTO;
import com.fmc.erp.order.dto.SalesOrderUpdateDTO;
import com.fmc.erp.order.service.ISalesOrderService;
import com.fmc.erp.order.vo.OrderStatusLogVO;
import com.fmc.erp.order.vo.SalesOrderDetailVO;
import com.fmc.erp.order.vo.SalesOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 销售订单控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/order/v1/sales-orders")
@RequiredArgsConstructor
@Validated
@Tag(name = "销售订单管理")
public class SalesOrderController {

    private final ISalesOrderService salesOrderService;

    /**
     * 分页查询销售订单列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("order:sales-order:list")
    @Operation(summary = "分页查询销售订单列表")
    public Result<PageResult<SalesOrderVO>> pageSalesOrders(SalesOrderQueryDTO queryDTO) {
        log.info("分页查询销售订单列表请求，page: {}, size: {}", queryDTO.getPage(), queryDTO.getSize());
        PageResult<SalesOrderVO> pageResult = salesOrderService.pageSalesOrders(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 根据ID查询销售订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    @RequirePermission("order:sales-order:query")
    @Operation(summary = "查询销售订单详情")
    public Result<SalesOrderDetailVO> getSalesOrderById(@PathVariable Long id) {
        log.info("查询销售订单详情请求，id: {}", id);
        SalesOrderDetailVO order = salesOrderService.getSalesOrderById(id);
        return Result.success("查询成功", order);
    }

    /**
     * 创建销售订单
     *
     * @param dto 创建DTO
     * @return 订单详情
     */
    @PostMapping
    @RequirePermission("order:sales-order:create")
    @OperationLog(module = "销售订单管理", operation = "创建销售订单", logParams = true)
    @Operation(summary = "创建销售订单")
    public Result<SalesOrderDetailVO> createSalesOrder(@Valid @RequestBody SalesOrderCreateDTO dto) {
        log.info("创建销售订单请求，customerId: {}", dto.getCustomerId());
        SalesOrderDetailVO order = salesOrderService.createSalesOrder(dto);
        return Result.success("创建成功", order);
    }

    /**
     * 更新销售订单
     *
     * @param id  订单ID
     * @param dto 更新DTO
     * @return 订单详情
     */
    @PutMapping("/{id}")
    @RequirePermission("order:sales-order:update")
    @OperationLog(module = "销售订单管理", operation = "更新销售订单", logParams = true)
    @Operation(summary = "更新销售订单")
    public Result<SalesOrderDetailVO> updateSalesOrder(
            @PathVariable Long id,
            @Valid @RequestBody SalesOrderUpdateDTO dto) {
        log.info("更新销售订单请求，id: {}", id);
        SalesOrderDetailVO order = salesOrderService.updateSalesOrder(id, dto);
        return Result.success("更新成功", order);
    }

    /**
     * 删除销售订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("order:sales-order:delete")
    @OperationLog(module = "销售订单管理", operation = "删除销售订单")
    @Operation(summary = "删除销售订单")
    public Result<Void> deleteSalesOrder(@PathVariable Long id) {
        log.info("删除销售订单请求，id: {}", id);
        salesOrderService.deleteSalesOrder(id);
        return Result.success("删除成功", null);
    }

    /**
     * 提交销售订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("order:sales-order:submit")
    @OperationLog(module = "销售订单管理", operation = "提交销售订单")
    @Operation(summary = "提交销售订单")
    public Result<Void> submitSalesOrder(@PathVariable Long id) {
        log.info("提交销售订单请求，id: {}", id);
        salesOrderService.submitSalesOrder(id);
        return Result.success("提交成功", null);
    }

    /**
     * 确认销售订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/confirm")
    @RequirePermission("order:sales-order:confirm")
    @OperationLog(module = "销售订单管理", operation = "确认销售订单")
    @Operation(summary = "确认销售订单")
    public Result<Void> confirmSalesOrder(@PathVariable Long id) {
        log.info("确认销售订单请求，id: {}", id);
        salesOrderService.confirmSalesOrder(id);
        return Result.success("确认成功", null);
    }

    /**
     * 取消销售订单
     *
     * @param id  订单ID
     * @param dto 取消DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    @RequirePermission("order:sales-order:cancel")
    @OperationLog(module = "销售订单管理", operation = "取消销售订单")
    @Operation(summary = "取消销售订单")
    public Result<Void> cancelSalesOrder(
            @PathVariable Long id,
            @RequestBody OrderCancelDTO dto) {
        log.info("取消销售订单请求，id: {}", id);
        salesOrderService.cancelSalesOrder(id, dto.getCancelReason());
        return Result.success("取消成功", null);
    }

    /**
     * 完成销售订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/{id}/complete")
    @RequirePermission("order:sales-order:complete")
    @OperationLog(module = "销售订单管理", operation = "完成销售订单")
    @Operation(summary = "完成销售订单")
    public Result<Void> completeSalesOrder(@PathVariable Long id) {
        log.info("完成销售订单请求，id: {}", id);
        salesOrderService.completeSalesOrder(id);
        return Result.success("完成成功", null);
    }

    /**
     * 审批通过销售订单
     *
     * @param id  订单ID
     * @param dto 审批DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/approve")
    @RequirePermission("order:sales-order:approve")
    @OperationLog(module = "销售订单管理", operation = "审批通过销售订单")
    @Operation(summary = "审批通过销售订单")
    public Result<Void> approveSalesOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderApproveDTO dto) {
        log.info("审批通过销售订单请求，id: {}", id);
        if (Boolean.TRUE.equals(dto.getApproved())) {
            salesOrderService.approveSalesOrder(id, dto.getRemark());
            return Result.success("审批通过成功", null);
        } else {
            salesOrderService.rejectSalesOrder(id, dto.getRemark());
            return Result.success("审批驳回成功", null);
        }
    }

    /**
     * 审批驳回销售订单
     *
     * @param id     订单ID
     * @param remark 驳回原因
     * @return 操作结果
     */
    @PutMapping("/{id}/reject")
    @RequirePermission("order:sales-order:approve")
    @OperationLog(module = "销售订单管理", operation = "审批驳回销售订单")
    @Operation(summary = "审批驳回销售订单")
    public Result<Void> rejectSalesOrder(
            @PathVariable Long id,
            @RequestBody String remark) {
        log.info("审批驳回销售订单请求，id: {}", id);
        salesOrderService.rejectSalesOrder(id, remark);
        return Result.success("审批驳回成功", null);
    }

    /**
     * 查询订单状态日志
     *
     * @param id 订单ID
     * @return 状态日志列表
     */
    @GetMapping("/{id}/status-logs")
    @RequirePermission("order:sales-order:query")
    @Operation(summary = "查询订单状态日志")
    public Result<List<OrderStatusLogVO>> getOrderStatusLogs(@PathVariable Long id) {
        log.info("查询订单状态日志请求，id: {}", id);
        List<OrderStatusLogVO> logs = salesOrderService.getOrderStatusLogs(id);
        return Result.success("查询成功", logs);
    }

    /**
     * 导出销售订单
     *
     * @param queryDTO 查询条件
     * @return 操作结果
     */
    @GetMapping("/export")
    @RequirePermission("order:sales-order:export")
    @OperationLog(module = "销售订单管理", operation = "导出销售订单")
    @Operation(summary = "导出销售订单")
    public Result<Void> exportSalesOrders(SalesOrderQueryDTO queryDTO) {
        log.info("导出销售订单请求");
        // TODO: 实现导出功能
        return Result.success("导出功能待实现", null);
    }
}
