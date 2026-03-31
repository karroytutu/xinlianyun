package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 库存统计VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryStatisticsVO {

    /**
     * 汇总数据
     */
    private InventorySummaryVO summary;

    /**
     * 按仓库数据
     */
    private List<WarehouseDataVO> byWarehouse;

    /**
     * 按分类数据
     */
    private List<CategoryDataVO> byCategory;

    /**
     * 生成时间
     */
    private LocalDateTime generatedAt;

    @Data
    public static class InventorySummaryVO {
        private Integer totalSkus;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
        private Integer alertCount;
    }

    @Data
    public static class WarehouseDataVO {
        private Long warehouseId;
        private String warehouseName;
        private Integer skuCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
        private Integer alertCount;
    }

    @Data
    public static class CategoryDataVO {
        private Long categoryId;
        private String categoryName;
        private Integer skuCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
    }
}
