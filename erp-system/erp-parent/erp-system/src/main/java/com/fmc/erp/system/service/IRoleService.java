package com.fmc.erp.system.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.system.dto.RoleCreateDTO;
import com.fmc.erp.system.dto.RolePermissionDTO;
import com.fmc.erp.system.dto.RoleQueryDTO;
import com.fmc.erp.system.dto.RoleUpdateDTO;
import com.fmc.erp.system.vo.RoleDetailVO;
import com.fmc.erp.system.vo.RoleVO;
import com.fmc.erp.system.vo.UserVO;

import java.util.List;

/**
 * 角色服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IRoleService {

    /**
     * 分页查询角色
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<RoleVO> pageRoles(RoleQueryDTO query);

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色详情（包含权限列表）
     */
    RoleDetailVO getRoleById(Long id);

    /**
     * 创建角色
     *
     * @param dto 角色创建DTO
     * @return 创建后的角色信息
     */
    RoleVO createRole(RoleCreateDTO dto);

    /**
     * 更新角色
     *
     * @param dto 角色更新DTO
     * @return 更新后的角色信息
     */
    RoleVO updateRole(RoleUpdateDTO dto);

    /**
     * 删除角色（软删除）
     *
     * @param id 角色ID
     */
    void deleteRole(Long id);

    /**
     * 为角色分配权限
     *
     * @param dto 角色权限分配DTO
     */
    void assignPermissions(RolePermissionDTO dto);

    /**
     * 查询角色下的用户列表
     *
     * @param roleId 角色ID
     * @return 用户列表
     */
    List<UserVO> listRoleUsers(Long roleId);
}
