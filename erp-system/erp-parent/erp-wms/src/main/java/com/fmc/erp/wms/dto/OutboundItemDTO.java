package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 出库明细DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OutboundItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空")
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
    @NotNull(message = "需求数量不能为空")
    private BigDecimal quantity;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 备注
     */
    private String remark;
}
