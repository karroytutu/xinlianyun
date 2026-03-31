package com.fmc.erp.finance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 应收账款调整DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableAdjustDTO {

    /**
     * 调整金额（正数增加，负数减少）
     */
    @NotNull(message = "调整金额不能为空")
    @DecimalMin(value = "0.01", message = "调整金额必须大于0")
    private BigDecimal adjustAmount;

    /**
     * 调整类型：1-增加 2-减少
     */
    @NotNull(message = "调整类型不能为空")
    private Integer adjustType;

    /**
     * 调整原因
     */
    private String remark;
}
