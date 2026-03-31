package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 销售员业绩VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalespersonPerformanceVO {

    /**
     * 统计周期
     */
    private PeriodVO period;

    /**
     * 业绩数据
     */
    private List<PerformanceItemVO> performance;

    @Data
    public static class PeriodVO {
        private String startDate;
        private String endDate;
    }

    @Data
    public static class PerformanceItemVO {
        private Long salespersonId;
        private String salespersonName;
        private String organizationName;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal totalQuantity;
        private Integer customerCount;
        private Integer newCustomerCount;
        private BigDecimal completionRate;
        private BigDecimal avgOrderAmount;
    }
}
