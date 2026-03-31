package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 库存预留状态枚举
 * <p>
 * 预留状态流转：已预留 → 已扣减/已释放/已过期
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ReserveStatusEnum {

    /**
     * 已预留
     */
    RESERVED(1, "已预留"),

    /**
     * 已扣减
     */
    DEDUCTED(2, "已扣减"),

    /**
     * 已释放
     */
    RELEASED(3, "已释放"),

    /**
     * 已过期
     */
    EXPIRED(4, "已过期");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String desc;

    ReserveStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static ReserveStatusEnum getByCode(int code) {
        for (ReserveStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否可以扣减
     *
     * @return true-可扣减，false-不可扣减
     */
    public boolean canDeduct() {
        return this == RESERVED;
    }

    /**
     * 判断是否可以释放
     *
     * @return true-可释放，false-不可释放
     */
    public boolean canRelease() {
        return this == RESERVED;
    }
}
