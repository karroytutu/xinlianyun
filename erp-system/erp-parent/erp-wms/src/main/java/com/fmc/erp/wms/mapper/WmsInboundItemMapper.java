package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsInboundItemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 入库单明细Mapper接口
 * <p>
 * 提供入库单明细数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsInboundItemMapper extends BaseMapper<WmsInboundItemEntity> {

    /**
     * 根据入库单ID查询明细列表
     *
     * @param inboundId 入库单ID
     * @return 入库单明细列表
     */
    List<WmsInboundItemEntity> selectByInboundId(@Param("inboundId") Long inboundId);
}
