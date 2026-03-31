package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 投诉状态枚举
 * <p>
 * 定义投诉处理流程中的各种状态
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ComplaintStatusEnum {

    /**
     * 待处理：新建未分配
     */
    PENDING(1, "待处理"),

    /**
     * 处理中：已分配处理中
     */
    PROCESSING(2, "处理中"),

    /**
     * 已处理：处理完成待确认
     */
    HANDLED(3, "已处理"),

    /**
     * 已关闭：客户确认关闭
     */
    CLOSED(4, "已关闭");

    /**
     * 状态编码
     */
    private final Integer code;

    /**
     * 状态名称
     */
    private final String name;

    ComplaintStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static ComplaintStatusEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ComplaintStatusEnum value : values()) {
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
        ComplaintStatusEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(ComplaintStatusEnum::getCode, ComplaintStatusEnum::getName));
    }

    /**
     * 判断状态是否允许转换到目标状态
     *
     * @param target 目标状态
     * @return true-允许转换，false-不允许
     */
    public boolean canTransitTo(ComplaintStatusEnum target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == PROCESSING || target == CLOSED;
            case PROCESSING -> target == HANDLED;
            case HANDLED -> target == CLOSED || target == PROCESSING;
            case CLOSED -> false;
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
        ComplaintStatusEnum current = getByCode(currentCode);
        ComplaintStatusEnum target = getByCode(targetCode);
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
    public List<ComplaintStatusEnum> getAllowedTransitions() {
        return Arrays.stream(values())
                .filter(this::canTransitTo)
                .collect(Collectors.toList());
    }
}
