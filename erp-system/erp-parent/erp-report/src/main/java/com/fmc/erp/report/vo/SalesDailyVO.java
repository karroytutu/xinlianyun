package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售日报VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesDailyVO {

    /**
     * 报表日期
     */
    private String reportDate;

    /**
     * 汇总数据
     */
    private SalesSummaryVO summary;

    /**
     * 按小时数据
     */
    private List<HourlyDataVO> byHour;

    /**
     * 按客户数据
     */
    private List<CustomerDataVO> byCustomer;

    /**
     * 热门商品
     */
    private List<ProductDataVO> topProducts;

    /**
     * 生成时间
     */
    private LocalDateTime generatedAt;

    @Data
    public static class SalesSummaryVO {
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal totalQuantity;
        private Integer customerCount;
        private BigDecimal avgOrderAmount;
    }

    @Data
    public static class HourlyDataVO {
        private Integer hour;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class CustomerDataVO {
        private Long customerId;
        private String customerName;
        private Integer orderCount;
        private BigDecimal amount;
    }

    @Data
    public static class ProductDataVO {
        private Long productId;
        private String productName;
        private BigDecimal quantity;
        private BigDecimal amount;
    }
}
