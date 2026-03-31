package com.fmc.erp.marketing.enums;

import lombok.Getter;

/**
 * 目标客户范围枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum TargetCustomerScopeEnum {

    ALL("ALL", "全部客户"),
    LEVEL("LEVEL", "客户等级"),
    AREA("AREA", "区域"),
    NEW("NEW", "新客户"),
    OLD("OLD", "老客户");

    private final String code;
    private final String desc;

    TargetCustomerScopeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据code获取枚举
     *
     * @param code 编码
     * @return 枚举对象
     */
    public static TargetCustomerScopeEnum getByCode(String code) {
        for (TargetCustomerScopeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
