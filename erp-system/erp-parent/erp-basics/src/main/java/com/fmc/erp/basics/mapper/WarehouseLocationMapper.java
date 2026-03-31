package com.fmc.erp.basics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.basics.entity.WarehouseLocationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 仓库库位Mapper接口
 * <p>
 * 提供仓库库位数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WarehouseLocationMapper extends BaseMapper<WarehouseLocationEntity> {

}
