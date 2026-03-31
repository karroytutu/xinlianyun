package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 付款单核销DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentSettleDTO {

    @NotEmpty(message = "核销明细不能为空")
    private List<PaymentItemDTO> items;
}
