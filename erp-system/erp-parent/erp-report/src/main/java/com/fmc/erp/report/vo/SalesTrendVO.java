package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售趋势VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesTrendVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 粒度
     */
    private String granularity;

    /**
     * 趋势数据
     */
    private List<TrendItemVO> trend;

    /**
     * 对比数据
     */
    private ComparisonVO comparison;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class TrendItemVO {
        private String date;
        private Integer orderCount;
        private BigDecimal amount;
        private BigDecimal quantity;
    }

    @Data
    public static class ComparisonVO {
        private PeriodDataVO currentPeriod;
        private PeriodDataVO previousPeriod;
        private BigDecimal growthRate;
    }

    @Data
    public static class PeriodDataVO {
        private BigDecimal totalAmount;
        private Integer orderCount;
    }
}
