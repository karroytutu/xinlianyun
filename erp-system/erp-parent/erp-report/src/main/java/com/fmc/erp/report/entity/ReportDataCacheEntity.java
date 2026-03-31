package com.fmc.erp.report.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 报表数据缓存实体类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("rpt_data_cache")
public class ReportDataCacheEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 缓存键
     */
    private String cacheKey;

    /**
     * 缓存数据（JSONB格式）
     */
    @TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private Object cacheData;

    /**
     * 数据条数
     */
    private Integer dataCount;

    /**
     * 数据大小（字节）
     */
    private Long dataSizeBytes;

    /**
     * 缓存生成时间
     */
    private LocalDateTime cacheTime;

    /**
     * 缓存过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否有效（0无效/1有效）
     */
    private Integer isValid;

    /**
     * 错误信息
     */
    private String errorMessage;
}
