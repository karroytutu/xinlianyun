package com.fmc.erp.marketing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 优惠券核销DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponVerifyDTO {

    @NotBlank(message = "优惠券编号不能为空")
    private String couponNo;

    @NotNull(message = "客户ID不能为空")
    private Long customerId;

    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @NotNull(message = "订单金额不能为空")
    private BigDecimal orderAmount;

    private Boolean verifyOnly = false;
}
