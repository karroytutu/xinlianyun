package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 应收统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableStatisticsDTO {

    /**
     * 应收总额
     */
    private BigDecimal totalReceivable;

    /**
     * 客户数量
     */
    private Integer customerCount;

    /**
     * 逾期金额
     */
    private BigDecimal overdueAmount;

    /**
     * 逾期率
     */
    private BigDecimal overdueRate;

    /**
     * 今日收款
     */
    private BigDecimal todayCollection;

    /**
     * 账龄分布
     */
    private List<AgingDistributionDTO> agingDistribution;

    /**
     * 逾期排行
     */
    private List<TopOverdueDTO> topOverdue;

    @Data
    public static class AgingDistributionDTO {
        private String range;
        private BigDecimal amount;
        private BigDecimal percentage;
        private Integer customerCount;
    }

    @Data
    public static class TopOverdueDTO {
        private Long customerId;
        private String customerName;
        private BigDecimal totalReceivable;
        private BigDecimal overdueAmount;
        private Integer overdueDays;
        private LocalDate lastPaymentDate;
    }
}
