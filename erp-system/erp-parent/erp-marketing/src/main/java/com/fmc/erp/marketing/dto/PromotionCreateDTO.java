package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销方案创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PromotionCreateDTO {

    @NotBlank(message = "促销名称不能为空")
    @Size(max = 100, message = "促销名称最长100字符")
    private String promotionName;

    @NotBlank(message = "促销类型不能为空")
    private String promotionType;

    private Long activityId;

    @Size(max = 500, message = "描述最长500字符")
    private String description;

    @NotNull(message = "促销规则不能为空")
    private Object ruleConfig;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    @NotBlank(message = "适用范围不能为空")
    private String applicableScope;

    private List<Long> customerLevelIds;
    private List<Long> warehouseIds;
    private List<Long> productIds;
    private List<Long> customerIds;

    private Integer priority = 100;
    private Integer maxUsageCount;
    private String remark;
}
