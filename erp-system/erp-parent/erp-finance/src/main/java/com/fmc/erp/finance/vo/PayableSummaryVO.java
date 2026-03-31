package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 供应商应付汇总VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PayableSummaryVO {

    private Long supplierId;
    private BigDecimal totalPayableAmount;
    private BigDecimal totalPaidAmount;
    private BigDecimal totalRemainingAmount;
    private BigDecimal overdueAmount;
    private Long pendingCount;
    private Long overdueCount;
}
