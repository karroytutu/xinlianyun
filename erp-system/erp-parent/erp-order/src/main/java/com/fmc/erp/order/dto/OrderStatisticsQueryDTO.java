package com.fmc.erp.order.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * 订单统计查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class OrderStatisticsQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 统计类型：daily-按日 monthly-按月 customer-按客户 salesperson-按销售员
     */
    private String type;

    /**
     * 开始日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 客户ID（可选，用于筛选特定客户）
     */
    private Long customerId;

    /**
     * 销售员ID（可选，用于筛选特定销售员）
     */
    private Long salespersonId;

    /**
     * 仓库ID（可选，用于筛选特定仓库）
     */
    private Long warehouseId;
}
