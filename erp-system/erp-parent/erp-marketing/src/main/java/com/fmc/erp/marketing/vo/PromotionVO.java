package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 促销方案VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PromotionVO {

    private Long id;
    private String promotionNo;
    private String promotionName;
    private String promotionType;
    private String promotionTypeDesc;
    private Long activityId;
    private String activityName;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String statusDesc;
    private Integer priority;
    private Integer usedCount;
    private LocalDateTime createdAt;
    private String createdByName;
}
