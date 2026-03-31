package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 付款方式枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum PaymentMethodEnum {
    CASH(1, "现金"),
    BANK_TRANSFER(2, "银行转账"),
    CHECK(3, "支票");

    private final int code;
    private final String desc;
}
