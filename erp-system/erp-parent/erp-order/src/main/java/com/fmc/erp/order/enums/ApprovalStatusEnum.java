package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 审批状态枚举
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ApprovalStatusEnum {

    /**
     * 无需审批
     */
    NOT_REQUIRED(1, "无需审批"),

    /**
     * 待审批
     */
    PENDING(2, "待审批"),

    /**
     * 审批通过
     */
    APPROVED(3, "审批通过"),

    /**
     * 审批拒绝
     */
    REJECTED(4, "审批拒绝");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String description;

    ApprovalStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static ApprovalStatusEnum fromCode(int code) {
        for (ApprovalStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 是否需要审批
     *
     * @return true-需要审批，false-不需要审批
     */
    public boolean needApproval() {
        return this == PENDING;
    }

    /**
     * 是否审批通过
     *
     * @return true-审批通过，false-未审批通过
     */
    public boolean isApproved() {
        return this == APPROVED;
    }

    /**
     * 是否审批拒绝
     *
     * @return true-审批拒绝，false-未拒绝
     */
    public boolean isRejected() {
        return this == REJECTED;
    }
}
