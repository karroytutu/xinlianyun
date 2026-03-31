package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 退换货类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ReturnTypeEnum {

    /**
     * 退货
     */
    RETURN(1, "退货"),

    /**
     * 换货
     */
    EXCHANGE(2, "换货");

    /**
     * 类型码
     */
    private final int code;

    /**
     * 类型描述
     */
    private final String description;

    ReturnTypeEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 枚举对象，未找到返回null
     */
    public static ReturnTypeEnum fromCode(int code) {
        for (ReturnTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }

    /**
     * 是否为退货
     *
     * @return true-退货，false-非退货
     */
    public boolean isReturn() {
        return this == RETURN;
    }

    /**
     * 是否为换货
     *
     * @return true-换货，false-非换货
     */
    public boolean isExchange() {
        return this == EXCHANGE;
    }
}
