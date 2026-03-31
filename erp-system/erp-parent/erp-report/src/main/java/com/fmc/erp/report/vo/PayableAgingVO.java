package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 应付账龄VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PayableAgingVO {

    /**
     * 截止日期
     */
    private String asOfDate;

    /**
     * 汇总数据
     */
    private PayableSummaryVO summary;

    /**
     * 账龄分布
     */
    private List<AgingDistributionVO> agingDistribution;

    /**
     * 按供应商数据
     */
    private List<BySupplierVO> bySupplier;

    @Data
    public static class PayableSummaryVO {
        private BigDecimal totalPayable;
        private Integer supplierCount;
        private BigDecimal overdueAmount;
        private BigDecimal overdueRate;
    }

    @Data
    public static class AgingDistributionVO {
        private String range;
        private BigDecimal amount;
        private BigDecimal percentage;
        private Integer supplierCount;
    }

    @Data
    public static class BySupplierVO {
        private Long supplierId;
        private String supplierName;
        private BigDecimal totalPayable;
        private BigDecimal overdueAmount;
        private Integer overdueDays;
    }
}
