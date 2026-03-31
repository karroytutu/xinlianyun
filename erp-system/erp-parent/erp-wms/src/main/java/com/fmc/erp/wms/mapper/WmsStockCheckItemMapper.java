package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsStockCheckItemEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存盘点明细Mapper接口
 * <p>
 * 提供库存盘点明细数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsStockCheckItemMapper extends BaseMapper<WmsStockCheckItemEntity> {

    /**
     * 根据盘点单ID查询明细列表
     *
     * @param checkId 盘点单ID
     * @return 盘点明细列表
     */
    List<WmsStockCheckItemEntity> selectByCheckId(@Param("checkId") Long checkId);

    /**
     * 统计未盘点明细数量
     *
     * @param checkId 盘点单ID
     * @return 未盘点明细数量
     */
    int countUncheckedItems(@Param("checkId") Long checkId);
}
