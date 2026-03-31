package com.fmc.erp.system.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 角色详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class RoleDetailVO extends RoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限列表
     */
    private List<PermissionVO> permissions;
}
