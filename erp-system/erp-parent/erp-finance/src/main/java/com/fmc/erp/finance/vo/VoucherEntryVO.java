package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 凭证分录VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VoucherEntryVO {

    private String id;
    private Integer entryNo;
    private String accountCode;
    private String accountName;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private String currency;
    private BigDecimal exchangeRate;
    private BigDecimal originalAmount;
    private Long customerId;
    private Long supplierId;
    private String description;
}
