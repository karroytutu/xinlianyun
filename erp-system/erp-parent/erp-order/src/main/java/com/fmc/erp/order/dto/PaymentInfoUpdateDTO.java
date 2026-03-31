package com.fmc.erp.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 支付信息更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentInfoUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 支付状态：1-未支付 2-部分支付 3-已支付 4-已退款
     */
    private Integer paymentStatus;

    /**
     * 备注
     */
    private String remark;
}
