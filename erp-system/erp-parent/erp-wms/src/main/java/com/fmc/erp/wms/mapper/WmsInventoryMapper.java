package com.fmc.erp.wms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.wms.entity.WmsInventoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存Mapper接口
 * <p>
 * 提供库存数据访问操作，继承MyBatis-Plus的BaseMapper
 * 自动拥有：插入、更新、删除、查询单条、查询列表、分页查询等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface WmsInventoryMapper extends BaseMapper<WmsInventoryEntity> {

    /**
     * 根据仓库ID、SKU ID和批次号查询库存
     *
     * @param warehouseId 仓库ID
     * @param skuId       SKU ID
     * @param batchNo     批次号
     * @return 库存实体
     */
    WmsInventoryEntity selectByWarehouseSkuBatch(@Param("warehouseId") Long warehouseId,
                                                  @Param("skuId") Long skuId,
                                                  @Param("batchNo") String batchNo);

    /**
     * 查询库存预警列表
     * <p>
     * 查询条件：
     * 1. 可用库存 < 安全库存（库存不足预警）
     * 2. 实际库存 > 最大库存且最大库存 > 0（库存超上限预警）
     * </p>
     *
     * @param warehouseId 仓库ID（可选，为null时查询所有仓库）
     * @return 预警库存列表
     */
    List<WmsInventoryEntity> selectAlertInventory(@Param("warehouseId") Long warehouseId);

    /**
     * 乐观锁更新库存数量
     * <p>
     * 使用乐观锁机制更新库存，同时更新version字段
     * 返回影响行数，0表示更新失败（version不匹配或记录不存在）
     * </p>
     *
     * @param id           库存ID
     * @param actualQty    实际库存
     * @param reservedQty  预留库存
     * @param frozenQty    冻结库存
     * @param availableQty 可用库存
     * @param version      版本号（乐观锁）
     * @return 影响行数（0表示更新失败，1表示更新成功）
     */
    int updateInventoryQty(@Param("id") Long id,
                           @Param("actualQty") BigDecimal actualQty,
                           @Param("reservedQty") BigDecimal reservedQty,
                           @Param("frozenQty") BigDecimal frozenQty,
                           @Param("availableQty") BigDecimal availableQty,
                           @Param("version") Long version);
}
