package com.fmc.erp.marketing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fmc.erp.marketing.entity.Activity;
import com.fmc.erp.marketing.vo.ActivityVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 营销活动 Mapper 接口
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

    /**
     * 查询活动详情（含关联促销、优惠券信息）
     *
     * @param id 活动ID
     * @return 活动详情VO
     */
    ActivityVO selectActivityDetailById(@Param("id") Long id);

    /**
     * 查询当前执行中的活动列表
     *
     * @return 执行中的活动列表
     */
    List<Activity> selectExecutingActivities();

    /**
     * 查询需要启动的活动列表（已审批且到开始时间）
     *
     * @return 需要启动的活动列表
     */
    List<Activity> selectActivitiesToStart();

    /**
     * 查询需要结束的活动列表（执行中且到结束时间）
     *
     * @return 需要结束的活动列表
     */
    List<Activity> selectActivitiesToEnd();

    /**
     * 更新活动预算使用金额
     *
     * @param id     活动ID
     * @param amount 增加金额
     * @return 影响行数
     */
    int updateUsedBudget(@Param("id") Long id, @Param("amount") java.math.BigDecimal amount);
}
