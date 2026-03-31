package com.fmc.erp.report.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报表分类枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReportCategoryEnum {

    DAILY("DAILY", "日报"),
    WEEKLY("WEEKLY", "周报"),
    MONTHLY("MONTHLY", "月报"),
    REALTIME("REALTIME", "实时报表");

    private final String code;
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static ReportCategoryEnum getByCode(String code) {
        for (ReportCategoryEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
