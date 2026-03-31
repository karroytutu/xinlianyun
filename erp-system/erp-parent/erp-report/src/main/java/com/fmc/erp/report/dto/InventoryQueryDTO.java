package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 库存报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class InventoryQueryDTO {

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 商品编码（模糊查询）
     */
    private String productCode;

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

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;
}
