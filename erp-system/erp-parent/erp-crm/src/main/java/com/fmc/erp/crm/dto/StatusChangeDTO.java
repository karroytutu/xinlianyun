package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 状态变更DTO
 * <p>
 * 用于客户状态、投诉状态等状态变更
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class StatusChangeDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 目标状态
     */
    @NotNull(message = "状态不能为空")
    private Integer status;

    /**
     * 备注/原因
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
