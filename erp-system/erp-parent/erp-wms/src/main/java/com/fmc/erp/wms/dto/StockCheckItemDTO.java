package com.fmc.erp.wms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 盘点明细DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class StockCheckItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 盘点明细ID
     */
    @NotNull(message = "盘点明细ID不能为空")
    private Long itemId;

    /**
     * 实盘数量
     */
    @NotNull(message = "实盘数量不能为空")
    @DecimalMin(value = "0", message = "实盘数量不能小于0")
    private BigDecimal actualQty;

    /**
     * 备注
     */
    private String remark;
}
