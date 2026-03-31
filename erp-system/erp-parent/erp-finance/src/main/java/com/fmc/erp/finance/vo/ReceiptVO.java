package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收款单VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceiptVO {

    private String id;
    private String receiptNo;
    private Long customerId;
    private String customerName;
    private Integer receiptType;
    private String receiptTypeName;
    private Integer receiptMethod;
    private String receiptMethodName;
    private Long accountId;
    private String accountName;
    private BigDecimal totalAmount;
    private BigDecimal settledAmount;
    private BigDecimal unsettledAmount;
    private Integer status;
    private String statusName;
    private LocalDate receiptDate;
    private String voucherNo;
    private LocalDateTime approvedAt;
    private Long approvedBy;
    private LocalDateTime settledAt;
    private String remark;
    private LocalDateTime createdAt;
}
