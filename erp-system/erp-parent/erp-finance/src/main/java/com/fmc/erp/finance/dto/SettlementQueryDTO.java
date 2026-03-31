package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 核销日志查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SettlementQueryDTO {

    private Integer settlementType;

    private Long receivableId;

    private Long payableId;

    private Long receiptId;

    private Long paymentId;

    private Long customerId;

    private Long supplierId;

    private String startDate;

    private String endDate;

    private Integer page = 1;

    private Integer size = 10;
}
