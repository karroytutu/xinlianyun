package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 满意度评价枚举
 * <p>
 * 定义客户对投诉处理结果的满意度评价
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum SatisfactionEnum {

    /**
     * 非常不满意
     */
    VERY_DISSATISFIED(1, "非常不满意"),

    /**
     * 不满意
     */
    DISSATISFIED(2, "不满意"),

    /**
     * 一般
     */
    AVERAGE(3, "一般"),

    /**
     * 满意
     */
    SATISFIED(4, "满意"),

    /**
     * 非常满意
     */
    VERY_SATISFIED(5, "非常满意");

    /**
     * 评分编码
     */
    private final Integer code;

    /**
     * 评分名称
     */
    private final String name;

    SatisfactionEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static SatisfactionEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (SatisfactionEnum value : values()) {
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
        SatisfactionEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(SatisfactionEnum::getCode, SatisfactionEnum::getName));
    }

    /**
     * 判断是否满意（满意或非常满意）
     *
     * @param code 评分编码
     * @return true-满意，false-不满意
     */
    public static boolean isSatisfied(Integer code) {
        return SATISFIED.getCode().equals(code) || VERY_SATISFIED.getCode().equals(code);
    }

    /**
     * 判断是否不满意（非常不满意或不满意）
     *
     * @param code 评分编码
     * @return true-不满意，false-满意
     */
    public static boolean isDissatisfied(Integer code) {
        return VERY_DISSATISFIED.getCode().equals(code) || DISSATISFIED.getCode().equals(code);
    }
}
