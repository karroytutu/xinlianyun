package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 应收账龄VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableAgingVO {

    /**
     * 截止日期
     */
    private String asOfDate;

    /**
     * 汇总数据
     */
    private AgingSummaryVO summary;

    /**
     * 账龄分布
     */
    private List<AgingDistributionVO> agingDistribution;

    /**
     * 逾期排行
     */
    private List<TopOverdueVO> topOverdue;

    @Data
    public static class AgingSummaryVO {
        private BigDecimal totalReceivable;
        private Integer customerCount;
        private BigDecimal overdueAmount;
        private BigDecimal overdueRate;
    }

    @Data
    public static class AgingDistributionVO {
        private String range;
        private BigDecimal amount;
        private BigDecimal percentage;
        private Integer customerCount;
    }

    @Data
    public static class TopOverdueVO {
        private Long customerId;
        private String customerName;
        private BigDecimal totalReceivable;
        private BigDecimal overdueAmount;
        private Integer overdueDays;
        private LocalDate lastPaymentDate;
    }
}
