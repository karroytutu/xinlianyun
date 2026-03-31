package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 付款确认DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentPayDTO {

    @NotNull(message = "付款日期不能为空")
    private String paymentDate;

    @NotNull(message = "付款账户ID不能为空")
    private Long accountId;
}
