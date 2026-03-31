package com.fmc.erp.marketing.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.marketing.dto.PromotionApproveDTO;
import com.fmc.erp.marketing.dto.PromotionCreateDTO;
import com.fmc.erp.marketing.dto.PromotionUpdateDTO;
import com.fmc.erp.marketing.service.IPromotionService;
import com.fmc.erp.marketing.vo.PromotionDetailVO;
import com.fmc.erp.marketing.vo.PromotionVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 促销方案控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/marketing/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final IPromotionService promotionService;

    /**
     * 分页查询促销方案
     *
     * @param promotionNo     促销编号
     * @param promotionName   促销名称
     * @param promotionType   促销类型
     * @param status          状态
     * @param startTimeBegin  开始时间起
     * @param startTimeEnd    开始时间止
     * @param activityId      活动ID
     * @param page            页码
     * @param size            每页大小
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("marketing:promotion:list")
    public Result<PageResult<PromotionVO>> pagePromotions(
            @RequestParam(required = false) String promotionNo,
            @RequestParam(required = false) String promotionName,
            @RequestParam(required = false) String promotionType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTimeBegin,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTimeEnd,
            @RequestParam(required = false) Long activityId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询促销方案请求，page: {}, size: {}", page, size);
        PageResult<PromotionVO> result = promotionService.pagePromotions(
                promotionNo, promotionName, promotionType, status,
                startTimeBegin, startTimeEnd, activityId, page, size);
        return Result.success("查询成功", result);
    }

    /**
     * 查询促销方案详情
     *
     * @param id 促销方案ID
     * @return 促销方案详情
     */
    @GetMapping("/{id}")
    @RequirePermission("marketing:promotion:query")
    public Result<PromotionDetailVO> getPromotionById(@PathVariable Long id) {
        log.info("查询促销方案详情请求，id: {}", id);
        PromotionDetailVO promotion = promotionService.getPromotionById(id);
        return Result.success("查询成功", promotion);
    }

    /**
     * 创建促销方案
     *
     * @param dto 促销方案创建DTO
     * @return 创建后的促销方案信息
     */
    @PostMapping
    @RequirePermission("marketing:promotion:create")
    @OperationLog(module = "促销管理", operation = "创建促销方案", logParams = true)
    public Result<PromotionVO> createPromotion(@Valid @RequestBody PromotionCreateDTO dto) {
        log.info("创建促销方案请求，promotionName: {}", dto.getPromotionName());
        PromotionVO promotion = promotionService.createPromotion(dto);
        return Result.success("创建成功", promotion);
    }

    /**
     * 更新促销方案
     *
     * @param id  促销方案ID
     * @param dto 促销方案更新DTO
     * @return 更新后的促销方案信息
     */
    @PutMapping("/{id}")
    @RequirePermission("marketing:promotion:update")
    @OperationLog(module = "促销管理", operation = "更新促销方案", logParams = true)
    public Result<PromotionVO> updatePromotion(@PathVariable Long id, @Valid @RequestBody PromotionUpdateDTO dto) {
        log.info("更新促销方案请求，id: {}", id);
        PromotionVO promotion = promotionService.updatePromotion(id, dto);
        return Result.success("更新成功", promotion);
    }

    /**
     * 删除促销方案
     *
     * @param id 促销方案ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("marketing:promotion:delete")
    @OperationLog(module = "促销管理", operation = "删除促销方案")
    public Result<Void> deletePromotion(@PathVariable Long id) {
        log.info("删除促销方案请求，id: {}", id);
        promotionService.deletePromotion(id);
        return Result.success("删除成功", null);
    }

    /**
     * 提交审批
     *
     * @param id 促销方案ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("marketing:promotion:submit")
    @OperationLog(module = "促销管理", operation = "提交审批")
    public Result<Void> submitForApproval(@PathVariable Long id) {
        log.info("提交促销方案审批请求，id: {}", id);
        promotionService.submitForApproval(id);
        return Result.success("提交成功", null);
    }

    /**
     * 审批促销方案
     *
     * @param id  促销方案ID
     * @param dto 审批DTO
     * @return 操作结果
     */
    @PutMapping("/{id}/approve")
    @RequirePermission("marketing:promotion:approve")
    @OperationLog(module = "促销管理", operation = "审批促销方案", logParams = true)
    public Result<Void> approvePromotion(@PathVariable Long id, @Valid @RequestBody PromotionApproveDTO dto) {
        log.info("审批促销方案请求，id: {}, approved: {}", id, dto.getApproved());
        promotionService.approvePromotion(id, dto);
        return Result.success("审批完成", null);
    }

    /**
     * 启用促销方案
     *
     * @param id 促销方案ID
     * @return 操作结果
     */
    @PutMapping("/{id}/activate")
    @RequirePermission("marketing:promotion:activate")
    @OperationLog(module = "促销管理", operation = "启用促销方案")
    public Result<Void> activatePromotion(@PathVariable Long id) {
        log.info("启用促销方案请求，id: {}", id);
        promotionService.activatePromotion(id);
        return Result.success("启用成功", null);
    }

    /**
     * 暂停促销方案
     *
     * @param id     促销方案ID
     * @param remark 备注
     * @return 操作结果
     */
    @PutMapping("/{id}/suspend")
    @RequirePermission("marketing:promotion:suspend")
    @OperationLog(module = "促销管理", operation = "暂停促销方案")
    public Result<Void> suspendPromotion(@PathVariable Long id, @RequestParam(required = false) String remark) {
        log.info("暂停促销方案请求，id: {}", id);
        promotionService.suspendPromotion(id, remark);
        return Result.success("暂停成功", null);
    }

    /**
     * 结束促销方案
     *
     * @param id 促销方案ID
     * @return 操作结果
     */
    @PutMapping("/{id}/finish")
    @RequirePermission("marketing:promotion:finish")
    @OperationLog(module = "促销管理", operation = "结束促销方案")
    public Result<Void> finishPromotion(@PathVariable Long id) {
        log.info("结束促销方案请求，id: {}", id);
        promotionService.finishPromotion(id);
        return Result.success("结束成功", null);
    }
}
