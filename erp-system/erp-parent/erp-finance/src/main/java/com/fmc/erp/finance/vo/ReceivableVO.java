package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 应收账款VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableVO {

    private String id;
    private String receivableNo;
    private Long customerId;
    private String customerName;
    private Long orderId;
    private String orderNo;
    private String outboundNo;
    private Integer receivableType;
    private String receivableTypeName;
    private BigDecimal originalAmount;
    private BigDecimal receivedAmount;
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
