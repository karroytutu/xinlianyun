package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 价格协议状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum PriceAgreementStatusEnum {

    /**
     * 草稿
     */
    DRAFT(1, "草稿"),

    /**
     * 生效中
     */
    ACTIVE(2, "生效中"),

    /**
     * 已过期
     */
    EXPIRED(3, "已过期"),

    /**
     * 已禁用
     */
    DISABLED(4, "已禁用");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String description;

    PriceAgreementStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static PriceAgreementStatusEnum fromCode(int code) {
        for (PriceAgreementStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 是否生效中
     *
     * @return true-生效中，false-非生效中
     */
    public boolean isActive() {
        return this == ACTIVE;
    }

    /**
     * 是否可以编辑
     *
     * @return true-可编辑，false-不可编辑
     */
    public boolean canEdit() {
        return this == DRAFT;
    }

    /**
     * 是否可以启用
     *
     * @return true-可启用，false-不可启用
     */
    public boolean canActivate() {
        return this == DRAFT || this == DISABLED;
    }

    /**
     * 是否可以禁用
     *
     * @return true-可禁用，false-不可禁用
     */
    public boolean canDisable() {
        return this == ACTIVE;
    }
}
