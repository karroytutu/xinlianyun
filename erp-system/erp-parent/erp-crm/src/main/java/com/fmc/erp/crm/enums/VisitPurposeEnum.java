package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 拜访目的枚举
 * <p>
 * 定义销售拜访客户的不同目的
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum VisitPurposeEnum {

    /**
     * 日常维护：定期客户关系维护
     */
    MAINTENANCE(1, "日常维护"),

    /**
     * 新品推广：介绍推广新产品
     */
    PROMOTION(2, "新品推广"),

    /**
     * 问题跟进：跟进处理客户问题
     */
    FOLLOW_UP(3, "问题跟进"),

    /**
     * 收款：上门催收货款
     */
    COLLECTION(4, "收款"),

    /**
     * 其他：其他目的
     */
    OTHER(5, "其他");

    /**
     * 目的编码
     */
    private final Integer code;

    /**
     * 目的名称
     */
    private final String name;

    VisitPurposeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static VisitPurposeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (VisitPurposeEnum value : values()) {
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
        VisitPurposeEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(VisitPurposeEnum::getCode, VisitPurposeEnum::getName));
    }
}
