package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 采购统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseStatisticsDTO {

    /**
     * 订单数量
     */
    private Integer orderCount;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 平均订单金额
     */
    private BigDecimal avgOrderAmount;

    /**
     * 按供应商数据
     */
    private List<SupplierDataDTO> bySupplier;

    /**
     * 按分类数据
     */
    private List<CategoryDataDTO> byCategory;

    /**
     * 趋势数据
     */
    private List<TrendDataDTO> trend;

    @Data
    public static class SupplierDataDTO {
        private Long supplierId;
        private String supplierName;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal percentage;
    }

    @Data
    public static class CategoryDataDTO {
        private Long categoryId;
        private String categoryName;
        private Integer orderCount;
        private BigDecimal totalAmount;
        private BigDecimal percentage;
    }

    @Data
    public static class TrendDataDTO {
        private String date;
        private Integer orderCount;
        private BigDecimal amount;
    }
}
