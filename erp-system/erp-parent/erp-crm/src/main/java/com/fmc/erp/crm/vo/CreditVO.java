package com.fmc.erp.crm.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用额度VO
 * <p>
 * 用于展示客户信用额度信息
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CreditVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 信用额度
     */
    private BigDecimal creditLimit;

    /**
     * 已用额度
     */
    private BigDecimal creditUsed;

    /**
     * 可用信用额度
     */
    private BigDecimal availableCredit;

    /**
     * 账期（天）
     */
    private Integer paymentDays;

    /**
     * 信用使用率（百分比）
     */
    private BigDecimal creditUsageRate;
}
