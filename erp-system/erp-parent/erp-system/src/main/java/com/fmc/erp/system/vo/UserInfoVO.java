package com.fmc.erp.system.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户信息VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class UserInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户名
     */
    private String username;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 角色编码列表
     */
    private List<String> roles;

    /**
     * 权限编码列表
     */
    private List<String> permissions;

    /**
     * 菜单树
     */
    private List<MenuTreeVO> menus;
}
