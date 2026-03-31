package com.fmc.erp.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 库存实体
 * <p>
 * 对应数据库表：wms_inventory
 * 用于管理实时库存信息，支持批次管理，是WMS的核心数据表
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wms_inventory")
public class WmsInventoryEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称（冗余字段）
     */
    private String warehouseName;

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
     * 批次号
     */
    private String batchNo;

    /**
     * 实际库存（物理库存）
     */
    private BigDecimal actualQty;

    /**
     * 预留库存（已确认订单占用）
     */
    private BigDecimal reservedQty;

    /**
     * 冻结库存（盘点中等）
     */
    private BigDecimal frozenQty;

    /**
     * 可用库存（actualQty - reservedQty - frozenQty）
     */
    private BigDecimal availableQty;

    /**
     * 在途库存（调拨中）
     */
    private BigDecimal inTransitQty;

    /**
     * 安全库存（预警下限）
     */
    private BigDecimal minStock;

    /**
     * 最大库存（预警上限）
     */
    private BigDecimal maxStock;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 默认库位编码
     */
    private String locationCode;

    /**
     * 最后入库时间
     */
    private LocalDateTime lastInboundAt;

    /**
     * 最后出库时间
     */
    private LocalDateTime lastOutboundAt;
}
