package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsInventoryReserveItemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存预留明细Mapper接口
 * <p>
 * 提供库存预留明细数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsInventoryReserveItemMapper extends BaseMapper<WmsInventoryReserveItemEntity> {

    /**
     * 根据预留ID查询明细列表
     *
     * @param reserveId 预留ID
     * @return 库存预留明细列表
     */
    List<WmsInventoryReserveItemEntity> selectByReserveId(@Param("reserveId") Long reserveId);
}
