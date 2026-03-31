package com.fmc.erp.system.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 权限树VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PermissionTreeVO extends PermissionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 子权限列表
     */
    private List<PermissionTreeVO> children;
}
