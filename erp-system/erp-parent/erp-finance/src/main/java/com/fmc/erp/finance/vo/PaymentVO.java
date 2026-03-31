package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 付款单VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentVO {

    private String id;
    private String paymentNo;
    private Long supplierId;
    private String supplierName;
    private Integer paymentType;
    private String paymentTypeName;
    private Integer paymentMethod;
    private String paymentMethodName;
    private Long accountId;
    private String accountName;
    private BigDecimal totalAmount;
    private BigDecimal settledAmount;
    private BigDecimal unsettledAmount;
    private Integer status;
    private String statusName;
    private LocalDate paymentDate;
    private String voucherNo;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private Long approvedBy;
    private LocalDateTime paidAt;
    private LocalDateTime settledAt;
    private String remark;
    private LocalDateTime createdAt;
}
