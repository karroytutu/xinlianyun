package com.fmc.erp.wms.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 出库单明细VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OutboundItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long id;

    /**
     * 出库单ID
     */
    private Long outboundId;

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
     * 单位
     */
    private String unit;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 需求数量
     */
    private BigDecimal quantity;

    /**
     * 已拣货数量
     */
    private BigDecimal pickedQty;

    /**
     * 已发货数量
     */
    private BigDecimal shippedQty;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 备注
     */
    private String remark;
}
