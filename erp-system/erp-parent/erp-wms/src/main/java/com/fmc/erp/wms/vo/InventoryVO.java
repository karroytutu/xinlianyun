package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 库存VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 库存ID
     */
    private Long id;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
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
     * 预留库存
     */
    private BigDecimal reservedQty;

    /**
     * 冻结库存
     */
    private BigDecimal frozenQty;

    /**
     * 可用库存
     */
    private BigDecimal availableQty;

    /**
     * 在途库存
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
     * 库位编码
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

    /**
     * 预警状态（计算字段：正常/偏低/偏高）
     */
    private String alertStatus;
}
