package com.fmc.erp.order.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * C端创建订单结果VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppCreateOrderResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 商品总金额
     */
    private BigDecimal totalAmount;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 实付金额
     */
    private BigDecimal payableAmount;
}
