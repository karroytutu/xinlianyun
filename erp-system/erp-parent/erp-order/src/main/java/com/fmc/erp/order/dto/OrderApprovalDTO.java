package com.fmc.erp.order.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单审批DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderApprovalDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否通过
     */
    @NotNull(message = "审批结果不能为空")
    private Boolean approved;

    /**
     * 审批意见
     */
    @Size(max = 500, message = "审批意见不能超过500个字符")
    private String remark;
}
