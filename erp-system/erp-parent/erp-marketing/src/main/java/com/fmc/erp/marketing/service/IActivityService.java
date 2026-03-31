package com.fmc.erp.marketing.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.marketing.dto.ActivityCreateDTO;
import com.fmc.erp.marketing.vo.ActivityDetailVO;
import com.fmc.erp.marketing.vo.ActivityVO;

import java.util.Map;

/**
 * 营销活动服务接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IActivityService {

    /**
     * 分页查询营销活动
     */
    PageResult<ActivityVO> pageActivities(String activityNo, String activityName,
                                          String activityType, String status,
                                          Integer page, Integer size);

    /**
     * 根据ID查询活动详情
     */
    ActivityDetailVO getActivityById(Long id);

    /**
     * 创建营销活动
     */
    ActivityVO createActivity(ActivityCreateDTO dto);

    /**
     * 更新营销活动
     */
    ActivityVO updateActivity(Long id, ActivityCreateDTO dto);

    /**
     * 删除营销活动
     */
    void deleteActivity(Long id);

    /**
     * 提交审批
     */
    void submitForApproval(Long id);

    /**
     * 审批活动
     */
    void approveActivity(Long id, Boolean approved, String remark);

    /**
     * 暂停活动
     */
    void suspendActivity(Long id);

    /**
     * 恢复活动
     */
    void resumeActivity(Long id);

    /**
     * 获取活动效果分析
     */
    Map<String, Object> getActivityAnalytics(Long id);
}
