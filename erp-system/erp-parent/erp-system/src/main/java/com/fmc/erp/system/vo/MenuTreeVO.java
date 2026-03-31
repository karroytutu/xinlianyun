package com.fmc.erp.system.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * 菜单树VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MenuTreeVO extends MenuVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 子菜单列表
     */
    private List<MenuTreeVO> children;
}
