package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 付款类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum PaymentTypeEnum {
    NORMAL(1, "正常付款"),
    ADVANCE(2, "预付款"),
    DEPOSIT(3, "保证金");

    private final int code;
    private final String desc;
}
