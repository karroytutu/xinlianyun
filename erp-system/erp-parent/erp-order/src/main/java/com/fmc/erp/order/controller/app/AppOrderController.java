package com.fmc.erp.order.controller.app;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.order.dto.app.AppCancelOrderDTO;
import com.fmc.erp.order.dto.app.AppCreateOrderDTO;
import com.fmc.erp.order.service.AppOrderService;
import com.fmc.erp.order.vo.app.AppCreateOrderResultVO;
import com.fmc.erp.order.vo.app.AppOrderCountVO;
import com.fmc.erp.order.vo.app.AppOrderDetailVO;
import com.fmc.erp.order.vo.app.AppOrderListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C端订单控制器
 * <p>
 * 面向微信小程序商城客户的订单接口
 * 客户ID从请求头 X-Customer-Id 中获取
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/app/orders")
@RequiredArgsConstructor
@Validated
@Tag(name = "C端订单管理")
public class AppOrderController {

    private final AppOrderService appOrderService;

    /**
     * 创建订单（购物车结算）
     *
     * @param customerId 客户ID（来自请求头 X-Customer-Id）
     * @param dto        创建订单请求
     * @return 创建结果
     */
    @PostMapping
    @Operation(summary = "创建订单（购物车结算）")
    public Result<AppCreateOrderResultVO> createOrder(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Valid @RequestBody AppCreateOrderDTO dto) {
        log.info("C端创建订单，customerId: {}", customerId);
        AppCreateOrderResultVO result = appOrderService.createOrder(customerId, dto);
        return Result.success("下单成功", result);
    }

    /**
     * 查询订单列表（按状态筛选、分页）
     *
     * @param customerId 客户ID（来自请求头 X-Customer-Id）
     * @param status     订单状态（ALL/PENDING/CONFIRMED/DELIVERING/COMPLETED/CANCELLED）
     * @param page       页码，默认1
     * @param size       每页大小，默认10
     * @return 分页订单列表
     */
    @GetMapping
    @Operation(summary = "查询订单列表")
    public Result<PageResult<AppOrderListVO>> pageOrders(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "订单状态：ALL/PENDING/CONFIRMED/DELIVERING/COMPLETED/CANCELLED")
            @RequestParam(value = "status", defaultValue = "ALL") String status,
            @Parameter(description = "页码")
            @RequestParam(value = "page", defaultValue = "1") int page,
            @Parameter(description = "每页大小")
            @RequestParam(value = "size", defaultValue = "10") int size) {
        log.info("C端查询订单列表，customerId: {}, status: {}", customerId, status);
        PageResult<AppOrderListVO> result = appOrderService.pageOrders(customerId, status, page, size);
        return Result.success("查询成功", result);
    }

    /**
     * 查询订单详情
     *
     * @param customerId 客户ID（来自请求头 X-Customer-Id）
     * @param id         订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询订单详情")
    public Result<AppOrderDetailVO> getOrderDetail(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "订单ID")
            @PathVariable Long id) {
        log.info("C端查询订单详情，customerId: {}, orderId: {}", customerId, id);
        AppOrderDetailVO detail = appOrderService.getOrderDetail(customerId, id);
        return Result.success("查询成功", detail);
    }

    /**
     * 取消订单
     *
     * @param customerId 客户ID（来自请求头 X-Customer-Id）
     * @param id         订单ID
     * @param dto        取消请求
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消订单")
    public Result<Void> cancelOrder(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "订单ID")
            @PathVariable Long id,
            @RequestBody AppCancelOrderDTO dto) {
        log.info("C端取消订单，customerId: {}, orderId: {}", customerId, id);
        appOrderService.cancelOrder(customerId, id, dto);
        return Result.success("取消成功", null);
    }

    /**
     * 确认收货
     *
     * @param customerId 客户ID（来自请求头 X-Customer-Id）
     * @param id         订单ID
     * @return 操作结果
     */
    @PostMapping("/{id}/confirm-receipt")
    @Operation(summary = "确认收货")
    public Result<Void> confirmReceipt(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId,
            @Parameter(description = "订单ID")
            @PathVariable Long id) {
        log.info("C端确认收货，customerId: {}, orderId: {}", customerId, id);
        appOrderService.confirmReceipt(customerId, id);
        return Result.success("确认收货成功", null);
    }

    /**
     * 各状态订单数量统计
     *
     * @param customerId 客户ID（来自请求头 X-Customer-Id）
     * @return 各状态数量
     */
    @GetMapping("/count")
    @Operation(summary = "各状态订单数量统计")
    public Result<AppOrderCountVO> countByStatus(
            @Parameter(description = "客户ID", required = true)
            @RequestHeader("X-Customer-Id") Long customerId) {
        log.info("C端统计订单数量，customerId: {}", customerId);
        AppOrderCountVO count = appOrderService.countByStatus(customerId);
        return Result.success("查询成功", count);
    }
}
