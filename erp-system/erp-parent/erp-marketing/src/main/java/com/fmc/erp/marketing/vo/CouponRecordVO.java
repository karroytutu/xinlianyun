package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券记录VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponRecordVO {

    private Long id;
    private String couponNo;
    private String couponName;
    private String couponType;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private LocalDateTime validStartTime;
    private LocalDateTime validEndTime;
    private String status;
    private String statusDesc;
    private LocalDateTime issuedAt;
    private LocalDateTime usedAt;
    private String orderNo;
}
