package com.fmc.erp.order.dto.internal;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 销售订单精简信息DTO（供内部服务调用）
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InternalSalesOrderDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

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
     * 配送状态
     */
    private Integer deliveryStatus;

    /**
     * 实际金额
     */
    private BigDecimal actualAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 应收金额
     */
    private BigDecimal receivableAmount;

    /**
     * 订单明细列表
     */
    private List<InternalSalesOrderItemDTO> items;
}
