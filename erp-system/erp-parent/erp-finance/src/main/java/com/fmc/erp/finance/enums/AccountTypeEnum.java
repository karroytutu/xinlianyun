package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账户类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum AccountTypeEnum {
    BANK(1, "银行账户"),
    CASH(2, "现金账户"),
    THIRD_PARTY(3, "第三方支付");

    private final int code;
    private final String desc;
}
