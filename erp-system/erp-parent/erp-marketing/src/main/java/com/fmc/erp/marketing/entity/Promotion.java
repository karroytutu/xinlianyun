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
 * 促销方案实体
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "mkt_promotion", autoResultMap = true)
public class Promotion extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 促销编号
     */
    private String promotionNo;

    /**
     * 促销名称
     */
    private String promotionName;

    /**
     * 促销类型：SPECIAL_PRICE-特价,FULL_REDUCTION-满减,FULL_GIFT-满赠
     */
    private String promotionType;

    /**
     * 关联活动ID
     */
    private Long activityId;

    /**
     * 促销描述
     */
    private String description;

    /**
     * 促销规则配置(JSON格式)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Object ruleConfig;

    /**
     * 生效开始时间
     */
    private LocalDateTime startTime;

    /**
     * 生效结束时间
     */
    private LocalDateTime endTime;

    /**
     * 状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,ACTIVE-生效中,SUSPENDED-已暂停,FINISHED-已结束,REJECTED-已驳回
     */
    private String status;

    /**
     * 适用范围：ALL-全部,CUSTOMER_LEVEL-客户等级,PRODUCT-指定商品,CUSTOMER-指定客户
     */
    private String applicableScope;

    /**
     * 适用客户等级ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> customerLevelIds;

    /**
     * 适用仓库ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> warehouseIds;

    /**
     * 适用商品ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> productIds;

    /**
     * 指定客户ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> customerIds;

    /**
     * 优先级（数值越小优先级越高）
     */
    private Integer priority;

    /**
     * 最大使用次数限制
     */
    private Integer maxUsageCount;

    /**
     * 已使用次数
     */
    private Integer usedCount;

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
