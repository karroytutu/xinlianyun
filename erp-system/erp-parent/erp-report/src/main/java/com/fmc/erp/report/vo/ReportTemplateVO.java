package com.fmc.erp.report.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报表模板VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReportTemplateVO {

    /**
     * 模板ID
     */
    private Long id;

    /**
     * 模板编码
     */
    private String templateCode;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 报表类型
     */
    private String reportType;

    /**
     * 报表分类
     */
    private String reportCategory;

    /**
     * 报表描述
     */
    private String description;

    /**
     * 数据来源服务配置
     */
    private String dataSource;

    /**
     * 缓存策略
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
     * 是否启用
     */
    private Integer isActive;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
