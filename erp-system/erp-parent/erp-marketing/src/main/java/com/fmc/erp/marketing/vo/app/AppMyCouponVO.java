package com.fmc.erp.marketing.vo.app;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * C端我的优惠券VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppMyCouponVO {

    /**
     * 优惠券记录ID
     */
    private Long recordId;

    /**
     * 优惠券模板ID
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
     * 折扣率（折扣券）
     */
    private BigDecimal discountRate;

    /**
     * 最低订单金额门槛
     */
    private BigDecimal minOrderAmount;

    /**
     * 有效期结束时间
     */
    private LocalDateTime expireTime;

    /**
     * 状态：UNUSED-未使用,USED-已使用,EXPIRED-已过期
     */
    private String status;

    /**
     * 使用时间
     */
    private LocalDateTime usedTime;
}
