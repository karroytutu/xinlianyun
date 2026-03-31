package com.fmc.erp.crm.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.system.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 系统服务内部调用 Feign Client
 * <p>
 * 用于CRM服务调用系统服务的用户信息等接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "system-svc", contextId = "systemInternalClient")
public interface SystemInternalClient {

    /**
     * 根据用户ID查询用户信息
     * <p>
     * 用于验证销售员是否存在，获取销售员姓名等
     * </p>
     *
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/system/internal/users/{id}")
    Result<UserDTO> getUserById(@PathVariable("id") Long id);
}
