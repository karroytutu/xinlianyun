package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 付款状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum PaymentStatusEnum {
    DRAFT(1, "草稿"),
    PENDING_APPROVAL(2, "待审批"),
    APPROVED(3, "已审批"),
    PAID(4, "已付款"),
    SETTLED(5, "已核销"),
    CANCELLED(6, "已取消");

    private final int code;
    private final String desc;
}
