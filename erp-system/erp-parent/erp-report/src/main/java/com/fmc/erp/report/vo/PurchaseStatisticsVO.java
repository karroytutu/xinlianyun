package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购统计VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseStatisticsVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 汇总数据
     */
    private PurchaseSummaryVO summary;

    /**
     * 按供应商数据
     */
    private List<BySupplierVO> bySupplier;

    /**
     * 按分类数据
     */
    private List<ByCategoryVO> byCategory;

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
    public static class PurchaseSummaryVO {
        private Integer totalOrders;
        private BigDecimal totalAmount;
        private BigDecimal totalQuantity;
        private BigDecimal avgOrderAmount;
    }

    @Data
    public static class BySupplierVO {
        private Long supplierId;
        private String supplierName;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal percentage;
    }

    @Data
    public static class ByCategoryVO {
        private Long categoryId;
        private String categoryName;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal percentage;
    }

    @Data
    public static class TrendItemVO {
        private String date;
        private Integer orderCount;
        private BigDecimal amount;
    }
}
