package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 付款单查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PaymentQueryDTO {

    private Long supplierId;

    private Integer status;

    private Integer paymentType;

    private Integer paymentMethod;

    private String startDate;

    private String endDate;

    private String keyword;

    private Integer page = 1;

    private Integer size = 10;
}
