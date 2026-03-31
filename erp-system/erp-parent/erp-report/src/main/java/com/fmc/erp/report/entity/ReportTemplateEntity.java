package com.fmc.erp.report.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表模板实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rpt_report_template")
public class ReportTemplateEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 模板编码
     */
    private String templateCode;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 报表类型（SALES/INVENTORY/FINANCE/OPERATION/PURCHASE/CUSTOMER/SUPPLIER/DELIVERY）
     */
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
