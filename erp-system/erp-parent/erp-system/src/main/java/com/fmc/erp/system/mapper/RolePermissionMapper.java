package com.fmc.erp.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.system.entity.RolePermissionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色权限关联Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface RolePermissionMapper extends BaseMapper<RolePermissionEntity> {
    // 基本 CRUD 由 BaseMapper 提供，无需自定义方法
}
