package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 凭证查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class VoucherQueryDTO {

    private Integer voucherType;

    private String accountingPeriod;

    private String startDate;

    private String endDate;

    private Integer status;

    private String keyword;

    private Integer page = 1;

    private Integer size = 10;
}
