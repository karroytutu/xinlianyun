package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款单实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_payment")
public class Payment extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 付款单号
     */
    private String paymentNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 付款类型：1-正常付款 2-预付款 3-保证金
     */
    private Integer paymentType;

    /**
     * 付款方式：1-现金 2-银行转账 3-支票
     */
    private Integer paymentMethod;

    /**
     * 账户ID
     */
    private Long accountId;

    /**
     * 账户名称
     */
    private String accountName;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 已核销金额
     */
    private BigDecimal settledAmount;

    /**
     * 未核销金额
     */
    private BigDecimal unsettledAmount;

    /**
     * 状态：1-草稿 2-待审批 3-已审批 4-已付款 5-已核销 6-已取消
     */
    private Integer status;

    /**
     * 付款日期
     */
    private LocalDate paymentDate;

    /**
     * 凭证ID
     */
    private Long voucherId;

    /**
     * 凭证编号
     */
    private String voucherNo;

    /**
     * 提交时间
     */
    private LocalDateTime submittedAt;

    /**
     * 审批时间
     */
    private LocalDateTime approvedAt;

    /**
     * 审批人ID
     */
    private Long approvedBy;

    /**
     * 付款时间
     */
    private LocalDateTime paidAt;

    /**
     * 核销时间
     */
    private LocalDateTime settledAt;

    /**
     * 备注
     */
    private String remark;
}
