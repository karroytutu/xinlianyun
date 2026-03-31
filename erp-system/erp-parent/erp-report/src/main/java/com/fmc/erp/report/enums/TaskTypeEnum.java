package com.fmc.erp.report.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum TaskTypeEnum {

    FULL_REFRESH("FULL_REFRESH", "全量刷新"),
    INCREMENTAL("INCREMENTAL", "增量更新");

    private final String code;
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static TaskTypeEnum getByCode(String code) {
        for (TaskTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
