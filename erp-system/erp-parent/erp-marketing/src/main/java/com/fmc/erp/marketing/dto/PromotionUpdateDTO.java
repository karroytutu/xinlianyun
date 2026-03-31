package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销方案更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PromotionUpdateDTO {

    private Long id;

    @Size(max = 100, message = "促销名称最长100字符")
    private String promotionName;

    private Long activityId;

    @Size(max = 500, message = "描述最长500字符")
    private String description;

    private Object ruleConfig;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String applicableScope;

    private List<Long> customerLevelIds;
    private List<Long> warehouseIds;
    private List<Long> productIds;
    private List<Long> customerIds;

    private Integer priority;
    private Integer maxUsageCount;
    private String remark;
}
