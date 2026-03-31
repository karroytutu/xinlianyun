package com.fmc.erp.common.dto.marketing;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 价格计算请求DTO
 * <p>
 * 用于其他服务调用营销服务计算订单价格
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PriceCalculateRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户等级ID
     */
    private Long customerLevelId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 商品列表
     */
    private List<OrderItemDTO> items;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 会员折扣（如0.95表示95折）
     */
    private BigDecimal memberDiscount;

    /**
     * 优惠券编号
     */
    private String couponNo;

    /**
     * 订单商品项DTO
     */
    @Data
    public static class OrderItemDTO implements Serializable {
        private static final long serialVersionUID = 1L;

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
         * 数量
         */
        private Integer quantity;

        /**
         * 原价
         */
        private BigDecimal originalPrice;

        /**
         * 特价（如果有）
         */
        private BigDecimal specialPrice;

        /**
         * 金额
         */
        private BigDecimal amount;
    }
}
