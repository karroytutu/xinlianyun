package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单完成率VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderCompletionVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private CompletionSummaryVO summary;

    /**
     * 按状态分布
     */
    private List<StatusDataVO> byStatus;

    /**
     * 趋势数据
     */
    private List<TrendItemVO> trend;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class CompletionSummaryVO {
        private Integer totalOrders;
        private Integer completedOrders;
        private Integer cancelledOrders;
        private Integer pendingOrders;
        private BigDecimal completionRate;
        private BigDecimal cancelRate;
    }

    @Data
    public static class StatusDataVO {
        private String status;
        private Integer count;
        private BigDecimal percentage;
    }

    @Data
    public static class TrendItemVO {
        private String date;
        private Integer total;
        private Integer completed;
        private BigDecimal rate;
    }
}
