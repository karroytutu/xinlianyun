package com.fmc.erp.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 权限创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PermissionCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限编码
     */
    @NotBlank(message = "权限编码不能为空")
    @Size(max = 100, message = "权限编码不能超过100个字符")
    private String permissionCode;

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称不能超过100个字符")
    private String permissionName;

    /**
     * 权限类型：1-菜单 2-按钮 3-API
     */
    @NotNull(message = "权限类型不能为空")
    private Integer permissionType;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 关联菜单ID
     */
    private Long menuId;

    /**
     * API路径
     */
    @Size(max = 255, message = "API路径不能超过255个字符")
    private String apiPath;

    /**
     * 排序号
     */
    private Integer sortOrder;
}
