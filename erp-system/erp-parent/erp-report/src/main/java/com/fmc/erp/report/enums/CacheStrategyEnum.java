package com.fmc.erp.report.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 缓存策略枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum CacheStrategyEnum {

    REALTIME("REALTIME", "实时查询"),
    SCHEDULED("SCHEDULED", "定时预计算"),
    MANUAL("MANUAL", "手动刷新");

    private final String code;
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static CacheStrategyEnum getByCode(String code) {
        for (CacheStrategyEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
