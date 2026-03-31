package com.fmc.erp.order.dto.internal;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 采购订单精简信息DTO（供内部服务调用）
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InternalPurchaseOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 采购订单ID
     */
    private Long id;

    /**
     * 采购单号
     */
    private String orderNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 仓库名称
     */
    private String warehouseName;

    /**
     * 订单状态
     */
    private Integer orderStatus;

    /**
     * 支付状态
     */
    private Integer paymentStatus;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 应付金额
     */
    private BigDecimal payableAmount;

    /**
     * 已入库数量
     */
    private BigDecimal receivedQuantity;

    /**
     * 采购明细列表
     */
    private List<InternalPurchaseOrderItemDTO> items;
}
