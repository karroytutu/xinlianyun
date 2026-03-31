package com.fmc.erp.system.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 权限VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PermissionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    private Long id;

    /**
     * 权限编码
     */
    private String permissionCode;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限类型：1-菜单 2-按钮 3-API
     */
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
    private String apiPath;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;
}
