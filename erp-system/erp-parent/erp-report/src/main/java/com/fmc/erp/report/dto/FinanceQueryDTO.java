package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 财务报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class FinanceQueryDTO {

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 类型（income/expense/all）
     */
    private String type = "all";

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 截止日期
     */
    private String asOfDate;
}
