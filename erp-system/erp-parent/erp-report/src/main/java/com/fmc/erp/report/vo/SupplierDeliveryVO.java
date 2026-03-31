package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 供应商交付VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierDeliveryVO {

    /**
     * 汇总数据
     */
    private DeliverySummaryVO summary;

    /**
     * 按供应商数据
     */
    private List<BySupplierVO> bySupplier;

    @Data
    public static class DeliverySummaryVO {
        private Integer totalOrders;
        private Integer onTimeOrders;
        private Integer delayedOrders;
        private BigDecimal onTimeRate;
    }

    @Data
    public static class BySupplierVO {
        private Long supplierId;
        private String supplierName;
        private Integer orderCount;
        private Integer onTimeCount;
        private Integer delayedCount;
        private BigDecimal onTimeRate;
        private BigDecimal avgDelayDays;
    }
}
