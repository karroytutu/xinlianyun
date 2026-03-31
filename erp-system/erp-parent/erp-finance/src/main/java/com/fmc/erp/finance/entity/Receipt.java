package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款单实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_receipt")
public class Receipt extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 收款单号
     */
    private String receiptNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 收款类型：1-正常收款 2-预收款 3-保证金
     */
    private Integer receiptType;

    /**
     * 收款方式：1-现金 2-银行转账 3-微信支付 4-支付宝 5-支票
     */
    private Integer receiptMethod;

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
     * 状态：1-待审核 2-已审核 3-已核销 4-已取消
     */
    private Integer status;

    /**
     * 收款日期
     */
    private LocalDate receiptDate;

    /**
     * 凭证ID
     */
    private Long voucherId;

    /**
     * 凭证编号
     */
    private String voucherNo;

    /**
     * 审核时间
     */
    private LocalDateTime approvedAt;

    /**
     * 审核人ID
     */
    private Long approvedBy;

    /**
     * 核销时间
     */
    private LocalDateTime settledAt;

    /**
     * 备注
     */
    private String remark;
}
