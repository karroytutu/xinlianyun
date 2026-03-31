package com.fmc.erp.order.enums;

import lombok.Getter;

/**
 * 退货订单状态枚举
 * <p>
 * 退货状态流转：待审核 → 审核通过 → 待收货 → 已入库 → 已完成
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum ReturnOrderStatusEnum {

    /**
     * 待审核
     */
    PENDING(1, "待审核"),

    /**
     * 审核通过
     */
    APPROVED(2, "审核通过"),

    /**
     * 审核拒绝
     */
    REJECTED(3, "审核拒绝"),

    /**
     * 待收货
     */
    RECEIVING(4, "待收货"),

    /**
     * 已入库
     */
    RECEIVED(5, "已入库"),

    /**
     * 已完成
     */
    COMPLETED(6, "已完成"),

    /**
     * 已取消
     */
    CANCELLED(7, "已取消");

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态描述
     */
    private final String description;

    ReturnOrderStatusEnum(int code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据状态码获取枚举
     *
     * @param code 状态码
     * @return 枚举对象，未找到返回null
     */
    public static ReturnOrderStatusEnum fromCode(int code) {
        for (ReturnOrderStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否可以审核
     *
     * @return true-可审核，false-不可审核
     */
    public boolean canApprove() {
        return this == PENDING;
    }

    /**
     * 判断是否可以取消
     *
     * @return true-可取消，false-不可取消
     */
    public boolean canCancel() {
        return this == PENDING;
    }

    /**
     * 判断是否可以收货
     *
     * @return true-可收货，false-不可收货
     */
    public boolean canReceive() {
        return this == RECEIVING;
    }

    /**
     * 判断是否可以完成
     *
     * @return true-可完成，false-不可完成
     */
    public boolean canComplete() {
        return this == RECEIVED;
    }
}
