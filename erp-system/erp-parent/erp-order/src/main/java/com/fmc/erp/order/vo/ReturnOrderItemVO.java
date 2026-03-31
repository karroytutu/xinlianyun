package com.fmc.erp.order.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 退换货订单明细VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReturnOrderItemVO {

    private Long id;

    private Long returnOrderId;

    private String returnNo;

    private Long originalOrderItemId;

    private Long skuId;

    private String skuCode;

    private String skuName;

    private String spec;

    private String unit;

    private BigDecimal quantity;

    private BigDecimal unitPrice;

    private BigDecimal amount;

    private BigDecimal receivedQuantity;
}
