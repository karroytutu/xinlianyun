package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 应付账款VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PayableVO {

    private String id;
    private String payableNo;
    private Long supplierId;
    private String supplierName;
    private Long orderId;
    private String orderNo;
    private String inboundNo;
    private Integer payableType;
    private String payableTypeName;
    private BigDecimal originalAmount;
    private BigDecimal paidAmount;
    private BigDecimal remainingAmount;
    private BigDecimal discountAmount;
    private Integer status;
    private String statusName;
    private LocalDate billingDate;
    private LocalDate dueDate;
    private Integer overdueDays;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime settledAt;
    private List<SettlementLogVO> settlementLogs;
}
