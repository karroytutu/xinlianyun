package com.fmc.erp.marketing.enums;

import lombok.Getter;

/**
 * 适用范围枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ApplicableScopeEnum {

    ALL("ALL", "全部"),
    CUSTOMER_LEVEL("CUSTOMER_LEVEL", "客户等级"),
    PRODUCT("PRODUCT", "指定商品"),
    CUSTOMER("CUSTOMER", "指定客户");

    private final String code;
    private final String desc;

    ApplicableScopeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举对象
     */
    public static ApplicableScopeEnum getByCode(String code) {
        for (ApplicableScopeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
