package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 应付账款统计VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PayableStatisticsVO {

    private BigDecimal totalOriginalAmount;
    private BigDecimal totalPaidAmount;
    private BigDecimal totalRemainingAmount;
    private BigDecimal totalDiscountAmount;
    private Long pendingCount;
    private BigDecimal pendingAmount;
    private Long partialPaidCount;
    private BigDecimal partialPaidAmount;
    private Long overdueCount;
    private BigDecimal overdueAmount;
    private Long completedCount;
    private BigDecimal completedAmount;
}
