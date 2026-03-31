package com.fmc.erp.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 应付账款实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("fin_payable")
public class Payable extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 应付编号
     */
    private String payableNo;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 供应商名称
     */
    private String supplierName;

    /**
     * 来源采购订单ID
     */
    private Long orderId;

    /**
     * 来源订单编号
     */
    private String orderNo;

    /**
     * 入库单ID
     */
    private Long inboundId;

    /**
     * 入库单编号
     */
    private String inboundNo;

    /**
     * 应付类型：1-采购应付 2-退货冲抵 3-其他应付
     */
    private Integer payableType;

    /**
     * 原始金额
     */
    private BigDecimal originalAmount;

    /**
     * 已付金额
     */
    private BigDecimal paidAmount;

    /**
     * 剩余金额
     */
    private BigDecimal remainingAmount;

    /**
     * 优惠/减免金额
     */
    private BigDecimal discountAmount;

    /**
     * 状态：1-待付款 2-部分付款 3-已完成 4-已逾期 5-已核销
     */
    private Integer status;

    /**
     * 入账日期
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
