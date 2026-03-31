package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 促销类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum PromotionTypeEnum {

    /**
     * 特价促销
     */
    SPECIAL_PRICE("SPECIAL_PRICE", "特价促销"),

    /**
     * 满减促销
     */
    FULL_REDUCTION("FULL_REDUCTION", "满减促销"),

    /**
     * 满赠促销
     */
    FULL_GIFT("FULL_GIFT", "满赠促销");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static PromotionTypeEnum fromCode(String code) {
        for (PromotionTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
