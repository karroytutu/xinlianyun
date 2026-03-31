package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投诉类型枚举
 * <p>
 * 定义客户反馈的类型：投诉或建议
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ComplaintTypeEnum {

    /**
     * 投诉：客户不满的投诉
     */
    COMPLAINT(1, "投诉"),

    /**
     * 建议：客户的建议意见
     */
    SUGGESTION(2, "建议");

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型名称
     */
    private final String name;

    ComplaintTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static ComplaintTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ComplaintTypeEnum value : values()) {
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
        ComplaintTypeEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(ComplaintTypeEnum::getCode, ComplaintTypeEnum::getName));
    }
}
