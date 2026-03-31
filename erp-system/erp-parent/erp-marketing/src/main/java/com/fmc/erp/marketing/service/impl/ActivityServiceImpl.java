package com.fmc.erp.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.marketing.dto.ActivityCreateDTO;
import com.fmc.erp.marketing.entity.Activity;
import com.fmc.erp.marketing.enums.ActivityStatusEnum;
import com.fmc.erp.marketing.enums.ActivityTypeEnum;
import com.fmc.erp.marketing.mapper.ActivityMapper;
import com.fmc.erp.marketing.service.IActivityService;
import com.fmc.erp.marketing.vo.ActivityDetailVO;
import com.fmc.erp.marketing.vo.ActivityVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements IActivityService {

    private final ActivityMapper activityMapper;

    @Override
    public PageResult<ActivityVO> pageActivities(String activityNo, String activityName,
                                                  String activityType, String status,
                                                  Integer page, Integer size) {
        Page<Activity> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getIsDeleted, 0);
        
        if (activityNo != null && !activityNo.isEmpty()) {
            wrapper.like(Activity::getActivityNo, activityNo);
        }
        if (activityName != null && !activityName.isEmpty()) {
            wrapper.like(Activity::getActivityName, activityName);
        }
        if (activityType != null && !activityType.isEmpty()) {
            wrapper.eq(Activity::getActivityType, activityType);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Activity::getStatus, status);
        }
        wrapper.orderByDesc(Activity::getCreatedAt);
        
        Page<Activity> result = activityMapper.selectPage(pageParam, wrapper);
        List<ActivityVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public ActivityDetailVO getActivityById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        return convertToDetailVO(activity);
    }

    @Override
    @Transactional
    public ActivityVO createActivity(ActivityCreateDTO dto) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(dto, activity);
        activity.setActivityNo(generateActivityNo());
        activity.setStatus(ActivityStatusEnum.DRAFT.getCode());
        activity.setUsedBudget(BigDecimal.ZERO);
        activityMapper.insert(activity);
        log.info("创建营销活动成功，activityNo: {}", activity.getActivityNo());
        return convertToVO(activity);
    }

    @Override
    @Transactional
    public ActivityVO updateActivity(Long id, ActivityCreateDTO dto) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        if (!ActivityStatusEnum.DRAFT.getCode().equals(activity.getStatus())
                && !ActivityStatusEnum.REJECTED.getCode().equals(activity.getStatus())) {
            throw new BizException(600302, "只有草稿或已驳回状态的活动可以修改");
        }
        BeanUtils.copyProperties(dto, activity, "id");
        activity.setId(id);
        activityMapper.updateById(activity);
        return convertToVO(activity);
    }

    @Override
    @Transactional
    public void deleteActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        if (!ActivityStatusEnum.DRAFT.getCode().equals(activity.getStatus())) {
            throw new BizException(600302, "只有草稿状态的活动可以删除");
        }
        activityMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void submitForApproval(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        if (!ActivityStatusEnum.DRAFT.getCode().equals(activity.getStatus())
                && !ActivityStatusEnum.REJECTED.getCode().equals(activity.getStatus())) {
            throw new BizException(600302, "当前状态不允许提交审批");
        }
        activity.setStatus(ActivityStatusEnum.PENDING.getCode());
        activityMapper.updateById(activity);
    }

    @Override
    @Transactional
    public void approveActivity(Long id, Boolean approved, String remark) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        if (!ActivityStatusEnum.PENDING.getCode().equals(activity.getStatus())) {
            throw new BizException(600302, "只有待审批状态的活动可以审批");
        }
        if (approved) {
            activity.setStatus(ActivityStatusEnum.APPROVED.getCode());
            activity.setApprovedAt(LocalDateTime.now());
        } else {
            activity.setStatus(ActivityStatusEnum.REJECTED.getCode());
        }
        activity.setRemark(remark);
        activityMapper.updateById(activity);
    }

    @Override
    @Transactional
    public void suspendActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        if (!ActivityStatusEnum.EXECUTING.getCode().equals(activity.getStatus())) {
            throw new BizException(600302, "只有执行中的活动可以暂停");
        }
        activity.setStatus(ActivityStatusEnum.SUSPENDED.getCode());
        activityMapper.updateById(activity);
        log.info("暂停营销活动成功，activityId: {}", id);
    }

    @Override
    @Transactional
    public void resumeActivity(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        if (!ActivityStatusEnum.SUSPENDED.getCode().equals(activity.getStatus())) {
            throw new BizException(600302, "只有已暂停的活动可以恢复");
        }
        activity.setStatus(ActivityStatusEnum.EXECUTING.getCode());
        activityMapper.updateById(activity);
        log.info("恢复营销活动成功，activityId: {}", id);
    }

    @Override
    public Map<String, Object> getActivityAnalytics(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BizException(600301, "营销活动不存在");
        }
        
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("activityId", id);
        analytics.put("activityNo", activity.getActivityNo());
        analytics.put("activityName", activity.getActivityName());
        analytics.put("status", activity.getStatus());
        analytics.put("budget", activity.getBudget());
        analytics.put("usedBudget", activity.getUsedBudget());
        
        // 计算预算使用率
        if (activity.getBudget() != null && activity.getBudget().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal usageRate = activity.getUsedBudget()
                    .multiply(new BigDecimal("100"))
                    .divide(activity.getBudget(), 2, BigDecimal.ROUND_HALF_UP);
            analytics.put("budgetUsageRate", usageRate + "%");
        } else {
            analytics.put("budgetUsageRate", "0%");
        }
        
        // 关联促销和优惠券数量
        List<Long> promotionIds = activity.getPromotionIds();
        List<Long> couponIds = activity.getCouponIds();
        analytics.put("promotionCount", promotionIds != null ? promotionIds.size() : 0);
        analytics.put("couponCount", couponIds != null ? couponIds.size() : 0);
        
        // KPI数据
        analytics.put("kpiTarget", activity.getKpiTarget());
        analytics.put("kpiActual", activity.getKpiActual());
        
        return analytics;
    }

    private String generateActivityNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String seq = String.format("%04d", (int) (Math.random() * 10000));
        return "ACT" + date + seq;
    }

    private ActivityVO convertToVO(Activity activity) {
        ActivityVO vo = new ActivityVO();
        BeanUtils.copyProperties(activity, vo);
        ActivityTypeEnum typeEnum = ActivityTypeEnum.fromCode(activity.getActivityType());
        if (typeEnum != null) {
            vo.setActivityTypeDesc(typeEnum.getDesc());
        }
        ActivityStatusEnum statusEnum = ActivityStatusEnum.fromCode(activity.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        // 统计关联数量
        if (activity.getPromotionIds() != null) {
            vo.setPromotionCount(activity.getPromotionIds().size());
        }
        if (activity.getCouponIds() != null) {
            vo.setCouponCount(activity.getCouponIds().size());
        }
        return vo;
    }

    private ActivityDetailVO convertToDetailVO(Activity activity) {
        ActivityDetailVO vo = new ActivityDetailVO();
        BeanUtils.copyProperties(activity, vo);
        ActivityTypeEnum typeEnum = ActivityTypeEnum.fromCode(activity.getActivityType());
        if (typeEnum != null) {
            vo.setActivityTypeDesc(typeEnum.getDesc());
        }
        ActivityStatusEnum statusEnum = ActivityStatusEnum.fromCode(activity.getStatus());
        if (statusEnum != null) {
            vo.setStatusDesc(statusEnum.getDesc());
        }
        return vo;
    }
}
