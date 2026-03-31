package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.WarehouseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 仓库信息 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "warehouseClient")
public interface WarehouseClient {

    /**
     * 根据ID查询仓库信息
     *
     * @param id 仓库ID
     * @return 仓库信息
     */
    @GetMapping("/basics/internal/warehouses/{id}")
    Result<WarehouseDTO> getWarehouseById(@PathVariable("id") Long id);

    /**
     * 批量查询仓库信息
     *
     * @param ids 仓库ID列表
     * @return 仓库信息列表
     */
    @PostMapping("/basics/internal/warehouses/batch")
    Result<List<WarehouseDTO>> getWarehouseByIds(@RequestBody List<Long> ids);
}
