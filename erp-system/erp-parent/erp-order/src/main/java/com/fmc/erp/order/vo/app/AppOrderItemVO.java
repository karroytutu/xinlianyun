package com.fmc.erp.order.vo.app;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * C端订单明细VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppOrderItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long itemId;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * SKU名称
     */
    private String skuName;

    /**
     * 规格描述
     */
    private String specs;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 小计金额
     */
    private BigDecimal subtotal;

    /**
     * 商品图片
     */
    private String image;
}
