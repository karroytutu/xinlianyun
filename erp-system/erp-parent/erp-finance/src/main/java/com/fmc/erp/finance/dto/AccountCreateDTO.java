package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 账户创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AccountCreateDTO {

    @NotBlank(message = "账户编码不能为空")
    private String accountCode;

    @NotBlank(message = "账户名称不能为空")
    private String accountName;

    @NotNull(message = "账户类型不能为空")
    private Integer accountType;

    private String bankName;

    private String bankAccount;

    private String currency;

    private BigDecimal balance;

    private String remark;
}
