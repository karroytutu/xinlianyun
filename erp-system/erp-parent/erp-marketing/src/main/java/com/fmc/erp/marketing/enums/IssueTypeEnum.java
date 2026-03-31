package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券发放方式枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum IssueTypeEnum {

    /**
     * 系统自动发放
     */
    SYSTEM("SYSTEM", "系统自动发放"),

    /**
     * 手动发放
     */
    MANUAL("MANUAL", "手动发放"),

    /**
     * 活动发放
     */
    ACTIVITY("ACTIVITY", "活动发放");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static IssueTypeEnum fromCode(String code) {
        for (IssueTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
