package com.fmc.erp.marketing.vo.app;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * C端可领取优惠券VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppCouponVO {

    /**
     * 优惠券ID
     */
    private Long couponId;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券类型：FULL_REDUCTION-满减券,DISCOUNT-折扣券,CASH-立减券,GIFT-赠品券
     */
    private String couponType;

    /**
     * 优惠券类型名称
     */
    private String couponTypeName;

    /**
     * 优惠金额（满减券/立减券）
     */
    private BigDecimal discountAmount;

    /**
     * 折扣率（折扣券，如0.8表示8折）
     */
    private BigDecimal discountRate;

    /**
     * 最低订单金额门槛
     */
    private BigDecimal minOrderAmount;

    /**
     * 发放开始时间
     */
    private LocalDateTime startTime;

    /**
     * 发放结束时间
     */
    private LocalDateTime endTime;

    /**
     * 发放总数量
     */
    private Integer totalQuantity;

    /**
     * 剩余数量
     */
    private Integer remainQuantity;

    /**
     * 是否已领取
     */
    private Boolean claimed;
}
