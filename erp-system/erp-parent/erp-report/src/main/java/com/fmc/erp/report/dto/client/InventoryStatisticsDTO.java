package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 库存统计数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryStatisticsDTO {

    /**
     * SKU总数
     */
    private Integer totalSkus;

    /**
     * 总数量
     */
    private BigDecimal totalQuantity;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 预警数量
     */
    private Integer alertCount;

    /**
     * 按仓库数据
     */
    private List<WarehouseDataDTO> byWarehouse;

    /**
     * 按分类数据
     */
    private List<CategoryDataDTO> byCategory;

    @Data
    public static class WarehouseDataDTO {
        private Long warehouseId;
        private String warehouseName;
        private Integer skuCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
        private Integer alertCount;
    }

    @Data
    public static class CategoryDataDTO {
        private Long categoryId;
        private String categoryName;
        private Integer skuCount;
        private BigDecimal totalQuantity;
        private BigDecimal totalAmount;
    }
}
