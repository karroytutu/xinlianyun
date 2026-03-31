package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应收账款实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_receivable")
public class Receivable extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 应收编号
     */
    private String receivableNo;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 客户名称
     */
    private String customerName;

    /**
     * 来源订单ID
     */
    private Long orderId;

    /**
     * 来源订单编号
     */
    private String orderNo;

    /**
     * 出库单ID
     */
    private Long outboundId;

    /**
     * 出库单编号
     */
    private String outboundNo;

    /**
     * 应收类型：1-销售应收 2-退货冲抵 3-其他应收
     */
    private Integer receivableType;

    /**
     * 原始金额
     */
    private BigDecimal originalAmount;

    /**
     * 已收金额
     */
    private BigDecimal receivedAmount;

    /**
     * 剩余金额
     */
    private BigDecimal remainingAmount;

    /**
     * 优惠/减免金额
     */
    private BigDecimal discountAmount;

    /**
     * 状态：1-待收款 2-部分收款 3-已完成 4-已逾期 5-已核销
     */
    private Integer status;

    /**
     * 开票日期
     */
    private LocalDate billingDate;

    /**
     * 到期日期
     */
    private LocalDate dueDate;

    /**
     * 逾期天数
     */
    private Integer overdueDays;

    /**
     * 结清时间
     */
    private LocalDateTime settledAt;

    /**
     * 备注
     */
    private String remark;
}
