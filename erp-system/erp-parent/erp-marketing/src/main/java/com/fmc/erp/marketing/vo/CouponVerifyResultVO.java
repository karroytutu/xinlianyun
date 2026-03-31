package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 优惠券核销结果VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponVerifyResultVO {

    private String couponNo;
    private String couponName;
    private String couponType;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private BigDecimal discountAmount;
    private Boolean verified;
    private Boolean used;
}
