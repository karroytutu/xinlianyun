package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应收类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ReceivableTypeEnum {
    SALES(1, "销售应收"),
    RETURN_OFFSET(2, "退货冲抵"),
    OTHER(3, "其他应收");

    private final int code;
    private final String desc;
}
