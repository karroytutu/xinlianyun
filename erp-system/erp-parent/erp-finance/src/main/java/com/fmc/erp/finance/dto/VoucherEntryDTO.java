package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 凭证分录DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VoucherEntryDTO {

    @NotBlank(message = "科目编码不能为空")
    private String accountCode;

    @NotBlank(message = "科目名称不能为空")
    private String accountName;

    @NotNull(message = "借方金额不能为空")
    private BigDecimal debitAmount;

    @NotNull(message = "贷方金额不能为空")
    private BigDecimal creditAmount;

    private Long customerId;

    private Long supplierId;

    private String description;
}
