package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 有效期类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ValidTypeEnum {

    /**
     * 固定日期
     */
    FIXED_DATE("FIXED_DATE", "固定日期"),

    /**
     * 相对天数
     */
    RELATIVE_DAYS("RELATIVE_DAYS", "相对天数");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static ValidTypeEnum fromCode(String code) {
        for (ValidTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
