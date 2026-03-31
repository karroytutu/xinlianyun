package com.fmc.erp.wms.enums;

import lombok.Getter;

/**
 * 盘点类型枚举
 * <p>
 * 定义库存盘点的类型
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum StockCheckTypeEnum {

    /**
     * 全盘
     */
    FULL(1, "全盘"),

    /**
     * 抽盘
     */
    SAMPLE(2, "抽盘"),

    /**
     * 循环盘
     */
    CYCLE(3, "循环盘");

    /**
     * 类型码
     */
    private final int code;

    /**
     * 类型描述
     */
    private final String desc;

    StockCheckTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据类型码获取枚举
     *
     * @param code 类型码
     * @return 枚举对象，未找到返回null
     */
    public static StockCheckTypeEnum getByCode(int code) {
        for (StockCheckTypeEnum type : values()) {
            if (type.getCode() == code) {
                return type;
            }
        }
        return null;
    }
}
