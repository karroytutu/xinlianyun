package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.SupplierDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 供应商信息 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "supplierClient")
public interface SupplierClient {

    /**
     * 根据ID查询供应商信息
     *
     * @param id 供应商ID
     * @return 供应商信息
     */
    @GetMapping("/basics/internal/suppliers/{id}")
    Result<SupplierDTO> getSupplierById(@PathVariable("id") Long id);
}
