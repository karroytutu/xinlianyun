package com.fmc.erp.report.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 报表模板创建DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReportTemplateCreateDTO {

    /**
     * 模板编码
     */
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    /**
     * 模板名称
     */
    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    /**
     * 报表类型（SALES/INVENTORY/FINANCE/OPERATION/PURCHASE/CUSTOMER/SUPPLIER/DELIVERY）
     */
    @NotBlank(message = "报表类型不能为空")
    private String reportType;

    /**
     * 报表分类（DAILY/WEEKLY/MONTHLY/REALTIME）
     */
    private String reportCategory;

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
