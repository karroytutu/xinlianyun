package com.fmc.erp.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.system.entity.UserRoleEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户角色关联Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRoleEntity> {
    // 基本 CRUD 由 BaseMapper 提供，无需自定义方法
}
