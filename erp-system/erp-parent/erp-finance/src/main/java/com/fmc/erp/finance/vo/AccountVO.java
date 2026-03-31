package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 财务账户VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AccountVO {

    private String id;
    private String accountCode;
    private String accountName;
    private Integer accountType;
    private String accountTypeName;
    private String bankName;
    private String bankAccount;
    private String currency;
    private BigDecimal balance;
    private Integer status;
    private String statusName;
    private Integer isDefault;
    private String remark;
    private LocalDateTime createdAt;
}
