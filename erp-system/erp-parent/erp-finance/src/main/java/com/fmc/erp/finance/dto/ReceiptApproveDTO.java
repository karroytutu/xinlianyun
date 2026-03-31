package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收款单审核DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceiptApproveDTO {

    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    private String remark;
}
