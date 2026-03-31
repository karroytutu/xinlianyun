package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 收款状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReceiptStatusEnum {
    PENDING_REVIEW(1, "待审核"),
    APPROVED(2, "已审核"),
    SETTLED(3, "已核销"),
    CANCELLED(4, "已取消");

    private final int code;
    private final String desc;
}
