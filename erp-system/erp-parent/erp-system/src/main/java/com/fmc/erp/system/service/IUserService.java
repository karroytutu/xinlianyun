package com.fmc.erp.system.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.system.dto.ChangePasswordDTO;
import com.fmc.erp.system.dto.ResetPasswordDTO;
import com.fmc.erp.system.dto.UserCreateDTO;
import com.fmc.erp.system.dto.UserQueryDTO;
import com.fmc.erp.system.dto.UserUpdateDTO;
import com.fmc.erp.system.vo.UserDetailVO;
import com.fmc.erp.system.vo.UserVO;

/**
 * 用户服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IUserService {

    /**
     * 分页查询用户
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<UserVO> pageUsers(UserQueryDTO dto);

    /**
     * 根据ID查询用户详情
     *
     * @param id 用户ID
     * @return 用户详情VO
     */
    UserDetailVO getUserById(Long id);

    /**
     * 创建用户
     *
     * @param dto 创建DTO
     */
    void createUser(UserCreateDTO dto);

    /**
     * 更新用户
     *
     * @param dto 更新DTO
     */
    void updateUser(UserUpdateDTO dto);

    /**
     * 删除用户
     *
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 重置密码
     *
     * @param dto 重置密码DTO
     */
    void resetPassword(ResetPasswordDTO dto);

    /**
     * 修改密码
     *
     * @param dto 修改密码DTO
     */
    void changePassword(ChangePasswordDTO dto);

    /**
     * 切换用户状态（启用/禁用）
     *
     * @param id 用户ID
     */
    void toggleUserStatus(Long id);
}
