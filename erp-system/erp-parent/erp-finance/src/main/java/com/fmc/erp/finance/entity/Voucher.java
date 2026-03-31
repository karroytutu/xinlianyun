package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会计凭证实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_voucher")
public class Voucher extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 凭证编号
     */
    private String voucherNo;

    /**
     * 凭证类型：1-收款凭证 2-付款凭证 3-转账凭证 4-销售凭证 5-采购凭证
     */
    private Integer voucherType;

    /**
     * 凭证日期
     */
    private LocalDate voucherDate;

    /**
     * 会计期间
     */
    private String accountingPeriod;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 来源ID
     */
    private Long sourceId;

    /**
     * 来源单号
     */
    private String sourceNo;

    /**
     * 借方合计
     */
    private BigDecimal totalDebit;

    /**
     * 贷方合计
     */
    private BigDecimal totalCredit;

    /**
     * 分录数量
     */
    private Integer entryCount;

    /**
     * 状态：1-待审核 2-已审核 3-已过账 4-已作废
     */
    private Integer status;

    /**
     * 摘要
     */
    private String description;

    /**
     * 审核时间
     */
    private LocalDateTime approvedAt;

    /**
     * 审核人ID
     */
    private Long approvedBy;

    /**
     * 过账时间
     */
    private LocalDateTime postedAt;

    /**
     * 作废时间
     */
    private LocalDateTime voidedAt;

    /**
     * 作废人ID
     */
    private Long voidedBy;

    /**
     * 作废原因
     */
    private String voidReason;
}
