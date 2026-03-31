package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.order.OrderStatusUpdateDTO;
import com.fmc.erp.common.dto.order.SalesOrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 订单服务 Feign Client
 * <p>
 * 提供订单查询、状态更新等接口，供其他微服务调用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "order-svc", contextId = "orderClient")
public interface OrderClient {

    /**
     * 根据ID查询销售订单
     *
     * @param id 订单ID
     * @return 订单信息
     */
    @GetMapping("/order/internal/v1/sales-orders/{id}")
    Result<SalesOrderDTO> getOrderById(@PathVariable("id") Long id);

    /**
     * 查询订单明细
     *
     * @param id 订单ID
     * @return 订单明细列表
     */
    @GetMapping("/order/internal/v1/sales-orders/{id}/items")
    Result<List<SalesOrderDTO.OrderItemDTO>> getOrderItems(@PathVariable("id") Long id);

    /**
     * 更新订单状态
     *
     * @param id      订单ID
     * @param request 状态更新请求
     * @return 操作结果
     */
    @PutMapping("/order/internal/v1/sales-orders/{id}/status")
    Result<Boolean> updateOrderStatus(@PathVariable("id") Long id, @RequestBody OrderStatusUpdateDTO request);

    /**
     * 更新订单配送状态
     *
     * @param id     订单ID
     * @param status 配送状态
     * @return 操作结果
     */
    @PutMapping("/order/internal/v1/sales-orders/{id}/delivery-status")
    Result<Boolean> updateDeliveryStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status);
}
