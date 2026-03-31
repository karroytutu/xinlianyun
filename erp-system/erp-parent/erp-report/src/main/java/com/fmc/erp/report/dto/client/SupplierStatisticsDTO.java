package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 供应商统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierStatisticsDTO {

    /**
     * 供应商总数
     */
    private Integer totalSuppliers;

    /**
     * 活跃供应商数
     */
    private Integer activeSuppliers;

    /**
     * 新增供应商数
     */
    private Integer newSuppliers;

    /**
     * 供应商记录
     */
    private List<SupplierRecordDTO> records;

    /**
     * 交付分析
     */
    private DeliveryAnalysisDTO deliveryAnalysis;

    @Data
    public static class SupplierRecordDTO {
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

    @Data
    public static class DeliveryAnalysisDTO {
        private Integer totalOrders;
        private Integer onTimeOrders;
        private Integer delayedOrders;
        private BigDecimal onTimeRate;
        private List<BySupplierDTO> bySupplier;
    }

    @Data
    public static class BySupplierDTO {
        private Long supplierId;
        private String supplierName;
        private Integer orderCount;
        private Integer onTimeCount;
        private Integer delayedCount;
        private BigDecimal onTimeRate;
        private BigDecimal avgDelayDays;
    }
}
