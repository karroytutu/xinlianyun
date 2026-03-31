package com.fmc.erp.report.dto;

import lombok.Data;

/**
 * 报表模板更新DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReportTemplateUpdateDTO {

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 报表描述
     */
    private String description;

    /**
     * 数据来源服务配置（JSON格式）
     */
    private String dataSource;

    /**
     * 缓存策略（REALTIME/SCHEDULED/MANUAL）
     */
    private String cacheStrategy;

    /**
     * 缓存过期时间（分钟）
     */
    private Integer cacheExpireMinutes;

    /**
     * 定时调度表达式
     */
    private String scheduleCron;

    /**
     * 是否启用（0禁用/1启用）
     */
    private Integer isActive;

    /**
     * 备注
     */
    private String remark;
}
