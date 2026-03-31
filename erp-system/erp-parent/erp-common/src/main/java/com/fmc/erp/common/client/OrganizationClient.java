package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.basics.OrganizationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 组织信息 Feign Client
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "basics-svc", contextId = "organizationClient")
public interface OrganizationClient {

    /**
     * 根据ID查询组织信息
     *
     * @param id 组织ID
     * @return 组织信息
     */
    @GetMapping("/basics/internal/organizations/{id}")
    Result<OrganizationDTO> getOrganizationById(@PathVariable("id") Long id);

    /**
     * 查询组织树
     *
     * @return 组织树列表
     */
    @GetMapping("/basics/internal/organizations/tree")
    Result<List<OrganizationDTO>> getOrganizationTree();
}
