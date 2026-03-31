package com.fmc.erp.finance.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 基础资料服务 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "financeBasicsClient")
public interface BasicsClient {

    /**
     * 查询供应商信息
     *
     * @param id 供应商ID
     * @return 供应商信息
     */
    @GetMapping("/basics/internal/suppliers/{id}")
    Result<Object> getSupplierById(@PathVariable("id") Long id);

    /**
     * 查询商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/basics/internal/products/{id}")
    Result<Object> getProductById(@PathVariable("id") Long id);
}
