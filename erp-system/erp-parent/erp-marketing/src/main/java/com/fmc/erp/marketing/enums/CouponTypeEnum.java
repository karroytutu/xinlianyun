package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum CouponTypeEnum {

    /**
     * 满减券
     */
    FULL_REDUCTION("FULL_REDUCTION", "满减券"),

    /**
     * 折扣券
     */
    DISCOUNT("DISCOUNT", "折扣券"),

    /**
     * 立减券
     */
    CASH("CASH", "立减券"),

    /**
     * 赠品券
     */
    GIFT("GIFT", "赠品券");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static CouponTypeEnum fromCode(String code) {
        for (CouponTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
