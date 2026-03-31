package com.fmc.erp.marketing.enums;

import lombok.Getter;

/**
 * 客户范围枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum CustomerScopeEnum {

    ALL("ALL", "全部客户"),
    LEVEL("LEVEL", "指定等级"),
    SPECIFIC("SPECIFIC", "指定客户");

    private final String code;
    private final String desc;

    CustomerScopeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举对象
     */
    public static CustomerScopeEnum getByCode(String code) {
        for (CustomerScopeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
