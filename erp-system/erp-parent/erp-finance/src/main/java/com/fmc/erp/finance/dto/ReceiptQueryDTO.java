package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 收款单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceiptQueryDTO {

    private Long customerId;

    private Integer status;

    private Integer receiptType;

    private Integer receiptMethod;

    private String startDate;

    private String endDate;

    private String keyword;

    private Integer page = 1;

    private Integer size = 10;
}
