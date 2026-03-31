package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 活动类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ActivityTypeEnum {

    /**
     * 促销活动
     */
    PROMOTION("PROMOTION", "促销活动"),

    /**
     * 优惠券活动
     */
    COUPON("COUPON", "优惠券活动"),

    /**
     * 组合活动
     */
    COMBINED("COMBINED", "组合活动");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static ActivityTypeEnum fromCode(String code) {
        for (ActivityTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
