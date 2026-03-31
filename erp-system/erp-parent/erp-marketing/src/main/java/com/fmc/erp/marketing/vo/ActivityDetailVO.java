package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 营销活动详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ActivityDetailVO {

    private Long id;
    private String activityNo;
    private String activityName;
    private String activityType;
    private String activityTypeDesc;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String statusDesc;
    private BigDecimal budget;
    private BigDecimal usedBudget;
    private String targetCustomerScope;
    private List<Long> targetCustomerLevelIds;
    private List<Long> targetAreaIds;
    private List<Long> promotionIds;
    private List<Long> couponIds;
    private Object kpiTarget;
    private Object kpiActual;
    private LocalDateTime approvedAt;
    private String approvedByName;
    private LocalDateTime createdAt;
    private String createdByName;
    private String remark;
}
