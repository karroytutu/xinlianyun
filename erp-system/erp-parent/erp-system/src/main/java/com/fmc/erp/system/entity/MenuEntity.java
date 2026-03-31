package com.fmc.erp.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单实体
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class MenuEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 菜单编码
     */
    private String menuCode;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 菜单类型：1-目录 2-菜单 3-按钮
     */
    private Integer menuType;

    /**
     * 父菜单ID
     */
    private Long parentId;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 组件路径
     */
    private String component;

    /**
     * 图标名称
     */
    private String icon;

    /**
     * 关联权限编码
     */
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
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    /**
     * 是否外链：1-是 0-否
     */
    private Integer isExternal;

    /**
     * 是否缓存：1-是 0-否
     */
    private Integer isCached;

    /**
     * 备注
     */
    private String remark;
}
