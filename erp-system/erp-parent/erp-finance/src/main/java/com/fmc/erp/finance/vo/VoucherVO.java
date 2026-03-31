package com.fmc.erp.finance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 凭证VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VoucherVO {

    private String id;
    private String voucherNo;
    private Integer voucherType;
    private String voucherTypeName;
    private LocalDate voucherDate;
    private String accountingPeriod;
    private String sourceType;
    private String sourceNo;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;
    private Integer entryCount;
    private Integer status;
    private String statusName;
    private String description;
    private LocalDateTime approvedAt;
    private Long approvedBy;
    private LocalDateTime postedAt;
    private LocalDateTime voidedAt;
    private Long voidedBy;
    private String voidReason;
    private LocalDateTime createdAt;
    private List<VoucherEntryVO> entries;
}
