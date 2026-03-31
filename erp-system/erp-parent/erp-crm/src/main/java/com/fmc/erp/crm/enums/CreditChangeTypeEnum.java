package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 信用额度变更类型枚举
 * <p>
 * 定义信用额度变更的不同类型
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum CreditChangeTypeEnum {

    /**
     * 扣减：创建订单时占用额度
     */
    DEDUCT(1, "扣减"),

    /**
     * 释放：取消订单或收款后释放额度
     */
    RELEASE(2, "释放"),

    /**
     * 调整：手动调整额度
     */
    ADJUST(3, "调整"),

    /**
     * 初始化：初始设置额度
     */
    INIT(4, "初始化");

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型名称
     */
    private final String name;

    CreditChangeTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static CreditChangeTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CreditChangeTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据编码获取名称
     *
     * @param code 编码
     * @return 名称，未找到返回空字符串
     */
    public static String getNameByCode(Integer code) {
        CreditChangeTypeEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(CreditChangeTypeEnum::getCode, CreditChangeTypeEnum::getName));
    }
}
