package com.fmc.erp.report.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 供应商采购汇总VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierPurchaseSummaryVO {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 订单数量
     */
    private Integer orderCount;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 应付金额
     */
    private BigDecimal payableAmount;

    /**
     * 商品数量
     */
    private Integer productCount;

    /**
     * 平均交付天数
     */
    private BigDecimal avgDeliveryDays;

    /**
     * 准时率
     */
    private BigDecimal onTimeRate;
}
