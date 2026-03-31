package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 拜访类型枚举
 * <p>
 * 定义销售拜访客户的不同方式
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum VisitTypeEnum {

    /**
     * 上门拜访：到客户现场拜访
     */
    ON_SITE(1, "上门拜访"),

    /**
     * 电话沟通：通过电话与客户沟通
     */
    PHONE(2, "电话沟通"),

    /**
     * 微信沟通：通过微信与客户沟通
     */
    WECHAT(3, "微信沟通");

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型名称
     */
    private final String name;

    VisitTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static VisitTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (VisitTypeEnum value : values()) {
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
        VisitTypeEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(VisitTypeEnum::getCode, VisitTypeEnum::getName));
    }
}
