package com.fmc.erp.finance.client;

import com.fmc.erp.common.domain.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * CRM服务 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "crm-svc", contextId = "financeCrmClient")
public interface CrmClient {

    /**
     * 查询客户信息
     *
     * @param id 客户ID
     * @return 客户信息
     */
    @GetMapping("/crm/internal/customers/{id}")
    Result<Object> getCustomerById(@PathVariable("id") Long id);

    /**
     * 查询客户信用额度
     *
     * @param id 客户ID
     * @return 信用额度信息
     */
    @GetMapping("/crm/internal/customers/{id}/credit")
    Result<Object> getCustomerCredit(@PathVariable("id") Long id);
}
