package com.fmc.erp.system.service;

import com.fmc.erp.system.dto.MenuCreateDTO;
import com.fmc.erp.system.dto.MenuUpdateDTO;
import com.fmc.erp.system.vo.MenuTreeVO;
import com.fmc.erp.system.vo.MenuVO;

import java.util.List;

/**
 * 菜单服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IMenuService {

    /**
     * 查询完整菜单树
     *
     * @return 菜单树列表
     */
    List<MenuTreeVO> getMenuTree();

    /**
     * 查询用户有权限的菜单树
     *
     * @param userId 用户ID
     * @return 菜单树列表
     */
    List<MenuTreeVO> getUserMenuTree(Long userId);

    /**
     * 创建菜单
     *
     * @param dto 菜单创建DTO
     * @return 创建后的菜单信息
     */
    MenuVO createMenu(MenuCreateDTO dto);

    /**
     * 更新菜单
     *
     * @param dto 菜单更新DTO
     * @return 更新后的菜单信息
     */
    MenuVO updateMenu(MenuUpdateDTO dto);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     */
    void deleteMenu(Long id);
}
