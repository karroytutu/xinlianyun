package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.ProductDTO;
import com.fmc.erp.common.dto.basics.SkuDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 商品信息 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "productClient")
public interface ProductClient {

    /**
     * 根据ID查询商品信息
     *
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/basics/internal/products/{id}")
    Result<ProductDTO> getProductById(@PathVariable("id") Long id);

    /**
     * 批量查询商品信息
     *
     * @param ids 商品ID列表
     * @return 商品信息列表
     */
    @PostMapping("/basics/internal/products/batch")
    Result<List<ProductDTO>> getProductsByIds(@RequestBody List<Long> ids);

    /**
     * 查询商品的SKU列表
     *
     * @param id 商品ID
     * @return SKU列表
     */
    @GetMapping("/basics/internal/products/{id}/skus")
    Result<List<SkuDTO>> getSkuListByProductId(@PathVariable("id") Long id);
}
