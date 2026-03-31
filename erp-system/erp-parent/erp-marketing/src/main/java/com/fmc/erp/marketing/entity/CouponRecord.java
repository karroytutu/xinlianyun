package com.fmc.erp.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fmc.erp.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券发放记录实体
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("mkt_coupon_record")
public class CouponRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 优惠券唯一编号
     */
    private String couponNo;

    /**
     * 优惠券模板ID
     */
    private Long couponId;

    /**
     * 领取客户ID
     */
    private Long customerId;

    /**
     * 客户名称（冗余存储）
     */
    private String customerName;

    /**
     * 状态：ISSUED-已发放,USED-已使用,EXPIRED-已过期
     */
    private String status;

    /**
     * 优惠值（从模板复制）
     */
    private BigDecimal discountValue;

    /**
     * 最低订单金额门槛（从模板复制）
     */
    private BigDecimal minOrderAmount;

    /**
     * 最大优惠金额（从模板复制）
     */
    private BigDecimal maxDiscountAmount;

    /**
     * 有效期开始时间
     */
    private LocalDateTime validStartTime;

    /**
     * 有效期结束时间
     */
    private LocalDateTime validEndTime;

    /**
     * 发放时间
     */
    private LocalDateTime issuedAt;

    /**
     * 发放人ID（系统发放为空）
     */
    private Long issuedBy;

    /**
     * 发放方式：SYSTEM-系统自动,MANUAL-手动,ACTIVITY-活动发放
     */
    private String issueType;

    /**
     * 来源活动ID
     */
    private Long activityId;

    /**
     * 使用时间
     */
    private LocalDateTime usedAt;

    /**
     * 使用人ID
     */
    private Long usedBy;

    /**
     * 使用的订单编号
     */
    private String orderNo;

    /**
     * 使用时的订单金额
     */
    private BigDecimal orderAmount;

    /**
     * 实际优惠金额
     */
    private BigDecimal discountAmount;
}
