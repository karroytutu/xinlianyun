package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 应收账款统计VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableStatisticsVO {

    private BigDecimal totalOriginalAmount;
    private BigDecimal totalReceivedAmount;
    private BigDecimal totalRemainingAmount;
    private BigDecimal totalDiscountAmount;
    private Long pendingCount;
    private BigDecimal pendingAmount;
    private Long partialReceivedCount;
    private BigDecimal partialReceivedAmount;
    private Long overdueCount;
    private BigDecimal overdueAmount;
    private Long completedCount;
    private BigDecimal completedAmount;
}
