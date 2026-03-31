package com.fmc.erp.finance.dto;

import lombok.Data;

/**
 * 应收账款查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReceivableQueryDTO {

    /**
     * 客户ID
     */
    private Long customerId;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 开票开始日期
     */
    private String startDate;

    /**
     * 开票结束日期
     */
    private String endDate;

    /**
     * 关键词（客户名称/订单号）
     */
    private String keyword;

    /**
     * 逾期状态（1-正常 2-逾期）
     */
    private Integer overdueStatus;

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页条数
     */
    private Integer size = 10;
}
