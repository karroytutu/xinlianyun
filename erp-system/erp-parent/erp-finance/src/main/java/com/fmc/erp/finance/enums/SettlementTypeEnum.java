package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 核销类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum SettlementTypeEnum {
    RECEIPT_SETTLE(1, "收款核销"),
    PAYMENT_SETTLE(2, "付款核销"),
    OFFSET_SETTLE(3, "冲抵核销");

    private final int code;
    private final String desc;
}
