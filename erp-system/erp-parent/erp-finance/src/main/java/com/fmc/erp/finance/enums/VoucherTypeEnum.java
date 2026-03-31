package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 凭证类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum VoucherTypeEnum {
    RECEIPT(1, "收款凭证"),
    PAYMENT(2, "付款凭证"),
    TRANSFER(3, "转账凭证"),
    SALES(4, "销售凭证"),
    PURCHASE(5, "采购凭证");

    private final int code;
    private final String desc;
}
