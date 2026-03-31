package com.fmc.erp.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券模板实体
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "mkt_coupon", autoResultMap = true)
public class Coupon extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券模板编号
     */
    private String couponNo;

    /**
     * 优惠券名称
     */
    private String couponName;

    /**
     * 优惠券类型：FULL_REDUCTION-满减券,DISCOUNT-折扣券,CASH-立减券,GIFT-赠品券
     */
    private String couponType;

    /**
     * 关联促销ID
     */
    private Long promotionId;

    /**
     * 关联活动ID
     */
    private Long activityId;

    /**
     * 优惠券描述
     */
    private String description;

    /**
     * 优惠值：满减券/立减券为金额，折扣券为折扣率
     */
    private BigDecimal discountValue;

    /**
     * 最低订单金额门槛
     */
    private BigDecimal minOrderAmount;

    /**
     * 最大优惠金额（折扣券专用）
     */
    private BigDecimal maxDiscountAmount;

    /**
     * 有效期类型：FIXED_DATE-固定日期,RELATIVE_DAYS-相对天数
     */
    private String validType;

    /**
     * 固定有效期-开始日期
     */
    private LocalDate validStartDate;

    /**
     * 固定有效期-结束日期
     */
    private LocalDate validEndDate;

    /**
     * 相对有效期-天数
     */
    private Integer validDays;

    /**
     * 发放总数量
     */
    private Integer totalQuantity;

    /**
     * 已发放数量
     */
    private Integer issuedQuantity;

    /**
     * 已使用数量
     */
    private Integer usedQuantity;

    /**
     * 每人限领数量
     */
    private Integer perLimit;

    /**
     * 适用范围：ALL-全部,PRODUCT-指定商品,CATEGORY-指定分类
     */
    private String applyScope;

    /**
     * 适用商品ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> applyProductIds;

    /**
     * 适用分类ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> applyCategoryIds;

    /**
     * 客户范围：ALL-全部,LEVEL-指定等级,SPECIFIC-指定客户
     */
    private String customerScope;

    /**
     * 适用客户等级ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> customerLevelIds;

    /**
     * 指定客户ID列表(JSONB)
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> customerIds;

    /**
     * 状态：DRAFT-草稿,PENDING-待审批,APPROVED-已审批,RELEASING-发放中,ISSUED-已发放,EXHAUSTED-已用尽,REJECTED-已驳回
     */
    private String status;

    /**
     * 发放开始时间
     */
    private LocalDateTime issueStartTime;

    /**
     * 发放结束时间
     */
    private LocalDateTime issueEndTime;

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
