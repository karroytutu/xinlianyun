package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 库存调整DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryAdjustDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 仓库ID
     */
    @NotNull(message = "仓库ID不能为空")
    private Long warehouseId;

    /**
     * SKU ID
     */
    @NotNull(message = "SKU ID不能为空")
    private Long skuId;

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 调整数量（正数增加，负数减少）
     */
    @NotNull(message = "调整数量不能为空")
    private BigDecimal adjustQty;

    /**
     * 调整原因
     */
    @NotBlank(message = "调整原因不能为空")
    private String reason;
}
