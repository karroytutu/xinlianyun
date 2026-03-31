package com.fmc.erp.finance.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 订单服务 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "order-svc", contextId = "financeOrderClient")
public interface OrderClient {

    /**
     * 查询订单信息
     *
     * @param id 订单ID
     * @return 订单信息
     */
    @GetMapping("/order/internal/orders/{id}")
    Result<Object> getOrderById(@PathVariable("id") Long id);
}
