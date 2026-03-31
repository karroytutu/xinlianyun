package com.fmc.erp.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 角色权限分配DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class RolePermissionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 角色ID
     */
    @NotNull(message = "角色ID不能为空")
    private Long roleId;

    /**
     * 权限ID列表
     */
    private List<Long> permissionIds;
}
