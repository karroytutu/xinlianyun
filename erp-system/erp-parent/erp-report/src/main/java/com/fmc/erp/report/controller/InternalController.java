package com.fmc.erp.report.controller;

import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.CacheRefreshRequestDTO;
import com.fmc.erp.report.service.IReportTemplateService;
import com.fmc.erp.report.vo.ReportTemplateVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 报表服务内部接口控制器
 * <p>
 * 提供给其他微服务调用的内部接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/internal/v1")
@RequiredArgsConstructor
public class InternalController {

    private final IReportTemplateService templateService;

    /**
     * 根据编码查询模板
     *
     * @param code 模板编码
     * @return 模板信息
     */
    @GetMapping("/templates/{code}")
    public Result<ReportTemplateVO> getTemplateByCode(@PathVariable("code") String code) {
        log.info("内部接口-查询报表模板: code={}", code);
        return Result.success(templateService.getTemplateByCode(code));
    }

    /**
     * 查询缓存数据
     *
     * @param templateCode 模板编码
     * @param cacheKey     缓存键
     * @return 缓存数据
     */
    @GetMapping("/cache/{templateCode}")
    public Result<Object> getCacheData(
            @PathVariable("templateCode") String templateCode,
            @RequestParam(value = "cacheKey", required = false) String cacheKey) {
        log.info("内部接口-查询缓存数据: templateCode={}", templateCode);
        // TODO: 实现缓存查询
        return Result.success(new HashMap<>());
    }

    /**
     * 批量刷新缓存
     *
     * @param request 刷新请求
     * @return 刷新结果
     */
    @PostMapping("/cache/refresh")
    public Result<Object> batchRefreshCache(@RequestBody CacheRefreshRequestDTO request) {
        log.info("内部接口-批量刷新缓存: templateCodes={}", request.getTemplateCodes());
        // TODO: 实现批量刷新
        return Result.success("刷新任务已提交");
    }

    /**
     * 获取汇总统计
     *
     * @param types 统计类型
     * @param date  日期
     * @return 汇总数据
     */
    @GetMapping("/statistics/summary")
    public Result<Object> getStatisticsSummary(
            @RequestParam("types") String types,
            @RequestParam(value = "date", required = false) String date) {
        log.info("内部接口-获取汇总统计: types={}", types);
        // TODO: 实现汇总统计
        Map<String, Object> summary = new HashMap<>();
        summary.put("date", date);
        summary.put("types", types);
        return Result.success(summary);
    }
}
