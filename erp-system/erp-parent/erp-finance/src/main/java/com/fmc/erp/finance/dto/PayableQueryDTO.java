package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 应付账款查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PayableQueryDTO {

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 入账开始日期
     */
    private String startDate;

    /**
     * 入账结束日期
     */
    private String endDate;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页条数
     */
    private Integer size = 10;
}
