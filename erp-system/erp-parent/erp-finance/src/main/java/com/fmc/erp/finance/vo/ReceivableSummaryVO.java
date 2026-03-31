package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 客户应收汇总VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableSummaryVO {

    private Long customerId;
    private BigDecimal totalReceivableAmount;
    private BigDecimal totalReceivedAmount;
    private BigDecimal totalRemainingAmount;
    private BigDecimal overdueAmount;
    private Long pendingCount;
    private Long overdueCount;
}
