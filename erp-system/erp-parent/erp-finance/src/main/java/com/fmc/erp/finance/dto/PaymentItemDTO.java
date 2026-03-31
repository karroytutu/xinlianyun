package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 付款单核销明细DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentItemDTO {

    @NotNull(message = "应付账款ID不能为空")
    private Long payableId;

    @NotNull(message = "核销金额不能为空")
    @DecimalMin(value = "0.01", message = "核销金额必须大于0")
    private BigDecimal settlementAmount;

    private BigDecimal discountAmount;
}
