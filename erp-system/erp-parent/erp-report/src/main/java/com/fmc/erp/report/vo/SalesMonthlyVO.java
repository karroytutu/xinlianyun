package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售月报VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesMonthlyVO {

    /**
     * 报表月份
     */
    private String reportMonth;

    /**
     * 汇总数据
     */
    private MonthlySummaryVO summary;

    /**
     * 按周数据
     */
    private List<WeeklyDataVO> byWeek;

    /**
     * 按销售员数据
     */
    private List<SalespersonDataVO> bySalesperson;

    /**
     * 热门客户
     */
    private List<TopCustomerVO> topCustomers;

    /**
     * 热门商品
     */
    private List<TopProductVO> topProducts;

    @Data
    public static class MonthlySummaryVO {
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal totalQuantity;
        private Integer customerCount;
        private BigDecimal avgOrderAmount;
        private BigDecimal growthRate;
    }

    @Data
    public static class WeeklyDataVO {
        private Integer week;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class SalespersonDataVO {
        private Long salespersonId;
        private String salespersonName;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class TopCustomerVO {
        private Long customerId;
        private String customerName;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class TopProductVO {
        private Long productId;
        private String productName;
        private BigDecimal quantity;
        private BigDecimal amount;
    }
}
