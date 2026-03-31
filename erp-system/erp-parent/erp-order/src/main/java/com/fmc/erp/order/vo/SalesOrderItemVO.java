package com.fmc.erp.order.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 销售订单明细VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesOrderItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 明细ID
     */
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 行号
     */
    private Integer itemNo;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 商品名称
     */
    private String productName;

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
     * 规格
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;

    /**
     * 条形码
     */
    private String barcode;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 单价
     */
    private BigDecimal unitPrice;

    /**
     * 成本价
     */
    private BigDecimal costPrice;

    /**
     * 最低价
     */
    private BigDecimal minPrice;

    /**
     * 折扣率
     */
    private BigDecimal discountRate;

    /**
     * 折扣金额
     */
    private BigDecimal discountAmount;

    /**
     * 金额
     */
    private BigDecimal amount;

    /**
     * 已发货数量
     */
    private BigDecimal deliveredQuantity;

    /**
     * 已退货数量
     */
    private BigDecimal returnedQuantity;

    /**
     * 是否赠品
     */
    private Integer isGift;
}
