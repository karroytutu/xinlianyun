package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 促销方案审批DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PromotionApproveDTO {

    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    private String remark;
}
