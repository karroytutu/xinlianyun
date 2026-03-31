package com.fmc.erp.common.dto.marketing;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 优惠券验证请求DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponVerifyRequestDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券编号
     */
    private String couponNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 是否仅验证（不核销）
     */
    private Boolean verifyOnly = false;
}
