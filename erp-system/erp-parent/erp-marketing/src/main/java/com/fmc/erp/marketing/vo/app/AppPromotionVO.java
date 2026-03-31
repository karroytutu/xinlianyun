package com.fmc.erp.marketing.vo.app;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * C端促销活动VO
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class AppPromotionVO {

    /**
     * 促销ID
     */
    private Long promotionId;

    /**
     * 促销名称
     */
    private String promotionName;

    /**
     * 促销类型：SPECIAL_PRICE-特价,FULL_REDUCTION-满减,FULL_GIFT-满赠
     */
    private String promotionType;

    /**
     * 促销类型名称
     */
    private String promotionTypeName;

    /**
     * 促销描述
     */
    private String description;

    /**
     * 生效开始时间
     */
    private LocalDateTime startTime;

    /**
     * 生效结束时间
     */
    private LocalDateTime endTime;

    /**
     * 优惠规则描述（如"满100减10"）
     */
    private String rules;
}
