package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 客户报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CustomerQueryDTO {

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 客户等级
     */
    private String customerLevel;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 预警类型
     */
    private String alertType;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 20;
}
