package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 凭证状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum VoucherStatusEnum {
    PENDING_REVIEW(1, "待审核"),
    APPROVED(2, "已审核"),
    POSTED(3, "已过账"),
    VOIDED(4, "已作废");

    private final int code;
    private final String desc;
}
