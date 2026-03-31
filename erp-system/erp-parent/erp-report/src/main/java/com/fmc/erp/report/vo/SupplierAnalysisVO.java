package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 供应商分析VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierAnalysisVO {

    /**
     * 汇总数据
     */
    private AnalysisSummaryVO summary;

    /**
     * 供应商记录
     */
    private List<SupplierRecordVO> records;

    @Data
    public static class AnalysisSummaryVO {
        private Integer totalSuppliers;
        private Integer activeSuppliers;
        private Integer newSuppliers;
    }

    @Data
    public static class SupplierRecordVO {
        private Long supplierId;
        private String supplierName;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private Integer productCount;
        private BigDecimal avgDeliveryDays;
        private BigDecimal onTimeRate;
        private BigDecimal returnRate;
        private BigDecimal qualityScore;
        private Integer cooperationMonths;
    }
}
