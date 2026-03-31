package com.fmc.erp.marketing.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销方案详情VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PromotionDetailVO {

    private Long id;
    private String promotionNo;
    private String promotionName;
    private String promotionType;
    private String promotionTypeDesc;
    private Long activityId;
    private String activityName;
    private String description;
    private Object ruleConfig;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String statusDesc;
    private String applicableScope;
    private List<Long> customerLevelIds;
    private List<Long> warehouseIds;
    private List<Long> productIds;
    private List<Long> customerIds;
    private Integer priority;
    private Integer maxUsageCount;
    private Integer usedCount;
    private LocalDateTime approvedAt;
    private String approvedByName;
    private LocalDateTime createdAt;
    private String createdByName;
    private LocalDateTime updatedAt;
    private String updatedByName;
    private String remark;
}
