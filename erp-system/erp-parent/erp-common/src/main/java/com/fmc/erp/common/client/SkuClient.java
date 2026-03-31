package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.SkuDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * SKU信息 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "skuClient")
public interface SkuClient {

    /**
     * 根据ID查询SKU信息
     *
     * @param id SKU ID
     * @return SKU信息
     */
    @GetMapping("/basics/internal/skus/{id}")
    Result<SkuDTO> getSkuById(@PathVariable("id") Long id);

    /**
     * 批量查询SKU信息
     *
     * @param ids SKU ID列表
     * @return SKU信息列表
     */
    @PostMapping("/basics/internal/skus/batch")
    Result<List<SkuDTO>> getSkuByIds(@RequestBody List<Long> ids);
}
