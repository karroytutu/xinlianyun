package com.fmc.erp.system.service;

import com.fmc.erp.system.dto.PermissionCreateDTO;
import com.fmc.erp.system.dto.PermissionUpdateDTO;
import com.fmc.erp.system.vo.PermissionTreeVO;
import com.fmc.erp.system.vo.PermissionVO;

import java.util.List;

/**
 * 权限服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IPermissionService {

    /**
     * 查询权限树
     *
     * @return 权限树列表
     */
    List<PermissionTreeVO> getPermissionTree();

    /**
     * 创建权限
     *
     * @param dto 权限创建DTO
     * @return 创建后的权限信息
     */
    PermissionVO createPermission(PermissionCreateDTO dto);

    /**
     * 更新权限
     *
     * @param dto 权限更新DTO
     * @return 更新后的权限信息
     */
    PermissionVO updatePermission(PermissionUpdateDTO dto);

    /**
     * 删除权限
     *
     * @param id 权限ID
     */
    void deletePermission(Long id);

    /**
     * 查询用户的权限编码列表
     *
     * @param userId 用户ID
     * @return 权限编码列表
     */
    List<String> getUserPermissions(Long userId);

    /**
     * 校验用户是否拥有指定权限
     *
     * @param userId         用户ID
     * @param permissionCode 权限编码
     * @return true-有权限，false-无权限
     */
    boolean checkPermission(Long userId, String permissionCode);
}
