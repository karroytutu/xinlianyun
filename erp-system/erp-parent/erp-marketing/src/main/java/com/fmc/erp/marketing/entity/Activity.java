package com.fmc.erp.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 营销活动实体
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "mkt_activity", autoResultMap = true)
public class Activity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 活动编号
     */
    private String activityNo;

    /**
     * 活动名称
     */
    private String activityName;

    /**
     * 活动类型：PROMOTION-促销活动,COUPON-优惠券活动,COMBINED-组合活动
     */
    private String activityType;

    /**
     * 活动描述
     */
    private String description;

    /**
     * 活动开始时间
     */
    private LocalDateTime startTime;

    /**
     * 活动结束时间
     */
    private LocalDateTime endTime;

    /**
     * 状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,EXECUTING-执行中,SUSPENDED-已暂停,FINISHED-已结束,REJECTED-已驳回
     */
    private String status;

    /**
     * 活动预算
     */
    private BigDecimal budget;

    /**
     * 已使用预算
     */
    private BigDecimal usedBudget;

    /**
     * 目标客户范围：ALL-全部,LEVEL-等级,AREA-区域,NEW-新客户,OLD-老客户
     */
    private String targetCustomerScope;

    /**
     * 目标客户等级ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> targetCustomerLevelIds;

    /**
     * 目标区域ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> targetAreaIds;

    /**
     * 关联促销ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> promotionIds;

    /**
     * 关联优惠券模板ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> couponIds;

    /**
     * KPI目标配置(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object kpiTarget;

    /**
     * KPI实际数据(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object kpiActual;

    /**
     * 审批通过时间
     */
    private LocalDateTime approvedAt;

    /**
     * 审批人ID
     */
    private Long approvedBy;

    /**
     * 备注
     */
    private String remark;
}
