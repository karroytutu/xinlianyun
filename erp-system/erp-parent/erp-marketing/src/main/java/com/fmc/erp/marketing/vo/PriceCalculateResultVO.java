package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 价格计算结果VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PriceCalculateResultVO {

    private BigDecimal originalAmount;
    private BigDecimal specialPriceReduction;
    private BigDecimal fullReduction;
    private BigDecimal couponReduction;
    private BigDecimal memberDiscountAmount;
    private BigDecimal totalReduction;
    private BigDecimal finalAmount;
    private List<AppliedPromotionVO> appliedPromotions;
    private AppliedCouponVO appliedCoupon;
    private List<PriceDetailVO> priceDetails;

    @Data
    public static class AppliedPromotionVO {
        private Long promotionId;
        private String promotionNo;
        private String promotionName;
        private String promotionType;
        private BigDecimal reductionAmount;
        private String description;
    }

    @Data
    public static class AppliedCouponVO {
        private String couponNo;
        private String couponName;
        private String couponType;
        private BigDecimal discountAmount;
    }

    @Data
    public static class PriceDetailVO {
        private Long productId;
        private String productName;
        private BigDecimal originalPrice;
        private BigDecimal finalPrice;
        private List<AppliedPromotionVO> promotions;
    }
}
