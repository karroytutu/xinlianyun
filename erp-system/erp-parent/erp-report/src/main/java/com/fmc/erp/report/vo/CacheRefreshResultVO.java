package com.fmc.erp.report.vo;

import lombok.Data;

/**
 * 缓存刷新结果VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CacheRefreshResultVO {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 状态
     */
    private String status;
}
