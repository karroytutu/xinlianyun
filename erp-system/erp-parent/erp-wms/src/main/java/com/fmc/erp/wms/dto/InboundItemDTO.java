package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 入库明细DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InboundItemDTO implements Serializable {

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
     * 生产日期
     */
    private LocalDate productionDate;

    /**
     * 有效期至
     */
    private LocalDate expiryDate;

    /**
     * 预期数量
     */
    @NotNull(message = "预期数量不能为空")
    private BigDecimal expectQty;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 库位编码
     */
    private String locationCode;

    /**
     * 备注
     */
    private String remark;
}
