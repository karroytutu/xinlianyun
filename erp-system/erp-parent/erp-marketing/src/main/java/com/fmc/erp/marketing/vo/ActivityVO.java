package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 营销活动VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ActivityVO {

    private Long id;
    private String activityNo;
    private String activityName;
    private String activityType;
    private String activityTypeDesc;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String statusDesc;
    private BigDecimal budget;
    private BigDecimal usedBudget;
    private Integer promotionCount;
    private Integer couponCount;
    private LocalDateTime createdAt;
}
