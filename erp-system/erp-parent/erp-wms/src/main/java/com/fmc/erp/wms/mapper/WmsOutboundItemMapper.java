package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsOutboundItemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 出库单明细Mapper接口
 * <p>
 * 提供出库单明细数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsOutboundItemMapper extends BaseMapper<WmsOutboundItemEntity> {

    /**
     * 根据出库单ID查询明细列表
     *
     * @param outboundId 出库单ID
     * @return 出库单明细列表
     */
    List<WmsOutboundItemEntity> selectByOutboundId(@Param("outboundId") Long outboundId);
}
