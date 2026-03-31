package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 应付统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PayableStatisticsDTO {

    /**
     * 应付总额
     */
    private BigDecimal totalPayable;

    /**
     * 供应商数量
     */
    private Integer supplierCount;

    /**
     * 逾期金额
     */
    private BigDecimal overdueAmount;

    /**
     * 逾期率
     */
    private BigDecimal overdueRate;

    /**
     * 今日付款
     */
    private BigDecimal todayPayment;

    /**
     * 账龄分布
     */
    private List<AgingDistributionDTO> agingDistribution;

    /**
     * 按供应商数据
     */
    private List<BySupplierDTO> bySupplier;

    @Data
    public static class AgingDistributionDTO {
        private String range;
        private BigDecimal amount;
        private BigDecimal percentage;
        private Integer supplierCount;
    }

    @Data
    public static class BySupplierDTO {
        private Long supplierId;
        private String supplierName;
        private BigDecimal totalPayable;
        private BigDecimal overdueAmount;
        private Integer overdueDays;
    }
}
