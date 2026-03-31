package com.fmc.erp.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 菜单创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class MenuCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单编码
     */
    @NotBlank(message = "菜单编码不能为空")
    @Size(max = 50, message = "菜单编码不能超过50个字符")
    private String menuCode;

    /**
     * 菜单名称
     */
    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称不能超过50个字符")
    private String menuName;

    /**
     * 菜单类型：1-目录 2-菜单 3-按钮
     */
    @NotNull(message = "菜单类型不能为空")
    private Integer menuType;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 路由路径
     */
    @Size(max = 255, message = "路由路径不能超过255个字符")
    private String path;

    /**
     * 组件路径
     */
    @Size(max = 255, message = "组件路径不能超过255个字符")
    private String component;

    /**
     * 图标名称
     */
    @Size(max = 100, message = "图标名称不能超过100个字符")
    private String icon;

    /**
     * 关联权限编码
     */
    @Size(max = 100, message = "权限编码不能超过100个字符")
    private String permissionCode;

    /**
     * 排序号
     */
    private Integer sortOrder;

    /**
     * 是否可见：1-是 0-否
     */
    private Integer visible;

    /**
     * 是否外链：1-是 0-否
     */
    private Integer isExternal;

    /**
     * 是否缓存：1-是 0-否
     */
    private Integer isCached;
}
