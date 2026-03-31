package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 收款方式枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReceiptMethodEnum {
    CASH(1, "现金"),
    BANK_TRANSFER(2, "银行转账"),
    WECHAT(3, "微信支付"),
    ALIPAY(4, "支付宝"),
    CHECK(5, "支票");

    private final int code;
    private final String desc;
}
