package com.fmc.erp.finance.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 仓储服务 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "wms-svc", contextId = "financeWmsClient")
public interface WmsClient {

    /**
     * 查询入库单信息
     *
     * @param id 入库单ID
     * @return 入库单信息
     */
    @GetMapping("/wms/internal/inbounds/{id}")
    Result<Object> getInboundById(@PathVariable("id") Long id);

    /**
     * 查询出库单信息
     *
     * @param id 出库单ID
     * @return 出库单信息
     */
    @GetMapping("/wms/internal/outbounds/{id}")
    Result<Object> getOutboundById(@PathVariable("id") Long id);
}
