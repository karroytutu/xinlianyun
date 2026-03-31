package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券模板详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponDetailVO {

    private Long id;
    private String couponNo;
    private String couponName;
    private String couponType;
    private String couponTypeDesc;
    private Long promotionId;
    private Long activityId;
    private String description;
    private BigDecimal discountValue;
    private BigDecimal minOrderAmount;
    private BigDecimal maxDiscountAmount;
    private String validType;
    private LocalDate validStartDate;
    private LocalDate validEndDate;
    private Integer validDays;
    private Integer totalQuantity;
    private Integer issuedQuantity;
    private Integer usedQuantity;
    private Integer perLimit;
    private String applyScope;
    private List<Long> applyProductIds;
    private List<Long> applyCategoryIds;
    private String customerScope;
    private List<Long> customerLevelIds;
    private List<Long> customerIds;
    private String status;
    private String statusDesc;
    private LocalDateTime issueStartTime;
    private LocalDateTime issueEndTime;
    private LocalDateTime approvedAt;
    private String approvedByName;
    private LocalDateTime createdAt;
    private String createdByName;
    private String remark;
}
