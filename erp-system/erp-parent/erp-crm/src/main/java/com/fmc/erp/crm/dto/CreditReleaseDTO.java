package com.fmc.erp.crm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用额度释放DTO
 * <p>
 * 用于订单取消或收款后释放客户信用额度
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CreditReleaseDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    /**
     * 释放金额
     */
    @NotNull(message = "释放金额不能为空")
    @DecimalMin(value = "0.01", message = "释放金额必须大于0")
    private BigDecimal amount;

    /**
     * 关联订单号
     */
    @Size(max = 50, message = "订单号不能超过50个字符")
    private String orderNo;

    /**
     * 关联订单ID
     */
    private Long orderId;

    /**
     * 备注
     */
    @Size(max = 500, message = "备注不能超过500个字符")
    private String remark;
}
