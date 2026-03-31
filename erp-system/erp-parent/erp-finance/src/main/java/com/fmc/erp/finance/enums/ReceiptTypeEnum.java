package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 收款类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReceiptTypeEnum {
    NORMAL(1, "正常收款"),
    ADVANCE(2, "预收款"),
    DEPOSIT(3, "保证金");

    private final int code;
    private final String desc;
}
