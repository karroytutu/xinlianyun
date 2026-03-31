package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户分析VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerAnalysisVO {

    /**
     * 汇总数据
     */
    private AnalysisSummaryVO summary;

    /**
     * 按等级数据
     */
    private List<ByLevelVO> byLevel;

    /**
     * 客户记录
     */
    private List<CustomerRecordVO> records;

    @Data
    public static class AnalysisSummaryVO {
        private Integer totalCustomers;
        private Integer activeCustomers;
        private Integer newCustomers;
        private Integer lostCustomers;
    }

    @Data
    public static class ByLevelVO {
        private String level;
        private Integer count;
        private BigDecimal totalAmount;
        private BigDecimal percentage;
    }

    @Data
    public static class CustomerRecordVO {
        private Long customerId;
        private String customerName;
        private String level;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal avgOrderAmount;
        private String lastOrderDate;
        private Integer activeDays;
        private String favoriteCategory;
        private BigDecimal growthRate;
    }
}
