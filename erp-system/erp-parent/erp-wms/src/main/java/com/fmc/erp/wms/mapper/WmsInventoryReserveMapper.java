package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsInventoryReserveEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 库存预留Mapper接口
 * <p>
 * 提供库存预留数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsInventoryReserveMapper extends BaseMapper<WmsInventoryReserveEntity> {

    /**
     * 根据订单ID查询库存预留记录
     *
     * @param orderId 订单ID
     * @return 库存预留实体
     */
    WmsInventoryReserveEntity selectByOrderId(@Param("orderId") Long orderId);
}
