package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 活动状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ActivityStatusEnum {

    /**
     * 草稿
     */
    DRAFT("DRAFT", "草稿"),

    /**
     * 待审批
     */
    PENDING("PENDING", "待审批"),

    /**
     * 已审批
     */
    APPROVED("APPROVED", "已审批"),

    /**
     * 执行中
     */
    EXECUTING("EXECUTING", "执行中"),

    /**
     * 已暂停
     */
    SUSPENDED("SUSPENDED", "已暂停"),

    /**
     * 已结束
     */
    FINISHED("FINISHED", "已结束"),

    /**
     * 已驳回
     */
    REJECTED("REJECTED", "已驳回");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static ActivityStatusEnum fromCode(String code) {
        for (ActivityStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
