package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 收款单核销DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceiptSettleDTO {

    @NotEmpty(message = "核销明细不能为空")
    private List<ReceiptItemDTO> items;
}
