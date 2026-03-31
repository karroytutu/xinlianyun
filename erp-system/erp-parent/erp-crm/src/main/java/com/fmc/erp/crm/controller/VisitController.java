package com.fmc.erp.crm.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.VisitCreateDTO;
import com.fmc.erp.crm.dto.VisitQueryDTO;
import com.fmc.erp.crm.service.IVisitService;
import com.fmc.erp.crm.vo.VisitStatisticsVO;
import com.fmc.erp.crm.vo.VisitVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 拜访记录控制器
 * <p>
 * 提供销售人员拜访客户记录管理相关API接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/crm/v1/visits")
@RequiredArgsConstructor
public class VisitController {

    private final IVisitService visitService;

    /**
     * 分页查询拜访记录
     *
     * @param queryDTO 查询条件
     * @return 拜访记录分页列表
     */
    @GetMapping
    public Result<PageResult<VisitVO>> pageVisits(VisitQueryDTO queryDTO) {
        log.info("分页查询拜访记录请求，page: {}, size: {}, customerId: {}, salespersonId: {}",
                queryDTO.getPage(), queryDTO.getSize(), queryDTO.getCustomerId(), queryDTO.getSalespersonId());
        PageResult<VisitVO> pageResult = visitService.pageVisits(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 创建拜访记录
     *
     * @param dto 拜访记录创建DTO
     * @return 创建后的拜访记录信息
     */
    @PostMapping
    @OperationLog(module = "拜访管理", operation = "创建拜访记录", logParams = true)
    public Result<VisitVO> createVisit(@Valid @RequestBody VisitCreateDTO dto) {
        log.info("创建拜访记录请求，customerId: {}, salespersonId: {}, visitType: {}",
                dto.getCustomerId(), dto.getSalespersonId(), dto.getVisitType());
        VisitVO visit = visitService.createVisit(dto);
        return Result.success("创建成功", visit);
    }

    /**
     * 根据ID查询拜访记录详情
     *
     * @param id 拜访记录ID
     * @return 拜访记录详情
     */
    @GetMapping("/{id}")
    public Result<VisitVO> getVisitById(@PathVariable Long id) {
        log.info("查询拜访记录详情请求，id: {}", id);
        VisitVO visit = visitService.getVisitById(id);
        return Result.success("查询成功", visit);
    }

    /**
     * 获取拜访统计数据
     *
     * @param customerId    客户ID（可选）
     * @param salespersonId 销售员ID（可选）
     * @return 拜访统计信息
     */
    @GetMapping("/statistics")
    public Result<VisitStatisticsVO> getVisitStatistics(
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long salespersonId) {
        log.info("获取拜访统计数据请求，customerId: {}, salespersonId: {}", customerId, salespersonId);
        VisitStatisticsVO statistics = visitService.getVisitStatistics(customerId, salespersonId);
        return Result.success("查询成功", statistics);
    }
}
