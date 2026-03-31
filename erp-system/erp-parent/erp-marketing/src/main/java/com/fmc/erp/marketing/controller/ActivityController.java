package com.fmc.erp.marketing.controller;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.annotation.RequirePermission;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.marketing.dto.ActivityCreateDTO;
import com.fmc.erp.marketing.service.IActivityService;
import com.fmc.erp.marketing.vo.ActivityDetailVO;
import com.fmc.erp.marketing.vo.ActivityVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 营销活动控制器
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/marketing/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final IActivityService activityService;

    /**
     * 分页查询营销活动
     *
     * @param activityNo   活动编号
     * @param activityName 活动名称
     * @param activityType 活动类型
     * @param status       状态
     * @param page         页码
     * @param size         每页大小
     * @return 分页结果
     */
    @GetMapping
    @RequirePermission("marketing:activity:list")
    public Result<PageResult<ActivityVO>> pageActivities(
            @RequestParam(required = false) String activityNo,
            @RequestParam(required = false) String activityName,
            @RequestParam(required = false) String activityType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        log.info("分页查询营销活动请求，page: {}, size: {}", page, size);
        PageResult<ActivityVO> result = activityService.pageActivities(
                activityNo, activityName, activityType, status, page, size);
        return Result.success("查询成功", result);
    }

    /**
     * 查询活动详情
     *
     * @param id 活动ID
     * @return 活动详情
     */
    @GetMapping("/{id}")
    @RequirePermission("marketing:activity:query")
    public Result<ActivityDetailVO> getActivityById(@PathVariable Long id) {
        log.info("查询活动详情请求，id: {}", id);
        ActivityDetailVO activity = activityService.getActivityById(id);
        return Result.success("查询成功", activity);
    }

    /**
     * 创建营销活动
     *
     * @param dto 活动创建DTO
     * @return 创建后的活动信息
     */
    @PostMapping
    @RequirePermission("marketing:activity:create")
    @OperationLog(module = "活动管理", operation = "创建活动", logParams = true)
    public Result<ActivityVO> createActivity(@Valid @RequestBody ActivityCreateDTO dto) {
        log.info("创建营销活动请求，activityName: {}", dto.getActivityName());
        ActivityVO activity = activityService.createActivity(dto);
        return Result.success("创建成功", activity);
    }

    /**
     * 更新营销活动
     *
     * @param id  活动ID
     * @param dto 活动更新DTO
     * @return 更新后的活动信息
     */
    @PutMapping("/{id}")
    @RequirePermission("marketing:activity:update")
    @OperationLog(module = "活动管理", operation = "更新活动", logParams = true)
    public Result<ActivityVO> updateActivity(@PathVariable Long id, @Valid @RequestBody ActivityCreateDTO dto) {
        log.info("更新营销活动请求，id: {}", id);
        ActivityVO activity = activityService.updateActivity(id, dto);
        return Result.success("更新成功", activity);
    }

    /**
     * 删除营销活动
     *
     * @param id 活动ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @RequirePermission("marketing:activity:delete")
    @OperationLog(module = "活动管理", operation = "删除活动")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        log.info("删除营销活动请求，id: {}", id);
        activityService.deleteActivity(id);
        return Result.success("删除成功", null);
    }

    /**
     * 提交审批
     *
     * @param id 活动ID
     * @return 操作结果
     */
    @PutMapping("/{id}/submit")
    @RequirePermission("marketing:activity:submit")
    @OperationLog(module = "活动管理", operation = "提交审批")
    public Result<Void> submitForApproval(@PathVariable Long id) {
        log.info("提交活动审批请求，id: {}", id);
        activityService.submitForApproval(id);
        return Result.success("提交成功", null);
    }

    /**
     * 审批活动
     *
     * @param id       活动ID
     * @param approved 是否通过
     * @param remark   备注
     * @return 操作结果
     */
    @PutMapping("/{id}/approve")
    @RequirePermission("marketing:activity:approve")
    @OperationLog(module = "活动管理", operation = "审批活动", logParams = true)
    public Result<Void> approveActivity(@PathVariable Long id,
                                         @RequestParam Boolean approved,
                                         @RequestParam(required = false) String remark) {
        log.info("审批活动请求，id: {}, approved: {}", id, approved);
        activityService.approveActivity(id, approved, remark);
        return Result.success("审批完成", null);
    }

    /**
     * 暂停活动
     *
     * @param id 活动ID
     * @return 操作结果
     */
    @PutMapping("/{id}/suspend")
    @RequirePermission("marketing:activity:suspend")
    @OperationLog(module = "活动管理", operation = "暂停活动")
    public Result<Void> suspendActivity(@PathVariable Long id) {
        log.info("暂停活动请求，id: {}", id);
        activityService.suspendActivity(id);
        return Result.success("暂停成功", null);
    }

    /**
     * 恢复活动
     *
     * @param id 活动ID
     * @return 操作结果
     */
    @PutMapping("/{id}/resume")
    @RequirePermission("marketing:activity:resume")
    @OperationLog(module = "活动管理", operation = "恢复活动")
    public Result<Void> resumeActivity(@PathVariable Long id) {
        log.info("恢复活动请求，id: {}", id);
        activityService.resumeActivity(id);
        return Result.success("恢复成功", null);
    }

    /**
     * 获取活动效果分析
     *
     * @param id 活动ID
     * @return 活动分析数据
     */
    @GetMapping("/{id}/analytics")
    @RequirePermission("marketing:activity:analytics")
    public Result<Map<String, Object>> getActivityAnalytics(@PathVariable Long id) {
        log.info("获取活动分析请求，id: {}", id);
        Map<String, Object> analytics = activityService.getActivityAnalytics(id);
        return Result.success("查询成功", analytics);
    }
}
