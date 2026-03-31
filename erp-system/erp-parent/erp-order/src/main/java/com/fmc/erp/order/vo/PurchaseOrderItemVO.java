package com.fmc.erp.order.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购订单明细VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseOrderItemVO {

    private Long id;

    private Long orderId;

    private String orderNo;

    private Integer itemNo;

    private Long productId;

    private String productCode;

    private String productName;

    private Long skuId;

    private String skuCode;

    private String skuName;

    private String spec;

    private String unit;

    private BigDecimal quantity;

    private BigDecimal unitPrice;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;

    private BigDecimal amount;

    private BigDecimal receivedQuantity;

    private String remark;

    private LocalDateTime createdAt;
}
