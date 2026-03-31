package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum CouponStatusEnum {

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
     * 发放中
     */
    RELEASING("RELEASING", "发放中"),

    /**
     * 已发放
     */
    ISSUED("ISSUED", "已发放"),

    /**
     * 已用尽
     */
    EXHAUSTED("EXHAUSTED", "已用尽"),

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
    public static CouponStatusEnum fromCode(String code) {
        for (CouponStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
