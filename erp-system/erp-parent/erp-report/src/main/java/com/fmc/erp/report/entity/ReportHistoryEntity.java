package com.fmc.erp.report.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 报表历史数据实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rpt_report_history")
public class ReportHistoryEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 报表日期
     */
    private LocalDate reportDate;

    /**
     * 报表周期（DAILY/WEEKLY/MONTHLY）
     */
    private String reportPeriod;

    /**
     * 汇总数据（JSONB格式）
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object summaryData;

    /**
     * 明细数据（JSONB格式）
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object detailData;

    /**
     * 生成时间
     */
    private LocalDateTime generateTime;

    /**
     * 数据版本号
     */
    private Integer dataVersion;
}
