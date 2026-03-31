package com.fmc.erp.report.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 报表类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReportTypeEnum {

    SALES("SALES", "销售报表"),
    INVENTORY("INVENTORY", "库存报表"),
    FINANCE("FINANCE", "财务报表"),
    OPERATION("OPERATION", "运营报表"),
    PURCHASE("PURCHASE", "采购报表"),
    CUSTOMER("CUSTOMER", "客户分析报表"),
    SUPPLIER("SUPPLIER", "供应商分析报表"),
    DELIVERY("DELIVERY", "车辆配送报表");

    private final String code;
    private final String description;

    /**
     * 根据code获取枚举
     */
    public static ReportTypeEnum getByCode(String code) {
        for (ReportTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }
}
