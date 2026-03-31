package com.fmc.erp.common.dto.report;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 报表缓存数据 DTO
 * <p>
 * 供其他微服务调用报表服务时使用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class ReportCacheDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 缓存ID
     */
    private Long id;

    /**
     * 模板ID
     */
    private Long templateId;

    /**
     * 模板编码
     */
    private String templateCode;

    /**
     * 缓存键
     */
    private String cacheKey;

    /**
     * 缓存数据
     */
    private Object cacheData;

    /**
     * 缓存时间
     */
    private LocalDateTime cacheTime;

    /**
     * 过期时间
     */
    private LocalDateTime expireTime;

    /**
     * 是否有效：0-无效，1-有效
     */
    private Integer isValid;
}
