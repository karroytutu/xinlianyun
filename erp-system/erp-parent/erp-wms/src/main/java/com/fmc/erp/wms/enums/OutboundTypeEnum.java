package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 出库类型枚举
 * <p>
 * 定义出库单的类型
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum OutboundTypeEnum {

    /**
     * 销售出库
     */
    SALES(1, "销售出库"),

    /**
     * 调拨出库
     */
    TRANSFER(2, "调拨出库"),

    /**
     * 报损出库
     */
    DAMAGE(3, "报损出库");

    /**
     * 类型码
     */
    private final int code;

    /**
     * 类型描述
     */
    private final String desc;

    OutboundTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 枚举对象，未找到返回null
     */
    public static OutboundTypeEnum getByCode(int code) {
        for (OutboundTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
