package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 配送报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class DeliveryQueryDTO {

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 车辆ID
     */
    private Long vehicleId;
}
