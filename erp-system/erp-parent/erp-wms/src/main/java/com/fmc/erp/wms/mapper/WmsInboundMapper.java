package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsInboundEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入库单Mapper接口
 * <p>
 * 提供入库单数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsInboundMapper extends BaseMapper<WmsInboundEntity> {

}
