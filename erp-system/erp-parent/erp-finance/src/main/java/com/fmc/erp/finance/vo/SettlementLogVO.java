package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 核销日志VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SettlementLogVO {

    private String id;
    private String settlementNo;
    private Integer settlementType;
    private String settlementTypeName;
    private Long receivableId;
    private String receivableNo;
    private Long payableId;
    private String payableNo;
    private Long receiptId;
    private String receiptNo;
    private Long paymentId;
    private String paymentNo;
    private BigDecimal settlementAmount;
    private BigDecimal beforeAmount;
    private BigDecimal afterAmount;
    private LocalDate settlementDate;
    private String remark;
    private LocalDateTime createdAt;
}
