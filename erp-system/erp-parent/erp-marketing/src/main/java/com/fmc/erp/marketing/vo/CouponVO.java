package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券模板VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponVO {

    private Long id;
    private String couponNo;
    private String couponName;
    private String couponType;
    private String couponTypeDesc;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private String validType;
    private Integer validDays;
    private Integer totalQuantity;
    private Integer issuedQuantity;
    private Integer usedQuantity;
    private Integer perLimit;
    private String status;
    private String statusDesc;
    private LocalDateTime createdAt;
}
