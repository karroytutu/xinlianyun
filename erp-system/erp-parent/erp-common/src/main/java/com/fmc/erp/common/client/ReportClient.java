package com.fmc.erp.common.client;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.common.dto.report.ReportCacheDTO;
import com.fmc.erp.common.dto.report.ReportTemplateDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 报表服务 Feign Client
 * <p>
 * 提供报表模板查询、缓存数据查询等接口，供其他微服务调用
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@FeignClient(name = "report-svc", contextId = "reportClient")
public interface ReportClient {

    /**
     * 根据编码查询报表模板
     *
     * @param code 模板编码
     * @return 模板信息
     */
    @GetMapping("/report/internal/v1/templates/{code}")
    Result<ReportTemplateDTO> getTemplateByCode(@PathVariable("code") String code);

    /**
     * 查询报表缓存数据
     *
     * @param templateCode 模板编码
     * @param cacheKey     缓存键
     * @return 缓存数据
     */
    @GetMapping("/report/internal/v1/cache/{templateCode}")
    Result<ReportCacheDTO> getCacheData(
            @PathVariable("templateCode") String templateCode,
            @RequestParam(value = "cacheKey", required = false) String cacheKey);

    /**
     * 批量刷新报表缓存
     *
     * @param request 刷新请求
     * @return 刷新结果
     */
    @PostMapping("/report/internal/v1/cache/refresh")
    Result<Map<String, Object>> batchRefreshCache(@RequestBody Map<String, Object> request);

    /**
     * 获取汇总统计数据
     *
     * @param types 统计类型，逗号分隔：sales,inventory,finance,delivery
     * @param date  查询日期，默认当天
     * @return 汇总统计数据
     */
    @GetMapping("/report/internal/v1/statistics/summary")
    Result<Map<String, Object>> getStatisticsSummary(
            @RequestParam("types") String types,
            @RequestParam(value = "date", required = false) String date);
}
