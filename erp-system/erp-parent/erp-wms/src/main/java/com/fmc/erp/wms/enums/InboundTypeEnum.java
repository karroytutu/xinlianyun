package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 入库类型枚举
 * <p>
 * 定义入库单的类型
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum InboundTypeEnum {

    /**
     * 采购入库
     */
    PURCHASE(1, "采购入库"),

    /**
     * 退货入库
     */
    RETURN(2, "退货入库"),

    /**
     * 调拨入库
     */
    TRANSFER(3, "调拨入库");

    /**
     * 类型码
     */
    private final int code;

    /**
     * 类型描述
     */
    private final String desc;

    InboundTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 枚举对象，未找到返回null
     */
    public static InboundTypeEnum getByCode(int code) {
        for (InboundTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
