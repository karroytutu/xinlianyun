package com.fmc.erp.order.dto.internal;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 退货订单明细精简信息DTO（供内部服务调用）
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InternalReturnOrderItemDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long id;

    /**
     * SKU ID
     */
    private Long skuId;

    /**
     * SKU编码
     */
    private String skuCode;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 退货数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 入库数量
     */
    private BigDecimal receivedQuantity;
}
