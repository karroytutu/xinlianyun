package com.fmc.erp.report.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 缓存刷新请求DTO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class CacheRefreshRequestDTO {

    /**
     * 模板编码列表
     */
    @NotEmpty(message = "模板编码不能为空")
    private List<String> templateCodes;

    /**
     * 是否强制刷新
     */
    private Boolean forceRefresh = false;
}
