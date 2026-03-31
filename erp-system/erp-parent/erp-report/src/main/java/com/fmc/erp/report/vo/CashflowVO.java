package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 现金流VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CashflowVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private CashflowSummaryVO summary;

    /**
     * 经营活动
     */
    private CashflowActivityVO operatingActivities;

    /**
     * 投资活动
     */
    private CashflowActivityVO investingActivities;

    /**
     * 筹资活动
     */
    private CashflowActivityVO financingActivities;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class CashflowSummaryVO {
        private BigDecimal openingBalance;
        private BigDecimal closingBalance;
        private BigDecimal netCashFlow;
    }

    @Data
    public static class CashflowActivityVO {
        private BigDecimal cashInflow;
        private BigDecimal cashOutflow;
        private BigDecimal netCashFlow;
        private List<CashflowDetailVO> details;
    }

    @Data
    public static class CashflowDetailVO {
        private String item;
        private BigDecimal amount;
    }
}
