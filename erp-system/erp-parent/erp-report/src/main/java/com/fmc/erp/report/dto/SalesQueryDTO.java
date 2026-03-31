package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 销售报表查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class SalesQueryDTO {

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
     * 销售员ID
     */
    private Long salespersonId;

    /**
     * 仓库ID
     */
    private Long warehouseId;

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 年份
     */
    private Integer year;

    /**
     * 月份
     */
    private Integer month;

    /**
     * 返回条数
     */
    private Integer limit = 10;

    /**
     * 排序字段
     */
    private String sortField = "amount";

    /**
     * 排序方向
     */
    private String sortOrder = "desc";

    /**
     * 粒度（day/week/month）
     */
    private String granularity = "day";

    /**
     * 组织机构ID
     */
    private Long organizationId;

    /**
     * 商品分类ID
     */
    private Long categoryId;
}
