package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应收状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReceivableStatusEnum {
    PENDING(1, "待收款"),
    PARTIAL(2, "部分收款"),
    COMPLETED(3, "已完成"),
    OVERDUE(4, "已逾期"),
    SETTLED(5, "已核销");

    private final int code;
    private final String desc;
}
