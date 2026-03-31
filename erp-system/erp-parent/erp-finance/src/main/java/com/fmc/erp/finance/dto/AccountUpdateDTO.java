package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 账户更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AccountUpdateDTO {

    @NotNull(message = "账户ID不能为空")
    private Long id;

    @NotBlank(message = "账户名称不能为空")
    private String accountName;

    private String bankName;

    private String bankAccount;

    private String currency;

    private BigDecimal balance;

    private String remark;
}
