package com.fmc.erp.common.dto.marketing;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 价格计算结果DTO
 * <p>
 * 营销服务返回的价格计算结果
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PriceCalculateResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 原始金额
     */
    private BigDecimal originalAmount;

    /**
     * 特价减免金额
     */
    private BigDecimal specialPriceReduction;

    /**
     * 满减金额
     */
    private BigDecimal fullReduction;

    /**
     * 优惠券减免金额
     */
    private BigDecimal couponReduction;

    /**
     * 会员折扣金额
     */
    private BigDecimal memberDiscountAmount;

    /**
     * 总减免金额
     */
    private BigDecimal totalReduction;

    /**
     * 最终金额
     */
    private BigDecimal finalAmount;

    /**
     * 应用的促销列表
     */
    private List<AppliedPromotionDTO> appliedPromotions;

    /**
     * 应用的优惠券
     */
    private AppliedCouponDTO appliedCoupon;

    /**
     * 商品明细
     */
    private List<PriceDetailDTO> priceDetails;

    /**
     * 应用的促销DTO
     */
    @Data
    public static class AppliedPromotionDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 促销ID
         */
        private Long promotionId;

        /**
         * 促销编号
         */
        private String promotionNo;

        /**
         * 促销名称
         */
        private String promotionName;

        /**
         * 促销类型
         */
        private String promotionType;

        /**
         * 减免金额
         */
        private BigDecimal reductionAmount;

        /**
         * 描述
         */
        private String description;
    }

    /**
     * 应用的优惠券DTO
     */
    @Data
    public static class AppliedCouponDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 优惠券编号
         */
        private String couponNo;

        /**
         * 优惠券名称
         */
        private String couponName;

        /**
         * 优惠券类型
         */
        private String couponType;

        /**
         * 优惠金额
         */
        private BigDecimal discountAmount;
    }

    /**
     * 价格明细DTO
     */
    @Data
    public static class PriceDetailDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 商品ID
         */
        private Long productId;

        /**
         * 商品名称
         */
        private String productName;

        /**
         * 原价
         */
        private BigDecimal originalPrice;

        /**
         * 最终价格
         */
        private BigDecimal finalPrice;

        /**
         * 应用的促销
         */
        private List<AppliedPromotionDTO> promotions;
    }
}
