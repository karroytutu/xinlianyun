package com.fmc.erp.report.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.dto.ReportTemplateCreateDTO;
import com.fmc.erp.report.dto.ReportTemplateQueryDTO;
import com.fmc.erp.report.dto.ReportTemplateUpdateDTO;
import com.fmc.erp.report.service.IReportTemplateService;
import com.fmc.erp.report.vo.CacheRefreshResultVO;
import com.fmc.erp.report.vo.ReportTemplateVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 报表模板控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/report/v1/templates")
@RequiredArgsConstructor
public class ReportTemplateController {

    private final IReportTemplateService templateService;

    @GetMapping
    @RequirePermission("report:template:list")
    public Result<PageResult<ReportTemplateVO>> pageTemplates(
            @RequestParam(required = false) String templateCode,
            @RequestParam(required = false) String templateName,
            @RequestParam(required = false) String reportType,
            @RequestParam(required = false) Integer isActive,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询报表模板");
        ReportTemplateQueryDTO query = new ReportTemplateQueryDTO();
        query.setTemplateCode(templateCode);
        query.setTemplateName(templateName);
        query.setReportType(reportType);
        query.setIsActive(isActive);
        query.setPage(page);
        query.setSize(size);
        return Result.success(templateService.pageTemplates(query));
    }

    @GetMapping("/{id}")
    @RequirePermission("report:template:query")
    public Result<ReportTemplateVO> getTemplateById(@PathVariable Long id) {
        log.info("查询报表模板详情: id={}", id);
        return Result.success(templateService.getTemplateById(id));
    }

    @PostMapping
    @RequirePermission("report:template:create")
    @OperationLog(module = "报表模板", operation = "创建模板", logParams = true)
    public Result<ReportTemplateVO> createTemplate(@Valid @RequestBody ReportTemplateCreateDTO dto) {
        log.info("创建报表模板: code={}", dto.getTemplateCode());
        return Result.success("创建成功", templateService.createTemplate(dto));
    }

    @PutMapping("/{id}")
    @RequirePermission("report:template:update")
    @OperationLog(module = "报表模板", operation = "更新模板", logParams = true)
    public Result<ReportTemplateVO> updateTemplate(@PathVariable Long id, @Valid @RequestBody ReportTemplateUpdateDTO dto) {
        log.info("更新报表模板: id={}", id);
        return Result.success("更新成功", templateService.updateTemplate(id, dto));
    }

    @DeleteMapping("/{id}")
    @RequirePermission("report:template:delete")
    @OperationLog(module = "报表模板", operation = "删除模板")
    public Result<Void> deleteTemplate(@PathVariable Long id) {
        log.info("删除报表模板: id={}", id);
        templateService.deleteTemplate(id);
        return Result.success("删除成功", null);
    }

    @PostMapping("/{id}/refresh")
    @RequirePermission("report:template:refresh")
    @OperationLog(module = "报表模板", operation = "刷新缓存")
    public Result<CacheRefreshResultVO> refreshCache(@PathVariable Long id) {
        log.info("刷新报表缓存: id={}", id);
        return Result.success("刷新任务已提交", templateService.refreshCache(id));
    }
}
