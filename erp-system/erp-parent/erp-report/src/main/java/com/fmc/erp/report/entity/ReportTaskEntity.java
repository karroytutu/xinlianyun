package com.fmc.erp.report.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报表任务调度实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rpt_report_task")
public class ReportTaskEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 任务类型（FULL_REFRESH/INCREMENTAL）
     */
    private String taskType;

    /**
     * 调度表达式
     */
    private String scheduleCron;

    /**
     * 上次执行时间
     */
    private LocalDateTime lastExecuteTime;

    /**
     * 下次执行时间
     */
    private LocalDateTime nextExecuteTime;

    /**
     * 执行状态（PENDING/RUNNING/SUCCESS/FAILED）
     */
    private String executeStatus;

    /**
     * 上次执行耗时（毫秒）
     */
    private Integer lastExecuteDuration;

    /**
     * 累计执行次数
     */
    private Integer executeCount;

    /**
     * 累计成功次数
     */
    private Integer successCount;

    /**
     * 累计失败次数
     */
    private Integer failCount;

    /**
     * 最近一次错误信息
     */
    private String errorMessage;

    /**
     * 是否启用（0禁用/1启用）
     */
    private Integer isActive;
}
