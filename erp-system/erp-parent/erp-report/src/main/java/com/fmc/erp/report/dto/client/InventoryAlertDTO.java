package com.fmc.erp.report.dto.client;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 库存预警数据DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryAlertDTO {

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 当前数量
     */
    private BigDecimal currentQuantity;

    /**
     * 安全库存
     */
    private BigDecimal safetyStock;

    /**
     * 预警类型
     */
    private String alertType;

    /**
     * 预警级别
     */
    private String alertLevel;

    /**
     * 缺货数量
     */
    private BigDecimal shortageQuantity;

    /**
     * 建议采购数量
     */
    private BigDecimal suggestedPurchaseQty;

    /**
     * 最后入库日期
     */
    private LocalDate lastInboundDate;

    /**
     * 日均销量
     */
    private BigDecimal dailySalesAvg;
}
