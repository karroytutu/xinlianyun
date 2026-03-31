package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投诉优先级枚举
 * <p>
 * 定义投诉处理的优先级和处理时限
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ComplaintPriorityEnum {

    /**
     * 紧急：需立即处理，处理时限2小时
     */
    URGENT(1, "紧急", 2),

    /**
     * 普通：常规处理，处理时限24小时
     */
    NORMAL(2, "普通", 24),

    /**
     * 低优先级：可延后处理，处理时限72小时
     */
    LOW(3, "低优先级", 72);

    /**
     * 优先级编码
     */
    private final Integer code;

    /**
     * 优先级名称
     */
    private final String name;

    /**
     * 处理时限（小时）
     */
    private final int handleHours;

    ComplaintPriorityEnum(Integer code, String name, int handleHours) {
        this.code = code;
        this.name = name;
        this.handleHours = handleHours;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static ComplaintPriorityEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ComplaintPriorityEnum value : values()) {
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
        ComplaintPriorityEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(ComplaintPriorityEnum::getCode, ComplaintPriorityEnum::getName));
    }
}
