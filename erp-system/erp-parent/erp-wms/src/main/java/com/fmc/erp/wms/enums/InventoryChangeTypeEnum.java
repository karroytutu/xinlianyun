package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 库存变动类型枚举
 * <p>
 * 定义库存变动的类型
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum InventoryChangeTypeEnum {

    /**
     * 入库
     */
    INBOUND(1, "入库"),

    /**
     * 出库
     */
    OUTBOUND(2, "出库"),

    /**
     * 预留
     */
    RESERVE(3, "预留"),

    /**
     * 释放
     */
    RELEASE(4, "释放"),

    /**
     * 冻结
     */
    FREEZE(5, "冻结"),

    /**
     * 解冻
     */
    UNFREEZE(6, "解冻"),

    /**
     * 调整
     */
    ADJUST(7, "调整"),

    /**
     * 盘点
     */
    CHECK(8, "盘点");

    /**
     * 类型码
     */
    private final int code;

    /**
     * 类型描述
     */
    private final String desc;

    InventoryChangeTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 枚举对象，未找到返回null
     */
    public static InventoryChangeTypeEnum getByCode(int code) {
        for (InventoryChangeTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为入库类型（增加库存）
     *
     * @return true-入库类型，false-非入库类型
     */
    public boolean isInbound() {
        return this == INBOUND || this == RELEASE || this == UNFREEZE || this == ADJUST || this == CHECK;
    }

    /**
     * 判断是否为出库类型（减少库存）
     *
     * @return true-出库类型，false-非出库类型
     */
    public boolean isOutbound() {
        return this == OUTBOUND || this == RESERVE || this == FREEZE;
    }
}
