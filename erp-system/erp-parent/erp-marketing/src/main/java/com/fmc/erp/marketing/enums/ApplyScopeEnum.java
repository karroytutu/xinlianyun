package com.fmc.erp.marketing.enums;

import lombok.Getter;

/**
 * 优惠券适用范围枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ApplyScopeEnum {

    ALL("ALL", "全部商品"),
    PRODUCT("PRODUCT", "指定商品"),
    CATEGORY("CATEGORY", "指定分类");

    private final String code;
    private final String desc;

    ApplyScopeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举对象
     */
    public static ApplyScopeEnum getByCode(String code) {
        for (ApplyScopeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
