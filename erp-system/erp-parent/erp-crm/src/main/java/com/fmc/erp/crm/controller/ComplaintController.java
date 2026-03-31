package com.fmc.erp.crm.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.crm.dto.ComplaintCreateDTO;
import com.fmc.erp.crm.dto.ComplaintHandleDTO;
import com.fmc.erp.crm.dto.ComplaintQueryDTO;
import com.fmc.erp.crm.dto.StatusChangeDTO;
import com.fmc.erp.crm.service.IComplaintService;
import com.fmc.erp.crm.vo.ComplaintVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 投诉建议控制器
 * <p>
 * 提供客户投诉建议管理相关API接口
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/crm/v1/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final IComplaintService complaintService;

    /**
     * 分页查询投诉建议
     *
     * @param queryDTO 查询条件
     * @return 投诉建议分页列表
     */
    @GetMapping
    public Result<PageResult<ComplaintVO>> pageComplaints(ComplaintQueryDTO queryDTO) {
        log.info("分页查询投诉建议请求，page: {}, size: {}, customerId: {}, status: {}",
                queryDTO.getPage(), queryDTO.getSize(), queryDTO.getCustomerId(), queryDTO.getStatus());
        PageResult<ComplaintVO> pageResult = complaintService.pageComplaints(queryDTO);
        return Result.success("查询成功", pageResult);
    }

    /**
     * 创建投诉建议
     *
     * @param dto 投诉建议创建DTO
     * @return 创建后的投诉建议信息
     */
    @PostMapping
    @OperationLog(module = "投诉管理", operation = "创建投诉建议", logParams = true)
    public Result<ComplaintVO> createComplaint(@Valid @RequestBody ComplaintCreateDTO dto) {
        log.info("创建投诉建议请求，customerId: {}, complaintType: {}, title: {}",
                dto.getCustomerId(), dto.getComplaintType(), dto.getTitle());
        ComplaintVO complaint = complaintService.createComplaint(dto);
        return Result.success("创建成功", complaint);
    }

    /**
     * 处理投诉建议
     *
     * @param id  投诉记录ID
     * @param dto 处理DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/handle")
    @OperationLog(module = "投诉管理", operation = "处理投诉建议", logParams = true)
    public Result<Void> handleComplaint(@PathVariable Long id, @Valid @RequestBody ComplaintHandleDTO dto) {
        log.info("处理投诉建议请求，id: {}, handlerId: {}, handlerName: {}",
                id, dto.getHandlerId(), dto.getHandlerName());
        complaintService.handleComplaint(id, dto);
        return Result.success("处理成功", null);
    }

    /**
     * 变更投诉状态
     *
     * @param id  投诉记录ID
     * @param dto 状态变更DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    @OperationLog(module = "投诉管理", operation = "变更投诉状态")
    public Result<Void> changeComplaintStatus(@PathVariable Long id, @Valid @RequestBody StatusChangeDTO dto) {
        log.info("变更投诉状态请求，id: {}, status: {}", id, dto.getStatus());
        complaintService.changeComplaintStatus(id, dto);
        return Result.success("操作成功", null);
    }

    /**
     * 满意度评价
     *
     * @param id           投诉记录ID
     * @param satisfaction 满意度评分（1-5）
     * @param feedback     客户反馈
     * @return 操作结果
     */
    @PutMapping("/{id}/satisfaction")
    @OperationLog(module = "投诉管理", operation = "满意度评价")
    public Result<Void> evaluateSatisfaction(
            @PathVariable Long id,
            @RequestParam Integer satisfaction,
            @RequestParam(required = false) String feedback) {
        log.info("满意度评价请求，id: {}, satisfaction: {}", id, satisfaction);
        complaintService.evaluateSatisfaction(id, satisfaction, feedback);
        return Result.success("评价成功", null);
    }
}
