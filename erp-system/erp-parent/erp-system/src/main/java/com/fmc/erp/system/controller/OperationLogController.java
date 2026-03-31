package com.fmc.erp.system.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.system.dto.LogQueryDTO;
import com.fmc.erp.system.service.IOperationLogService;
import com.fmc.erp.system.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 操作日志控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/system/logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final IOperationLogService operationLogService;

    /**
     * 分页查询操作日志
     *
     * @param username      用户名
     * @param operationType 操作类型
     * @param status        操作状态
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param page          页码
     * @param size          每页大小
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("system:log:list")
    public Result<PageResult<OperationLogVO>> pageLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询操作日志请求，page: {}, size: {}", page, size);
        LogQueryDTO query = new LogQueryDTO();
        query.setUsername(username);
        query.setOperationType(operationType);
        query.setStatus(status);
        query.setStartTime(startTime);
        query.setEndTime(endTime);
        query.setPage(page);
        query.setSize(size);
        PageResult<OperationLogVO> result = operationLogService.pageLogs(query);
        return Result.success("查询成功", result);
    }

    /**
     * 查询日志详情
     *
     * @param id 日志ID
     * @return 日志详情
     */
    @GetMapping("/{id}")
    @RequirePermission("system:log:query")
    public Result<OperationLogVO> getLogById(@PathVariable Long id) {
        log.info("查询日志详情请求，id: {}", id);
        OperationLogVO logVO = operationLogService.getLogById(id);
        return Result.success("查询成功", logVO);
    }

    /**
     * 导出日志
     * <p>
     * 暂时返回简单的JSON数据列表，后续可扩展为Excel导出
     * </p>
     *
     * @param username      用户名
     * @param operationType 操作类型
     * @param status        操作状态
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @return 日志列表
     */
    @GetMapping("/export")
    @RequirePermission("system:log:export")
    @OperationLog(module = "操作日志", operation = "导出日志")
    public Result<List<OperationLogVO>> exportLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        log.info("导出日志请求");
        // 暂时返回空列表，后续可扩展为实际导出逻辑
        // 实际导出时，可以查询所有符合条件的日志并生成Excel文件
        return Result.success("导出成功", Collections.emptyList());
    }
}
