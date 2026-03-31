package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 采购报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PurchaseQueryDTO {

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

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 10;
}
