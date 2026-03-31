package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 营销活动创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ActivityCreateDTO {

    @NotBlank(message = "活动名称不能为空")
    @Size(max = 100, message = "活动名称最长100字符")
    private String activityName;

    @NotBlank(message = "活动类型不能为空")
    private String activityType;

    @Size(max = 500, message = "描述最长500字符")
    private String description;

    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    private BigDecimal budget;

    @NotBlank(message = "目标客户范围不能为空")
    private String targetCustomerScope;

    private List<Long> targetCustomerLevelIds;
    private List<Long> targetAreaIds;
    private List<Long> promotionIds;
    private List<Long> couponIds;

    private Object kpiTarget;

    private String remark;
}
