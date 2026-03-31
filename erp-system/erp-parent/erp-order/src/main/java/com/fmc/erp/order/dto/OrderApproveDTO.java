package com.fmc.erp.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 订单审批DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderApproveDTO {

    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    private String remark;
}
