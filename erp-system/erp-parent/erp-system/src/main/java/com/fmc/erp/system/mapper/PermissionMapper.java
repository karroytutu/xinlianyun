package com.fmc.erp.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.system.entity.PermissionEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface PermissionMapper extends BaseMapper<PermissionEntity> {

    /**
     * 通过角色关联查询用户权限列表
     * <p>
     * 通过 sys_user_role -> sys_role_permission -> sys_permission 多表关联查询
     * </p>
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<PermissionEntity> selectPermissionsByUserId(@Param("userId") Long userId);
}
