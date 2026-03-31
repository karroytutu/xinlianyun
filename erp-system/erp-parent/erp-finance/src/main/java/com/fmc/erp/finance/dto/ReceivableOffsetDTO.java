package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 应收账款冲抵DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableOffsetDTO {

    @NotNull(message = "冲抵金额不能为空")
    @DecimalMin(value = "0.01", message = "冲抵金额必须大于0")
    private BigDecimal offsetAmount;

    private Long returnOrderId;

    private String returnOrderNo;

    private String remark;
}
