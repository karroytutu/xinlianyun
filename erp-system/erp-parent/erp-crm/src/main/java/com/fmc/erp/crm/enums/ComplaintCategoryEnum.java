package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投诉分类枚举
 * <p>
 * 定义投诉的具体分类
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ComplaintCategoryEnum {

    /**
     * 产品质量：商品质量问题
     */
    PRODUCT_QUALITY(1, "产品质量"),

    /**
     * 配送服务：配送时效、态度等
     */
    DELIVERY(2, "配送服务"),

    /**
     * 价格问题：价格争议
     */
    PRICE(3, "价格问题"),

    /**
     * 售后服务：售后响应、处理等
     */
    AFTER_SALES(4, "售后服务"),

    /**
     * 其他：其他类型
     */
    OTHER(5, "其他");

    /**
     * 分类编码
     */
    private final Integer code;

    /**
     * 分类名称
     */
    private final String name;

    ComplaintCategoryEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static ComplaintCategoryEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ComplaintCategoryEnum value : values()) {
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
        ComplaintCategoryEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(ComplaintCategoryEnum::getCode, ComplaintCategoryEnum::getName));
    }
}
