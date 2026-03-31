package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 核销日志实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_settlement_log")
public class SettlementLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 核销单号
     */
    private String settlementNo;

    /**
     * 核销类型：1-收款核销 2-付款核销 3-冲抵核销
     */
    private Integer settlementType;

    /**
     * 应收ID
     */
    private Long receivableId;

    /**
     * 应付ID
     */
    private Long payableId;

    /**
     * 收款单ID
     */
    private Long receiptId;

    /**
     * 付款单ID
     */
    private Long paymentId;

    /**
     * 核销金额
     */
    private BigDecimal settlementAmount;

    /**
     * 核销前金额
     */
    private BigDecimal beforeAmount;

    /**
     * 核销后金额
     */
    private BigDecimal afterAmount;

    /**
     * 核销日期
     */
    private LocalDate settlementDate;

    /**
     * 备注
     */
    private String remark;
}
