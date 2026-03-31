package com.fmc.erp.marketing.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 优惠券发放记录状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum CouponRecordStatusEnum {

    /**
     * 已发放
     */
    ISSUED("ISSUED", "已发放"),

    /**
     * 已使用
     */
    USED("USED", "已使用"),

    /**
     * 已过期
     */
    EXPIRED("EXPIRED", "已过期");

    private final String code;
    private final String desc;

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举值
     */
    public static CouponRecordStatusEnum fromCode(String code) {
        for (CouponRecordStatusEnum status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
