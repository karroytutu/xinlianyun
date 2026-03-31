package com.fmc.erp.system.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class RoleQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 角色编码
     */
    private String roleCode;

    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;
}
