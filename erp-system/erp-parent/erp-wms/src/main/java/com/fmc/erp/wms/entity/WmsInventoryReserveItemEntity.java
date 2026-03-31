package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 库存预留明细实体
 * <p>
 * 对应数据库表：wms_inventory_reserve_item
 * 用于管理预留的SKU明细信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_inventory_reserve_item")
public class WmsInventoryReserveItemEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 预留ID
     */
    private Long reserveId;

    /**
     * 预留单号（冗余字段）
     */
    private String reserveNo;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码（冗余字段）
     */
    private String skuCode;

    /**
     * SKU名称（冗余字段）
     */
    private String skuName;

    /**
     * 预留数量
     */
    private BigDecimal reservedQty;

    /**
     * 已扣减数量
     */
    private BigDecimal deductedQty;

    /**
     * 已释放数量
     */
    private BigDecimal releasedQty;

    /**
     * 批次号
     */
    private String batchNo;
}
