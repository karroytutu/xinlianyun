package com.fmc.erp.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.system.entity.MenuEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface MenuMapper extends BaseMapper<MenuEntity> {

    /**
     * 查询用户有权限的菜单列表
     * <p>
     * 通过 user_role -> role_permission -> permission -> menu 多表关联查询
     * </p>
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<MenuEntity> selectMenusByUserId(@Param("userId") Long userId);
}
