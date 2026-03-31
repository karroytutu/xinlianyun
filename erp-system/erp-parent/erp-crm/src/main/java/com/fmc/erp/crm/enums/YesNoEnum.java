package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 是否枚举
 * <p>
 * 通用的布尔值枚举，用于表示是/否选项
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum YesNoEnum {

    /**
     * 否
     */
    NO(0, "否"),

    /**
     * 是
     */
    YES(1, "是");

    /**
     * 编码
     */
    private final Integer code;

    /**
     * 名称
     */
    private final String name;

    YesNoEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static YesNoEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (YesNoEnum value : values()) {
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
        YesNoEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(YesNoEnum::getCode, YesNoEnum::getName));
    }

    /**
     * 判断是否为"是"
     *
     * @param code 编码
     * @return true-是，false-否
     */
    public static boolean isYes(Integer code) {
        return YES.getCode().equals(code);
    }

    /**
     * 判断是否为"否"
     *
     * @param code 编码
     * @return true-否，false-是
     */
    public static boolean isNo(Integer code) {
        return NO.getCode().equals(code);
    }
}
