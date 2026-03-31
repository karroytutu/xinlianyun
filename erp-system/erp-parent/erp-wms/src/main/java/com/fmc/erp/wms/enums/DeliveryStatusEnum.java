package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 配送单状态枚举
 * <p>
 * 配送单状态流转：待发货 → 配送中 → 已送达/签收异常
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum DeliveryStatusEnum {

    /**
     * 待发货
     */
    PENDING_SHIP(1, "待发货"),

    /**
     * 配送中
     */
    DELIVERING(2, "配送中"),

    /**
     * 已送达
     */
    DELIVERED(3, "已送达"),

    /**
     * 签收异常
     */
    SIGN_EXCEPTION(4, "签收异常");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String desc;

    DeliveryStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static DeliveryStatusEnum getByCode(int code) {
        for (DeliveryStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否可以发货
     *
     * @return true-可发货，false-不可发货
     */
    public boolean canShip() {
        return this == PENDING_SHIP;
    }

    /**
     * 判断是否可以签收
     *
     * @return true-可签收，false-不可签收
     */
    public boolean canSign() {
        return this == DELIVERING;
    }
}
