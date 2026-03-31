package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Dashboard VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DashboardVO {

    /**
     * 报表日期
     */
    private String reportDate;

    /**
     * 销售指标
     */
    private SalesMetricsVO sales;

    /**
     * 库存指标
     */
    private InventoryMetricsVO inventory;

    /**
     * 财务指标
     */
    private FinanceMetricsVO finance;

    /**
     * 配送指标
     */
    private DeliveryMetricsVO delivery;

    /**
     * 趋势数据
     */
    private Map<String, List<TrendDataVO>> trends;

    /**
     * 生成时间
     */
    private LocalDateTime generatedAt;

    @Data
    public static class SalesMetricsVO {
        private BigDecimal todayAmount;
        private Integer todayOrders;
        private BigDecimal monthAmount;
        private BigDecimal monthGrowth;
        private BigDecimal targetCompletion;
    }

    @Data
    public static class InventoryMetricsVO {
        private Integer totalSkus;
        private BigDecimal totalAmount;
        private Integer alertCount;
        private BigDecimal turnoverRate;
    }

    @Data
    public static class FinanceMetricsVO {
        private BigDecimal receivable;
        private BigDecimal payable;
        private BigDecimal todayCollection;
        private BigDecimal todayPayment;
    }

    @Data
    public static class DeliveryMetricsVO {
        private Integer pendingOrders;
        private Integer inTransitOrders;
        private Integer todayDelivered;
        private BigDecimal avgDeliveryTime;
    }

    @Data
    public static class TrendDataVO {
        private String date;
        private BigDecimal amount;
        private Integer count;
    }
}
