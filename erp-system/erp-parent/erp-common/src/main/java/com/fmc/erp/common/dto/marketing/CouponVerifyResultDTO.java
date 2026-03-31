package com.fmc.erp.common.dto.marketing;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 优惠券验证结果DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CouponVerifyResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券编号
     */
    private String couponNo;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券类型
     */
    private String couponType;

    /**
     * 优惠值
     */
    private BigDecimal discountValue;

    /**
     * 最低订单金额门槛
     */
    private BigDecimal minOrderAmount;

    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 是否验证通过
     */
    private Boolean verified;

    /**
     * 是否已核销
     */
    private Boolean used;

    /**
     * 验证失败原因
     */
    private String failReason;
}
