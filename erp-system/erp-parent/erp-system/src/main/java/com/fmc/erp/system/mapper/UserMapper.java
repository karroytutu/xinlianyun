package com.fmc.erp.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.system.entity.UserEntity;
import com.fmc.erp.system.vo.UserDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

    /**
     * 查询用户详情（含角色列表）
     *
     * @param id 用户ID
     * @return 用户详情
     */
    UserDetailVO selectUserDetailById(@Param("id") Long id);

    /**
     * 查询用户所有权限编码
     * <p>
     * 通过 user_role -> role_permission -> permission 三表关联查询
     * </p>
     *
     * @param userId 用户ID
     * @return 权限编码列表
     */
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的角色ID列表
     *
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
