package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 运营报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OperationQueryDTO {

    /**
     * 查询日期
     */
    private String date;

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 粒度（day/week/month）
     */
    private String granularity = "day";

    /**
     * 车辆ID
     */
    private Long vehicleId;

    /**
     * 统计类型（逗号分隔）
     */
    private String types;
}
