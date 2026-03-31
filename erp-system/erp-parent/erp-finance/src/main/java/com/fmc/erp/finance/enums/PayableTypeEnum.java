package com.fmc.erp.finance.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 应付类型枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum PayableTypeEnum {
    PURCHASE(1, "采购应付"),
    RETURN_OFFSET(2, "退货冲抵"),
    OTHER(3, "其他应付");

    private final int code;
    private final String desc;
}
