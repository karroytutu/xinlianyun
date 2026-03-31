package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 供应商报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SupplierQueryDTO {

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 供应商ID
     */
    private Long supplierId;
}
