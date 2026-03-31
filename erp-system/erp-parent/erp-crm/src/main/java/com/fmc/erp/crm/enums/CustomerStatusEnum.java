package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户状态枚举
 * <p>
 * 定义客户生命周期中的各种状态
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum CustomerStatusEnum {

    /**
     * 潜在客户：未正式合作
     */
    POTENTIAL(1, "潜在客户"),

    /**
     * 正式客户：正常合作中
     */
    ACTIVE(2, "正式客户"),

    /**
     * 停用客户：暂停合作
     */
    DISABLED(3, "停用客户"),

    /**
     * 黑名单：禁止合作
     */
    BLACKLISTED(4, "黑名单");

    /**
     * 状态编码
     */
    private final Integer code;

    /**
     * 状态名称
     */
    private final String name;

    CustomerStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static CustomerStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CustomerStatusEnum value : values()) {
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
        CustomerStatusEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(CustomerStatusEnum::getCode, CustomerStatusEnum::getName));
    }

    /**
     * 判断状态是否允许转换到目标状态
     *
     * @param target 目标状态
     * @return true-允许转换，false-不允许
     */
    public boolean canTransitTo(CustomerStatusEnum target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case POTENTIAL -> target == ACTIVE;
            case ACTIVE -> target == DISABLED || target == BLACKLISTED;
            case DISABLED -> target == ACTIVE || target == BLACKLISTED;
            case BLACKLISTED -> false;
        };
    }

    /**
     * 判断状态是否允许转换到目标状态
     *
     * @param currentCode 当前状态编码
     * @param targetCode  目标状态编码
     * @return true-允许转换，false-不允许
     */
    public static boolean canTransit(Integer currentCode, Integer targetCode) {
        CustomerStatusEnum current = getByCode(currentCode);
        CustomerStatusEnum target = getByCode(targetCode);
        if (current == null || target == null) {
            return false;
        }
        return current.canTransitTo(target);
    }

    /**
     * 获取允许转换的目标状态列表
     *
     * @return 允许转换的状态列表
     */
    public List<CustomerStatusEnum> getAllowedTransitions() {
        return Arrays.stream(values())
                .filter(this::canTransitTo)
                .collect(Collectors.toList());
    }
}
