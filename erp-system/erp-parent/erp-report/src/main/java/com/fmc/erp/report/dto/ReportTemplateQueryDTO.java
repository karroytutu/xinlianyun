package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 报表模板查询DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReportTemplateQueryDTO {

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页大小
     */
    private Integer size = 10;

    /**
     * 模板编码
     */
    private String templateCode;

    /**
     * 模板名称（模糊查询）
     */
    private String templateName;

    /**
     * 报表类型
     */
    private String reportType;

    /**
     * 是否启用
     */
    private Integer isActive;
}
